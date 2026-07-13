package clr;

import javax.swing.*;
import java.awt.*;

public class ProgressPanel extends JPanel {
    private JProgressBar progressBar;
    private HistoryBar historyBar;
    private JPanel rulerPanel;
    private boolean is4DialMode = true;

    public ProgressPanel() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createTitledBorder("Search Progress & History Overview"));

        // 1. Initialize ProgressBar
        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setStringPainted(true);
        progressBar.setFont(new Font("Arial", Font.BOLD, 12));
        progressBar.setForeground(new Color(0, 120, 0));
        progressBar.setPreferredSize(new Dimension(440, 22));
        add(progressBar, BorderLayout.NORTH);

        // 2. Container for torrent bar and ruler
        JPanel centerContainer = new JPanel(new BorderLayout(2, 2));

        historyBar = new HistoryBar();
        centerContainer.add(historyBar, BorderLayout.NORTH);

        // 3. Ruler panel
        rulerPanel = new JPanel(new GridLayout(1, 10, 0, 0));
        for (int i = 0; i < 10; i++) {
            JLabel label = new JLabel("0k", SwingConstants.LEFT);
            label.setFont(new Font("Consolas", Font.PLAIN, 10));
            label.setForeground(Color.GRAY);
            rulerPanel.add(label);
        }
        centerContainer.add(rulerPanel, BorderLayout.SOUTH);

        add(centerContainer, BorderLayout.CENTER);
        updateRuler();
    }

    public void setMode(boolean is4Dial) {
        this.is4DialMode = is4Dial;
        historyBar.setMode(is4Dial);
        updateRuler();
        resetProgress();
    }

    private void updateRuler() {
        for (int i = 0; i < 10; i++) {
            JLabel label = (JLabel) rulerPanel.getComponent(i);
            if (is4DialMode) {
                label.setText(i + "k");
            } else {
                label.setText(i + "00");
            }
        }
    }

    public void resetProgress() {
        SwingUtilities.invokeLater(() -> {
            progressBar.setValue(0);
            historyBar.clearHistory();
        });
    }

    public JProgressBar getProgressBar() {
        return progressBar;
    }

    /**
     * SINGLE POINT UPDATE METHOD.
     * Accepts ONE value and synchronously applies it to both scales in a single thread.
     * @param verifiedCode Physically verified lock combination code.
     */
    public void updateProgress(int verifiedCode) {
        // Push the update for BOTH panels into a single atomic SwingUtilities block
        SwingUtilities.invokeLater(() -> {
            // 1. Synchronously add this same code to the torrent bar
            historyBar.markTensorChecked(verifiedCode);

            // 2. Synchronously calculate the percentage for the upper scale
            int progressInTier;
            int totalInTier;

            if (is4DialMode) {
                progressInTier = verifiedCode % 1000;
                totalInTier = 1000;
            } else {
                progressInTier = verifiedCode % 100;
                totalInTier = 100;
            }

            int percent = (progressInTier * 100) / totalInTier;
            progressBar.setValue(percent);
        });
    }
}