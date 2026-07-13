package clr;

import java.awt.Robot;
import java.awt.event.KeyEvent;

public class HardwareController {
    private Robot robot;

    public HardwareController() {
        try {
            this.robot = new Robot();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Shift focus to the next wheel (the shortest single press).
     */
    public void pressMove() {
        try {
            robot.keyPress(KeyEvent.VK_F);
            Thread.sleep(150); // Quick click
            robot.keyRelease(KeyEvent.VK_F);
            Thread.sleep(600); // Pause for game registration
        } catch (InterruptedException ignored) {}
    }

    /**
     * Classic change of the current drum value by exactly +1 (~1.5 sec).
     */
    public void pressPlus() {
        try {
            robot.keyPress(KeyEvent.VK_F);
            Thread.sleep(1500);
            robot.keyRelease(KeyEvent.VK_F);
            Thread.sleep(600);
        } catch (InterruptedException ignored) {}
    }

    /**
     * Rapid hold for 7 seconds for full multiple enumeration of units.
     */
    public void pressSpin() {
        try {
            robot.keyPress(KeyEvent.VK_F);
            Thread.sleep(7000); // Optimized hold for 10-11 rotations
            robot.keyRelease(KeyEvent.VK_F);
            Thread.sleep(800);
        } catch (InterruptedException ignored) {}
    }

    public void releaseF() {
        try {
            robot.keyRelease(KeyEvent.VK_F);
        } catch (Exception e) {
            // Ignore possible errors if the key has already been released
        }
    }
}