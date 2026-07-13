package clr;

public class D4_ModeRunner implements Runnable {
    private MainFrame frame;
    private HardwareController hardware;

    private int currentNumber = 0;
    private int targetNumber = 9999;
    private int virtualFocusDial = 0;
    private int operationCode = 1; // Default 1 (yellow - focus)

    public D4_ModeRunner(MainFrame frame) {
        this.frame = frame;
        this.hardware = new HardwareController();
    }

    @Override
    public void run() {
        System.out.println("\nSTARTING 4-DIAL SCRIPT");
        try {
            Thread.sleep(500);

            currentNumber = frame.getCurrentLockValue();
            virtualFocusDial = frame.getVirtualFocusDial();

            System.out.printf("Robot Active! Starting code: %04d | Focus at Disk %d%n", currentNumber, virtualFocusDial);

            while (currentNumber <= targetNumber && Main.isRobotRunning) {
                if (Thread.currentThread().isInterrupted()) return;

                if (virtualFocusDial == 3) {
                    System.out.printf("%n[TARGET] -> %03d_ (Cracking range %04d - %04d)%n",
                            currentNumber / 10, currentNumber, currentNumber + 9);

                    // 1. Turn on red animation color, do not touch history yet (false)
                    operationCode = 3;
                    // 1. Simply turn on the red spinner color on the display, do not touch history (false)
                    frame.updateDetectedCode(currentNumber, virtualFocusDial, operationCode, false);

                    final int completedCode = currentNumber;

                    // 2. Robot spins the drum
                    hardware.pressSpin();

                    // 3. Send a SINGLE signal to history and progress bar after spinning completes
                    frame.updateDetectedCode(completedCode, virtualFocusDial, operationCode, true);

                    int oldNumber = currentNumber;
                    currentNumber += 10;
                    if (currentNumber >= 10000) break;

                    int[] nextDigits = splitNumberToDigits(currentNumber);
                    int[] oldDigits = splitNumberToDigits(oldNumber);

                    for (int dialToChange = 0; dialToChange < 3; dialToChange++) {
                        if (Thread.currentThread().isInterrupted() || !Main.isRobotRunning) return;

                        if (oldDigits[dialToChange] != nextDigits[dialToChange]) {
                            shiftFocusToDial(dialToChange);

                            int stepsToTarget = (nextDigits[dialToChange] >= oldDigits[dialToChange]) ?
                                    (nextDigits[dialToChange] - oldDigits[dialToChange]) :
                                    (10 - oldDigits[dialToChange]) + nextDigits[dialToChange];

                            operationCode = 2; // ORANGE for prefix clicks

                            for (int s = 0; s < stepsToTarget; s++) {
                                if (!Main.isRobotRunning) return;

                                int visualNumber = calculateIntermediateNumber(oldDigits, nextDigits[dialToChange], dialToChange, s + 1);

                                // Single prefix click: update digits, but IGNORE history (false)
                                frame.updateDetectedCode(visualNumber, virtualFocusDial, operationCode, false);

                                hardware.pressPlus();
                            }
                        }
                    }
                } else {
                    shiftFocusToDial(3);
                }
            }

            if (currentNumber > 9999) {
                System.out.println("\nFull brute force cycle completed.");
                Main.isRobotRunning = false;
                frame.setGuiToPausedState();
            }
        } catch (InterruptedException e) {
            System.out.println("[4-DIAL] Stream stopped by user.");
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.out.println("Critical error: " + e.getMessage());
        } finally {
            hardware.releaseF();
        }
    }

    private void updateGuiDisplay(int number, int activeDial) {
        frame.updateDetectedCode(number, activeDial, operationCode, false);
    }

    private void shiftFocusToDial(int dialToChange) throws Exception {
        if (virtualFocusDial != dialToChange) {
            int stepsNeeded = (dialToChange > virtualFocusDial) ?
                    (dialToChange - virtualFocusDial) : (4 - virtualFocusDial) + dialToChange;

            System.out.printf("Focus shift (Move): from disk %d to disk %d. Clicks: %d%n",
                    virtualFocusDial, dialToChange, stepsNeeded);

            // When switching focus, light up YELLOW color (1)
            operationCode = 1;

            for (int s = 0; s < stepsNeeded; s++) {
                if (!Main.isRobotRunning) return;
                hardware.pressMove();
            }
            virtualFocusDial = dialToChange;

            // Immediately display the new focus on the display
            updateGuiDisplay(currentNumber, virtualFocusDial);
        }
    }

    private int[] splitNumberToDigits(int number) {
        int[] digits = new int[4];
        String str = String.format("%04d", number);
        for (int i = 0; i < 4; i++) {
            digits[i] = Character.getNumericValue(str.charAt(i));
        }
        return digits;
    }

    // Helper method for visually stepping through prefix numbers in the GUI during +1 clicks
    private int calculateIntermediateNumber(int[] oldDigits, int targetDigit, int dialIndex, int currentStep) {
        int[] tempDigits = oldDigits.clone();
        tempDigits[dialIndex] = (oldDigits[dialIndex] + currentStep) % 10;
        return tempDigits[0] * 1000 + tempDigits[1] * 100 + tempDigits[2] * 10 + tempDigits[3];
    }
}