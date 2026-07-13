package clr;

import javax.swing.*;
import java.awt.*;

public class InteractiveSpinner extends JSpinner {

    private JTextField textField;

    public InteractiveSpinner(JSpinner spinner) {}

    // Make constants static to fix compilation error
    private static final int MIN_VALUE = 0;
    private static final int MAX_VALUE = 9;

    public InteractiveSpinner(int position) {

        // Now we can safely use MIN_VALUE and MAX_VALUE here
        super(new SpinnerNumberModel(MIN_VALUE, MIN_VALUE, MAX_VALUE, 1) {
            @Override
            public Object getNextValue() {
                Object next = super.getNextValue();
                if (next == null) {
                    return MIN_VALUE; // Wrap from 9 to 0
                }
                return next;
            }

            @Override
            public Object getPreviousValue() {
                Object prev = super.getPreviousValue();
                if (prev == null) {
                    return MAX_VALUE; // Wrap from 0 to 9
                }
                return prev;
            }
        });

        // Appearance settings
        this.setPreferredSize(new Dimension(40, 40));
        this.setFont(new Font("Arial", Font.BOLD, 30));

        JComponent editor = this.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            this.textField = ((JSpinner.DefaultEditor) editor).getTextField();
            this.textField.setBackground(Color.WHITE);
            //this.textField.setForeground(new Color(0, 51, 102));
            this.textField.setHorizontalAlignment(JTextField.CENTER);
        }

        textField.setEditable(false);
    }

    /**
     * Changes the background color of the field by code:
     * 0 - White, 1 - Yellow, 2 - Orange, 3 - Red
     */
    public void setFieldColor(int colorCode) {
        if (this.textField == null) return;

        Color selectedColor;
        switch (colorCode) {
            case 1:  selectedColor = Color.YELLOW; break;
            case 2:  selectedColor = Color.ORANGE; break;
            case 3:  selectedColor = Color.RED; break;
            case 0:
            default: selectedColor = Color.WHITE; break;
        }
        this.textField.setBackground(selectedColor);
    }

    public int getIntValue() {
        return (Integer) this.getValue();
    }

    public void setIntValue(int value) {
        this.setValue(value);
    }

    /**
     * Completely freezes or unfreezes the spinner (including arrows).
     * @param blocked true — spinner is disabled, false — spinner is active.
     */
    public void setBlocked(boolean blocked) {
        // If blocked = true, the component is disabled (!true = false)
        this.setEnabled(!blocked);
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        // Ensure that the text color does not become white or gray when disabled
        if (this.textField != null) {
            this.textField.setDisabledTextColor(Color.BLACK);
        }
    }
}