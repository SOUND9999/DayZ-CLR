package clr;

import javax.swing.*;
import java.awt.*;
import java.io.OutputStream;
import java.io.PrintStream;

public class MainFrame extends JFrame {
    private JButton toggleActionButton;
    private JButton resetButton;

    private WorkingTime workingTimePanel;
    private JComboBox<String> profileComboBox;
    private JTextArea logTextArea;

    // Interactive display elements
    private InteractiveSpinner spinner0;
    private InteractiveSpinner spinner1;
    private InteractiveSpinner spinner2;
    private InteractiveSpinner spinner3;
    private InteractiveButton btnLeft;
    private InteractiveButton btnRight;

    private ProgressPanel progressPanel;

    // Internal state - single source of truth
    private int virtualFocusDial = 0; // 0-3 (currently selected dial)
    private final String[] robotModes = {"4-DIAL Lock", "3-DIAL Lock"};

    public MainFrame() {
        setTitle("DayZ CLR - Combination Lock Robot");
        setSize(500, 450); // Initial compact window size
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); //
        setLocationRelativeTo(null); //
        setLayout(new BorderLayout(10, 10)); //

        // ==========================================
        // 1. --- TOP CONTROL PANEL ---
        // ==========================================
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5)); //
        JLabel modeLabel = new JLabel("MODE:"); //
        JLabel timerLabel = new JLabel("TIME:"); //
        profileComboBox = new JComboBox<>(robotModes); //

        toggleActionButton = new JButton("START"); //
        toggleActionButton.setBackground(new Color(0, 100, 0)); //
        toggleActionButton.setForeground(Color.WHITE); //
        toggleActionButton.setFont(new Font("Arial", Font.BOLD, 12)); //

        resetButton = new JButton("RESET"); //
        resetButton.setBackground(new Color(150, 0, 0)); //
        resetButton.setForeground(Color.WHITE); //
        resetButton.setFont(new Font("Arial", Font.BOLD, 12)); //

        topPanel.add(modeLabel); //
        topPanel.add(profileComboBox); //
        topPanel.add(toggleActionButton); //
        topPanel.add(resetButton); //
        topPanel.add(timerLabel); //

        workingTimePanel = new WorkingTime(); //
        topPanel.add(workingTimePanel); //

        // ==========================================
        // 2. --- CENTER PANEL: INTERACTIVE DISPLAY ---
        // ==========================================
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5)); //
        JPanel codePanel = new JPanel(new GridBagLayout()); //
        codePanel.setBorder(BorderFactory.createTitledBorder("Current Lock State")); //

        // Initialize arrows and spinners
        btnLeft = new InteractiveButton(false); //
        btnRight = new InteractiveButton(true); //
        spinner0 = new InteractiveSpinner(0); //
        spinner1 = new InteractiveSpinner(1); //
        spinner2 = new InteractiveSpinner(2); //
        spinner3 = new InteractiveSpinner(3); //

        // Listeners for arrows considering active mode
        btnLeft.addActionListener(e -> {
            boolean is4Dial = profileComboBox.getSelectedIndex() == 0; //
            int minIndex = is4Dial ? 0 : 1; //
            virtualFocusDial--; //
            if (virtualFocusDial < minIndex) { //
                virtualFocusDial = 3; //
            }
            highlightActiveDial(); //
        });

        btnRight.addActionListener(e -> {
            boolean is4Dial = profileComboBox.getSelectedIndex() == 0; //
            int minIndex = is4Dial ? 0 : 1; //
            virtualFocusDial++; //
            if (virtualFocusDial > 3) { //
                virtualFocusDial = minIndex; //
            }
            highlightActiveDial(); //
        });

        // Layout of elements on the display
        GridBagConstraints gbc = new GridBagConstraints(); //
        codePanel.add(btnLeft, gbc); //
        codePanel.add(spinner0); //
        codePanel.add(spinner1); //
        codePanel.add(spinner2); //
        codePanel.add(spinner3); //
        codePanel.add(btnRight, gbc); //

        centerPanel.add(codePanel, BorderLayout.NORTH); //

        // Initialize and add ProgressBar panel directly under codePanel
        progressPanel = new ProgressPanel(); //
        centerPanel.add(progressPanel, BorderLayout.CENTER); //

        // ==========================================
        // 3. --- ASSEMBLY OF THE MONOLITHIC UPPER BLOCK ---
        // ==========================================
        JPanel upperPanel = new JPanel(new BorderLayout(5, 5));
        upperPanel.add(topPanel, BorderLayout.NORTH);     // Control buttons at the very top
        upperPanel.add(centerPanel, BorderLayout.CENTER); // Display and Progress directly below

        // Anchor the entire monolith in NORTH so it does not change height when resizing
        add(upperPanel, BorderLayout.NORTH);

        // ==========================================
        // 4. --- BOTTOM PANEL: CONSOLE LOG ---
        // ==========================================
        logTextArea = new JTextArea(); //
        logTextArea.setEditable(false); //
        logTextArea.setBackground(new Color(30, 30, 30)); //
        logTextArea.setForeground(Color.LIGHT_GRAY); //
        logTextArea.setFont(new Font("Consolas", Font.PLAIN, 12)); //

        JScrollPane scrollPane = new JScrollPane(logTextArea); //

        // !!! LINE WITH REMOVED FIXED HEIGHT (setPreferredSize REMOVED) !!!
        scrollPane.setBorder(BorderFactory.createTitledBorder("Robot's Log")); //

        // Place log in CENTER - now it dynamically takes all available space
        add(scrollPane, BorderLayout.CENTER);

        interceptSystemOut(); //
        highlightActiveDial(); //

        // Mode change listener
        profileComboBox.addActionListener(e -> {
            boolean is4Dial = profileComboBox.getSelectedIndex() == 0; //
            spinner0.setVisible(is4Dial); //
            progressPanel.setMode(is4Dial); //

            if (!is4Dial) { //
                spinner0.setIntValue(0); //
                if (virtualFocusDial == 0) { //
                    virtualFocusDial = 1; //
                }
            } else { //
                virtualFocusDial = 0; //
            }
            highlightActiveDial(); //

            codePanel.revalidate(); //
            codePanel.repaint(); //
        });
    }

    // --- METHODS FOR DATA AND COLOR SYNCHRONIZATION ---

    public int getCurrentLockValue() {
        boolean is4Dial = profileComboBox.getSelectedIndex() == 0;
        if (is4Dial) {
            return spinner0.getIntValue() * 1000 +
                    spinner1.getIntValue() * 100 +
                    spinner2.getIntValue() * 10 +
                    spinner3.getIntValue();
        } else {
            // In 3-dial mode, ignore spinner0
            return spinner1.getIntValue() * 100 +
                    spinner2.getIntValue() * 10 +
                    spinner3.getIntValue();
        }
    }

    public void setCurrentLockValue(int value) {
        boolean is4Dial = profileComboBox.getSelectedIndex() == 0;

        SwingUtilities.invokeLater(() -> {
            if (is4Dial) {
                int s0 = (value / 1000) % 10;
                int s1 = (value / 100) % 10;
                int s2 = (value / 10) % 10;
                int s3 = value % 10;

                spinner0.setIntValue(s0);
                spinner1.setIntValue(s1);
                spinner2.setIntValue(s2);
                spinner3.setIntValue(s3);
            } else {
                // For 3 dials, distribute only hundreds, tens and ones
                int s1 = (value / 100) % 10;
                int s2 = (value / 10) % 10;
                int s3 = value % 10;

                spinner0.setIntValue(0); // Just in case, zero out the hidden one
                spinner1.setIntValue(s1);
                spinner2.setIntValue(s2);
                spinner3.setIntValue(s3);
            }
        });
    }

    public int getVirtualFocusDial() {
        return this.virtualFocusDial;
    }

    /**
     * Standard highlight update for manual mode.
     * The selected spinner becomes yellow (1), the rest become white (0).
     */
    public void highlightActiveDial() {
        SwingUtilities.invokeLater(() -> {
            spinner0.setFieldColor(virtualFocusDial == 0 ? 1 : 0);
            spinner1.setFieldColor(virtualFocusDial == 1 ? 1 : 0);
            spinner2.setFieldColor(virtualFocusDial == 2 ? 1 : 0);
            spinner3.setFieldColor(virtualFocusDial == 3 ? 1 : 0);
        });
    }

    /**
     * Thread-safe update of the display state from the robot thread.
     */
    public void updateDetectedCode(int value, int activeDial, int operationCode, boolean addToHistory) {
        this.virtualFocusDial = activeDial;
        setCurrentLockValue(value);

        // If this is a confirmed checked range, pass the value to the single ProgressPanel method
        if (addToHistory) {
            progressPanel.updateProgress(value);
        }

        // In SwingUtilities block, update ONLY the spinner colors on the display
        SwingUtilities.invokeLater(() -> {
            spinner0.setFieldColor(0);
            spinner1.setFieldColor(0);
            spinner2.setFieldColor(0);
            spinner3.setFieldColor(0);

            switch (activeDial) {
                case 0 -> spinner0.setFieldColor(operationCode);
                case 1 -> spinner1.setFieldColor(operationCode);
                case 2 -> spinner2.setFieldColor(operationCode);
                case 3 -> spinner3.setFieldColor(operationCode);
            }
        });
    }

    public void setGuiToRunningState() {
        SwingUtilities.invokeLater(() -> {
            toggleActionButton.setText("PAUSE");
            toggleActionButton.setBackground(new Color(200, 120, 0));
            setControlsBlocked(true);

            // Start the working time counter
            workingTimePanel.startTimer();
        });
    }

    public void setGuiToPausedState() {
        SwingUtilities.invokeLater(() -> {
            toggleActionButton.setText("START");
            toggleActionButton.setBackground(new Color(0, 100, 0));
            setControlsBlocked(false);
            highlightActiveDial();

            // Pause the timer
            workingTimePanel.stopTimer();
        });
    }

    private void setControlsBlocked(boolean blocked) {
        // Block/unblock spinners
        spinner0.setBlocked(blocked);
        spinner1.setBlocked(blocked);
        spinner2.setBlocked(blocked);
        spinner3.setBlocked(blocked);

        // Block/unblock arrows
        btnLeft.setBlocked(blocked);
        btnRight.addActionListener(e -> {}); // Auxiliary reset (controlled via setEnabled in InteractiveButton)
        btnLeft.setEnabled(!blocked);
        btnRight.setEnabled(!blocked);

        // Block mode switching while running
        profileComboBox.setEnabled(!blocked);
    }

    private void interceptSystemOut() {
        OutputStream out = new OutputStream() {
            @Override
            public void write(int b) {
                logTextArea.append(String.valueOf((char) b));
                logTextArea.setCaretPosition(logTextArea.getDocument().getLength());
            }
        };
        System.setOut(new PrintStream(out, true));
        System.setErr(new PrintStream(out, true));
    }

    public JComboBox<String> getProfileComboBox() { return profileComboBox; }
    public JButton getToggleActionButton() { return toggleActionButton; }
    public JButton getResetButton() { return resetButton; }

    public ProgressPanel getProgressPanel() { return progressPanel; }

    public WorkingTime getWorkingTimePanel() { return workingTimePanel; }
}