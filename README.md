# Galaxy Defender

Dual-mode pixel space shooter written in Java Swing for the Visual Programming course.

## Team

- Mustafa Emre Çelebi
- Ahmet Can Yanık
- İmran Magomedov

## Modes

- **Classic Campaign**: 4 chapters, each with 3 waves and a boss fight (Mothership, Hive Queen, War Fortress, Void Eye)
- **Endless Asteroids**: survive as long as possible while the asteroid field speeds up every 15 seconds

## Features

- 4 ships with different stats, weapons and special abilities (Falcon, Viper, Titan, Nova)
- Spinning dash with invulnerability frames
- 7 power-ups: Twin Shot, Rapid Fire, Barrier, 1UP, Energy, Time Warp, Mega Bomb
- Original chiptune music and sound effects generated in code with `javax.sound`
- Pixel art sprites drawn from code, no image or sound files

## Controls

| Key | Action |
|---|---|
| WASD / Arrows | Move |
| Space | Fire |
| E / Shift | Ship ability |
| Q / Ctrl | Dash |
| P / Esc | Pause |
| M | Sound on/off |

## Running

Open the project in NetBeans and run it, or from the terminal:

```
javac -d build/classes src/proje/*.java
java -cp build/classes proje.GalaxyDefender
```

Requires JDK 17 or newer.
