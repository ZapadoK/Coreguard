# Coreguard: Radial Core Defense (Java Swing)

A stationary radial tower-defense game inspired by Coreshatter. The Core in the middle
auto-shoots everything inside its range circle while enemies converge from all sides.

## Run (JDK 17+; built and tested on JDK 21)
    mkdir out
    javac -d out src/*.java
    java -cp out Main

Or open the `src` folder in NetBeans / IntelliJ (new project from existing sources) and run `Main`.

## Controls
- Click an enemy: focus fire     - SPACE: Shatter Pulse (12 s cooldown)
- 1-6: buy upgrades              - P: pause      - N: skip break to next wave

Scores are saved to `coreguard_scores.csv` (created next to where you run the game).

## OOP map
- Encapsulation: Core, Enemy, GameEngine, ScoreEntry (private fields + validated methods)
- Inheritance: GameObject -> Core/Enemy/Bullet/Shockwave; Enemy -> Grunt/Runner/Tank/Boss; BaseUpgrade -> 6 upgrades
- Polymorphism: overridden getCurrentSpeed()/takeDamage()/update()/draw()/applyEffect(), called via GameObject / Upgrade references
- Abstraction: abstract GameObject, Enemy, BaseUpgrade; interface Upgrade
