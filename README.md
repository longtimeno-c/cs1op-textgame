# CS1OP – The Forgotten Dungeon

A text-based adventure game built in Java for the CS1OP Object-Oriented Programming module at the University of Reading.

## AI Use Declaration

Artificial Intelligence (ChatGPT 4.1) was used in certain areas of this project, specifically:
- The implementation of the Observer pattern (`EventManager` and `GameLogger`).
- Formatting and structuring parts of this README.

For full details and reflection on AI involvement, see the report.

## Game Overview

You awaken in a dark dungeon cell with no memory of how you got there. Your goal is to explore the dungeon, collect useful items, fight enemies, and escape through the exit. To win, you must find the **amulet** and reach the **Dungeon Exit** with it in your inventory.

The dungeon contains 7 interconnected rooms, enemies of varying difficulty, locked doors, and items that aid your survival.

## How to Run

Make sure you have Java 11+ installed.

**Compile and run the game:**
```bash
cd src
javac Main.java
java Main
```

## How to Run Tests

Tests use JUnit 5 via the standalone console launcher in `lib/`.

**Compile tests:**
```bash
javac -cp lib/junit-platform-console-standalone-1.9.3.jar:src -d out/test src/*.java tests/*.java
```

**Run tests:**
```bash
java -jar lib/junit-platform-console-standalone-1.9.3.jar --class-path out/test --scan-class-path
```

## Game Commands

| Command | Description |
|---------|-------------|
| `look` | Look around the current room |
| `go <direction>` | Move north, south, east, or west |
| `take <item>` | Pick up an item from the room |
| `use <item>` | Use an item (e.g. key, potion, sword, scroll) |
| `attack` | Attack an enemy in the current room |
| `inventory` | View your inventory |
| `health` | Check your current health |
| `help` | Show available commands |
| `quit` | Quit the game |

## Project Structure

```
cs1op-textgame/
├── src/            # Java source files
│   ├── Main.java           # Entry point
│   ├── Game.java           # Game engine (Singleton)
│   ├── Player.java         # Player character
│   ├── Room.java           # Room/location
│   ├── Item.java           # Items
│   ├── Enemy.java          # Enemy characters
│   ├── EnemyFactory.java   # Enemy creation (Factory)
│   ├── GameObserver.java   # Observer interface
│   ├── EventManager.java   # Event system (Observer)
│   └── GameLogger.java     # Event logger (Observer)
├── tests/          # JUnit 5 test files
├── lib/            # JUnit standalone jar
├── resources/      # Game data files (if any)
├── README.md       # This file
├── REPORT.md       # Reflective report
└── .gitignore
```

## Design Patterns Used

1. **Singleton** – `Game` class ensures only one game engine instance exists
2. **Factory** – `EnemyFactory` centralises enemy creation by type string
3. **Observer** – `EventManager` and `GameLogger` handle game event notifications (AI-assisted implementation)

## Author

The Student
Use of AI declared.