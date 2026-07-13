package clr;

import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener;
import javax.swing.SwingUtilities;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {

    public static boolean isRobotRunning = false;
    public static Thread workerThread = null;


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
            // Create a common method for Start/Pause toggle
            Runnable toggleRobotAction = () -> {
                if (!Main.isRobotRunning) {
                    Main.isRobotRunning = true;
                    frame.setGuiToRunningState();

                    int selectedModeIndex = frame.getProfileComboBox().getSelectedIndex();

                    // Get raw int data directly from the interactive display
                    int startNum = frame.getCurrentLockValue();

                    if (selectedModeIndex == 0) {
                        System.out.println("\nLaunching a 4-DIAL Lock high-speed timing sweep from: " + startNum);
                        workerThread = new Thread(new D4_ModeRunner(frame));
                    } else if (selectedModeIndex == 1) {
                        System.out.println("\nLaunching a 3-DIAL Lock high-speed timing sweep from: " + startNum);
                        workerThread = new Thread(new D3_ModeRunner(frame));
                    }
                    workerThread.start();
                } else {
                    Main.isRobotRunning = false;
                    frame.setGuiToPausedState();
                    System.out.println("\nRobot stopped.");
                    if (workerThread != null && workerThread.isAlive()) {
                        workerThread.interrupt();
                    }
                }
            };

            Runnable resetRobotAction = () -> {
                System.out.println("\nResetting robot memory...");
                Main.isRobotRunning = false;
                frame.setGuiToPausedState();
                if (workerThread != null && workerThread.isAlive()) {
                    workerThread.interrupt();
                }

                frame.setCurrentLockValue(0);
                frame.highlightActiveDial();
                frame.getProgressPanel().resetProgress();

                // RESET TIMER TO 00:00:00
                frame.getWorkingTimePanel().resetTimer();
                ShowInfo();
            };

            frame.getToggleActionButton().addActionListener(e -> toggleRobotAction.run());
            frame.getResetButton().addActionListener(e -> resetRobotAction.run());

            // --- SETUP HOTKEYS WITH SHIFT MODIFIER ---
            try {
                Logger logger = Logger.getLogger(GlobalScreen.class.getPackage().getName());
                logger.setLevel(Level.OFF);
                logger.setUseParentHandlers(false);

                GlobalScreen.registerNativeHook();
                GlobalScreen.addNativeKeyListener(new NativeKeyListener() {
                    @Override
                    public void nativeKeyPressed(NativeKeyEvent e) {
                        String keyText = NativeKeyEvent.getKeyText(e.getKeyCode());
                        int modifiers = e.getModifiers();
                        boolean isShiftPressed = (modifiers & NativeKeyEvent.SHIFT_MASK) != 0;

                        if (isShiftPressed) {

                            if (keyText.equalsIgnoreCase("L")) {
                                System.out.println("\n[ACTION] Shift + L: Launch the robot.");
                                toggleRobotAction.run();
                            }
                            if (keyText.equalsIgnoreCase("P")) {
                                System.out.println("\n[ACTION] Shift + P: Forced pause.");
                                if (isRobotRunning) toggleRobotAction.run();
                            }
                            if (keyText.equalsIgnoreCase("R")) {
                                System.out.println("\n[ACTION] Shift + R: Global reset.");
                                resetRobotAction.run();
                            }
                        }
                    }
                });

                ShowInfo();

            } catch (Exception ex) {
                System.out.println("Keyboard hook error: " + ex.getMessage());
            }
        });
    }

    public static void ShowInfo(){
        String [] info = {
                "=================================================",
                "    DayZ CLR - Combination Lock Robot v2.0       ",
                "=================================================",
                "          GLOBAL HOTKEYS:                        ",
                "=================================================",
                "    Shift + L  --> START brute-forcing (in-game) ",
                "    Shift + P  --> PAUSE / Adjust lock           ",
                "    Shift + R  --> FULL RESET of robot memory    ",
                "-------------------------------------------------",
                " [TIP] Set the code on the display in Pause mode ",
                "       and start the robot to continue.          ",
                "=================================================\n"
        };

        for(String i : info) System.out.println(i);
    }
}