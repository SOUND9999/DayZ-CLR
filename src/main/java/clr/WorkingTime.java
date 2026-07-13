package clr;

import javax.swing.*;
import java.awt.*;

public class WorkingTime extends JLabel {
    private final Timer swingTimer;
    private int totalSeconds = 0;

    public WorkingTime() {
        // Initial timer appearance
        setText(" 00:00:00 ");
        setFont(new Font("Consolas", Font.BOLD, 14));
        setForeground(new Color(200, 200, 200)); // Pleasant light gray color
        setBorder(BorderFactory.createEtchedBorder()); // Neat thin border around the time

        // Initialize Swing timer that fires every 1000 ms (1 second)
        swingTimer = new Timer(1000, e -> {
            totalSeconds++;
            updateTimerText();
        });
    }

    /**
     * Start the countdown (called when the robot starts)
     */
    public void startTimer() {
        if (!swingTimer.isRunning()) {
            setForeground(new Color(0, 180, 0)); // Change color to green when robot is actively working
            swingTimer.start();
        }
    }

    /**
     * Stop the countdown (called on pause or stop)
     */
    public void stopTimer() {
        if (swingTimer.isRunning()) {
            setForeground(new Color(200, 120, 0)); // Change color to orange during pause
            swingTimer.stop();
        }
    }

    /**
     * Full reset of time to zero (called on RESET)
     */
    public void resetTimer() {
        swingTimer.stop();
        totalSeconds = 0;
        setForeground(new Color(200, 200, 200)); // Return to default color
        setText(" 00:00:00 ");
    }

    /**
     * Internal method for formatting seconds into HH:MM:SS string
     */
    private void updateTimerText() {
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;

        // Strict formatting with leading zeros
        setText(String.format(" %02d:%02d:%02d ", hours, minutes, seconds));
    }
}