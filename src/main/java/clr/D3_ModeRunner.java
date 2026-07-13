package clr;

public class D3_ModeRunner implements Runnable {
    private MainFrame frame;
    private HardwareController hardware;

    private int currentNumber = 0;
    private int targetNumber = 999;
    private int virtualFocusDial = 1; // In 3-digit mode we start with dial 1 (hundreds)
    private int operationCode = 1;

    public D3_ModeRunner(MainFrame frame) {
        this.frame = frame;
        this.hardware = new HardwareController();
    }

    @Override
    public void run() {
        System.out.println("\nSTARTING 3-DIAL SCRIPT");

        try {
            Thread.sleep(500);
            // Synchronize initial data from GUI
            currentNumber = frame.getCurrentLockValue() % 1000;
            virtualFocusDial = frame.getVirtualFocusDial();

            // If focus was for some reason on 0 (hidden dial), forcibly move to 1
            if (virtualFocusDial == 0) {
                virtualFocusDial = 1;
            }

            System.out.printf("Robot Active! Starting code: %03d | Focus at Disk %d%n", currentNumber, virtualFocusDial);

            while (currentNumber <= targetNumber && Main.isRobotRunning) {
                if (Thread.currentThread().isInterrupted()) return;

                // The high-speed units dial in GUI now has INDEX 3
                if (virtualFocusDial == 3) {
                    System.out.printf("%n[TARGET] -> %02d_ (Cracking range %03d - %03d)%n",
                            currentNumber / 10, currentNumber, currentNumber + 9);


                    operationCode = 3;
                    frame.updateDetectedCode(currentNumber, virtualFocusDial, operationCode, false);
                    final int completedCode = currentNumber;

                    hardware.pressSpin();
                    frame.updateDetectedCode(completedCode, virtualFocusDial, operationCode, true);

                    int oldNumber = currentNumber;
                    currentNumber += 10;
                    if (currentNumber >= 1000) break;

                    int[] nextDigits = splitNumberToDigits(currentNumber);
                    int[] oldDigits = splitNumberToDigits(oldNumber);

                    for (int dialToChange = 1; dialToChange <= 2; dialToChange++) {
                        if (Thread.currentThread().isInterrupted() || !Main.isRobotRunning) return;

                        if (oldDigits[dialToChange] != nextDigits[dialToChange]) {
                            shiftFocusToDial(dialToChange);

                            operationCode = 2;

                            int stepsToTarget = (nextDigits[dialToChange] >= oldDigits[dialToChange]) ?
                                    (nextDigits[dialToChange] - oldDigits[dialToChange]) :
                                    (10 - oldDigits[dialToChange]) + nextDigits[dialToChange];

                            for (int s = 0; s < stepsToTarget; s++) {
                                if (!Main.isRobotRunning) return;

                                int visualNumber = calculateIntermediateNumber(oldDigits, nextDigits[dialToChange], dialToChange, s + 1);

                                frame.updateDetectedCode(visualNumber, virtualFocusDial, operationCode, false);

                                hardware.pressPlus();
                            }
                        }
                    }
                } else {
                    shiftFocusToDial(3); // If focus is not on units, forcibly move it to dial 3
                }
            }

            if (currentNumber > 999) {
                System.out.println("\nFull brute force cycle completed.");
                Main.isRobotRunning = false;
                frame.setGuiToPausedState();
            }
        } catch (InterruptedException e) {
            System.out.println("[3-DIAL] Stream stopped by user.");
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.out.println("Critical error: " + e.getMessage());
        } finally {
            hardware.releaseF();
        }
    }

    private void updateGuiDisplay(int number, int activeDial) {;
        frame.updateDetectedCode(number, activeDial, operationCode, false);
    }

    private void shiftFocusToDial(int dialToChange) throws Exception {
        if (virtualFocusDial != dialToChange) {
            // In 3-digit mode, dial range is 1 to 3 (3 dials total)
            int stepsNeeded = (dialToChange > virtualFocusDial) ?
                    (dialToChange - virtualFocusDial) : (3 - virtualFocusDial) + (dialToChange - 1) + 1;

            // Simplified formula for 3 dials (cycle in range 1 -> 2 -> 3 -> 1):
            if (dialToChange < virtualFocusDial) {
                stepsNeeded = (3 - virtualFocusDial) + dialToChange;
            }

            System.out.printf("Focus shift (Move): from disk %d to disk %d. Clicks: %d%n",
                    virtualFocusDial, dialToChange, stepsNeeded);

            operationCode = 1; // Light up YELLOW when moving focus

            for (int s = 0; s < stepsNeeded; s++) {
                if (!Main.isRobotRunning) return;
                hardware.pressMove();
            }
            virtualFocusDial = dialToChange;
            updateGuiDisplay(currentNumber, virtualFocusDial);
        }
    }

    // Split number into 4 cells, but leave cell [0] empty (0) to match GUI
    private int[] splitNumberToDigits(int number) {
        int[] digits = new int[4];
        digits[0] = 0; // Hidden spinner
        String str = String.format("%03d", number); // Format strictly to 3 digits
        digits[1] = Character.getNumericValue(str.charAt(0)); // Hundreds
        digits[2] = Character.getNumericValue(str.charAt(1)); // Tens
        digits[3] = Character.getNumericValue(str.charAt(2)); // Ones
        return digits;
    }

    private int calculateIntermediateNumber(int[] oldDigits, int targetDigit, int dialIndex, int currentStep) {
        int[] tempDigits = oldDigits.clone();
        tempDigits[dialIndex] = (oldDigits[dialIndex] + currentStep) % 10;
        // Reconstruct number from indices 1, 2, and 3
        return tempDigits[1] * 100 + tempDigits[2] * 10 + tempDigits[3];
    }
}
