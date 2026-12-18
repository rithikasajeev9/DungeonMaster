# 🔥 Dungeon Master: Emberfall

A hand-drawn, turn-based roguelike built with Java Swing and pure Java2D vector art. Every scene, hero, monster, relic and flame is drawn by code. There are no image files and no extra libraries.

## 🎮 How to play

1. Pick a calling: **Warrior**, **Mage** or **Rogue**. Type a name if you like.
2. On each floor the Dungeon Master deals a **Fate Card**:
   - **Trial of Steel** — fight a guardian and claim a **relic boon**.
   - **Whisper of Fortune** — open a vault for a risk-reward gamble.
3. Floor III is the final wager: face **The Dungeon Master** and break the Ember Crown.
4. In combat, read the enemy **intent**, then choose **Attack**, **Skill**, **Guard** or **Potion**. Skills refill at the start of each fight.

Use the mouse or the keyboard: `1`–`4` for actions, `Enter` / `Space` to confirm, `Backspace` to edit your name.

## 🗺️ Realms

- The Mystic Library
- The Ghost Ship
- The Cloud City
- The Ice Palace

Each run picks one realm. It has its own enemies, vault artifact and look.

## ▶️ Build and run

```bash
javac -encoding UTF-8 -d out src/*.java
java -cp out DungeonMaster
```

Needs Java 17 or newer. The window is 1280×800 and scales to fit.
