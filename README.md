<img width="1195" height="549" alt="screenshot1" src="https://github.com/user-attachments/assets/07a5a9f5-dd58-4416-98fe-5b0d2511f377" />
<img width="1359" height="751" alt="screenshot2" src="https://github.com/user-attachments/assets/89b35639-b49b-4d91-8039-3ec60311a30d" />

# DayZ CLR – Combination Lock Robot

**DayZ CLR** is a Java-based automation tool for brute‑forcing 3‑dial and 4‑dial combination locks in the game *DayZ*.  
It uses **timing‑based virtual inputs** (not computer vision) to simulate key presses, making it lightweight, CPU‑friendly, and reliable even with dynamic in‑game lighting and character sway.

> ⚠️ **Important**: This robot works only on **vanilla (unmodded) servers**.  
> On servers with anti‑raid or anti‑cheat modifications, using this tool may get your character killed or lead to a ban – use at your own risk.

---

## ✨ Features

- **Two lock modes** – supports both 4‑dial (0000–9999) and 3‑dial (000–999) combination locks.
- **Timing‑based automation** – simulates `F` key presses with calibrated durations (Move, +1 increment, Spin).
- **Live progress tracking** – visual progress bar + torrent‑style history bar showing which tens have been checked.
- **Interactive GUI** – manually adjust the lock state (spinners) and focus dial (arrows) even while paused.
- **Global hotkeys** – control the robot without alt‑tabbing:
    - `Shift + L` – Start brute‑forcing
    - `Shift + P` – Pause / resume
    - `Shift + R` – Full reset
- **Elapsed timer** – shows working time, colour‑coded (green = running, orange = paused).
- **Log console** – built‑in console output redirection inside the GUI.

---

## 🧠 How It Works

The robot does **not** read the lock’s visual state. Instead, it relies on precise timing:

1. The user sets the starting code and dial focus (via the GUI or manual in‑game adjustment).
2. The robot iterates through all possible combinations in **increments of 10**.
3. For each tens block (e.g., `0120`–`0129`), it:
    - Moves focus to the **units dial** (dial index 3).
    - Simulates a **long press** of the `F` key (≈7 seconds) to spin through all 10 unit values.
    - Marks the block as completed in the history bar.
    - Increments the prefix (higher digits) by clicking `+1` the required number of times, with intermediate GUI updates.

All key press durations are calibrated to match in‑game animation times.

---

## 📦 Requirements

- **Java 11** or later (the project uses `java.awt.Robot` and `Swing`).
- **JNativeHook** library (for global keyboard listening) – included in the project dependencies.
- A Windows/Linux/macOS system with a working keyboard hook.

---

## 🛠️ Building & Running

### Option 1: Run from source (IDE)

1. Clone the repository:
   ```bash
   git clone https://github.com/yourusername/DayZ-CLR.git
   ```
2. Import the project into your favourite IDE (Eclipse, IntelliJ, NetBeans) as a Java project.
3. Ensure the `JNativeHook` JAR is on the classpath (the library is included in the `lib/` folder or via Maven).
4. Compile and run `Main.java`.

### Option 2: Build a JAR with dependencies

You can use Maven or manually package the classes. Example with Maven (if you have a `pom.xml`):

```bash
mvn clean compile assembly:single
```

Then run:

```bash
java -jar target/DayZ-CLR-jar-with-dependencies.jar
```

*(If you don't use Maven, include `jnativehook` in the classpath when running.)*

---

## 🎮 Usage

1. **Launch the application** – the GUI window appears.
2. **Select lock mode** – choose `4-DIAL Lock` or `3-DIAL Lock`.
3. **Set the starting combination** using the spinners (click arrows or type numbers).
4. **Use the left/right arrow buttons** to move the yellow highlight to the dial you want to edit.
5. **Press `START`** (or hit `Shift + L`) to begin brute‑forcing.
    - The GUI will lock all controls except the PAUSE/RESET buttons.
    - The progress bar and torrent bar update in real time.
6. **To pause** (e.g., to manually adjust the lock in‑game), press `PAUSE` or `Shift + P`. The robot stops and controls become editable.
7. **To resume**, press `START` again. The robot continues from the last displayed code.
8. **To reset** everything to zero, press `RESET` or `Shift + R`.

---

## ⌨️ Global Hotkeys

| Hotkey      | Action                                  |
|-------------|-----------------------------------------|
| `Shift + L` | **Start** brute‑forcing (if paused)     |
| `Shift + P` | **Pause** (if running)                  |
| `Shift + R` | **Full reset** (stops robot, clears progress and timer) |

Hotkeys work even when the GUI is not in focus (global hook).

---

## ⚠️ Important Notes

- The robot sends **virtual key presses** of the `F` key (DayZ’s default interaction key).  
  Make sure your in‑game keybind for `F` is unchanged.
- The timings are calibrated for **normal server performance** (no high lag).  
  If the lock animation is slower/faster, you may need to adjust `Thread.sleep()` values in `HardwareController.java`.
- **Do not use** this tool on servers with anti‑raid plugins (e.g., base building with code lock protection) – it may not work correctly and could cause your character to die.
- Always test in a safe environment first (offline or low‑pop server) to verify the timings.

---

## 🛡️ Disclaimer

This tool is provided for **educational and informational purposes only**.  
The author is not responsible for any consequences (including but not limited to bans, character deaths, or game account suspensions) arising from its use.  
It is the user’s responsibility to ensure compliance with the server’s rules and the game’s Terms of Service.

---

## 📄 License

This project is licensed under the **MIT License** – see the [LICENSE](LICENSE) file for details.

---

## 🙏 Acknowledgements

- Built with [JNativeHook](https://github.com/kwhat/jnativehook) for global keyboard input.
- Inspired by the DayZ community’s need for efficient lock brute‑forcing tools.

---

## 📬 Contributing

Pull requests and issue reports are welcome. Please keep the code clean and document any new features or changes.

---

**Happy cracking – but play fair!** 🔐
