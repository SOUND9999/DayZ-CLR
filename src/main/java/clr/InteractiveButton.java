package clr;

import javax.swing.*;
import java.awt.*;

public class InteractiveButton extends JButton {

    private static final Dimension BUTTON_SIZE = new Dimension(30, 40);
    private final boolean direction; // true - right, false - left


    /**
     * Default constructor (points to the right)
     */
    public InteractiveButton() {
        this(true);
    }

    /**
     * Constructor with direction selection
     * @param direction true - arrow points right, false - arrow points left
     */
    public InteractiveButton(boolean direction) {
        this.direction = direction;

        // Fix dimensions
        this.setPreferredSize(BUTTON_SIZE);
        this.setMinimumSize(BUTTON_SIZE);
        this.setMaximumSize(BUTTON_SIZE);

        // Disable standard Swing rendering
        this.setContentAreaFilled(false);
        this.setBorderPainted(false);
        this.setFocusPainted(false);

    }

    /**
     * Blocks or unblocks the button for interaction.
     * @param blocked true - button is frozen, false - button is active.
     */
    public void setBlocked(boolean blocked) {
        // If blocked = true, the component is disabled (setEnabled(false))
        this.setEnabled(!blocked);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        // Enable anti-aliasing
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Check button state for color selection
        if (!this.isEnabled()) {
            g2.setColor(new Color(180, 180, 180)); // Light gray color when button is disabled
        } else if (getModel().isPressed()) {
            g2.setColor(new Color(150, 150, 150)); // Color on click
        } else if (getModel().isRollover()) {
            g2.setColor(new Color(200, 200, 200)); // Color on mouse hover
        } else {
            g2.setColor(new Color(100, 100, 100)); // Normal color of active button
        }

        // Create triangle by point coordinates
        Polygon triangle = new Polygon();

        if (direction) {
            // Triangle points RIGHT (►)
            triangle.addPoint(0, 0);
            triangle.addPoint(w, h / 2);
            triangle.addPoint(0, h);
        } else {
            // Triangle points LEFT (◄)
            triangle.addPoint(w, 0);
            triangle.addPoint(0, h / 2);
            triangle.addPoint(w, h);
        }

        // Draw filled triangle
        g2.fillPolygon(triangle);
        g2.dispose();
    }

    @Override
    protected void paintBorder(Graphics g) {
        // Leave empty to avoid drawing a rectangular border
    }

    @Override
    public boolean contains(int x, int y) {
        // If button is disabled, it should not accept clicks at all
        if (!this.isEnabled()) {
            return false;
        }

        int w = getWidth();
        int h = getHeight();
        Polygon triangle = new Polygon();

        if (direction) {
            triangle.addPoint(0, 0);
            triangle.addPoint(w, h / 2);
            triangle.addPoint(0, h);
        } else {
            triangle.addPoint(w, 0);
            triangle.addPoint(0, h / 2);
            triangle.addPoint(w, h);
        }

        return triangle.contains(x, y);
    }
}