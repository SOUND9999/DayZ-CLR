package clr;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class HistoryBar extends JComponent {
    // Array of flags: true - ten checked, false - not checked
    // Maximum size 1000 (for 4-digit mode: 10000 / 10)
    private final boolean[] checkedTensors = new boolean[1000];
    private boolean is4DialMode = true;

    // Colors for visualization
    private final Color COLOR_EMPTY = new Color(240, 240, 240); // Light gray background
    private final Color COLOR_BORDER = new Color(200, 200, 200); // Border
    private final Color COLOR_CHECKED = new Color(0, 150, 0);   // Green torrent bar

    public HistoryBar() {
        setPreferredSize(new Dimension(440, 22)); // Thin solid line
    }

    public void setMode(boolean is4Dial) {
        this.is4DialMode = is4Dial;
        clearHistory();
    }

    public void clearHistory() {
        Arrays.fill(checkedTensors, false);
        repaint();
    }

    /**
     * Marks a specific ten as completed
     * @param currentCode Current number on the lock
     */
    public void markTensorChecked(int currentCode) {
        int index;
        if (is4DialMode) {
            index = (currentCode % 10000) / 10;
        } else {
            index = (currentCode % 1000) / 10;
        }

        if (index >= 0 && index < (is4DialMode ? 1000 : 100)) {
            checkedTensors[index] = true;
            repaint(); // Immediately redraw the panel
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Draw the general background of the scale
        g2.setColor(COLOR_EMPTY);
        g2.fillRect(0, 0, w, h);

        int totalSegments = is4DialMode ? 1000 : 100;

        // Calculate the exact width of one stripe in pixels (fractional for accuracy)
        double segmentWidth = (double) w / totalSegments;

        // Draw checked segments
        g2.setColor(COLOR_CHECKED);
        for (int i = 0; i < totalSegments; i++) {
            if (checkedTensors[i]) {
                int xStart = (int) Math.round(i * segmentWidth);
                int xEnd = (int) Math.round((i + 1) * segmentWidth);
                int currentWidth = Math.max(1, xEnd - xStart); // Ensure visibility of at least 1 pixel

                g2.fillRect(xStart, 0, currentWidth, h);
            }
        }

        // Draw the border around the panel
        g2.setColor(COLOR_BORDER);
        g2.drawRect(0, 0, w - 1, h - 1);
    }
}