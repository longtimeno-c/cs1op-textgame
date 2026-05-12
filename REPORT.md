# REPORT

**Module Code:** CS1OP

**Assignment Title:** Text game incorporating design patterns, testing and report

**Student Number:** 34005186

**Actual hrs spent:** 35

**AI Tools Used:** ChatGPT 4.1

**Repository URL:** https://csgitlab.reading.ac.uk/cf005186/cs1op-textgame

---

## 1. Introduction

The Forgotten Dungeon is a text-based adventure game written in Java. The player wakes up in a dungeon cell and has to explore rooms, pick up items, fight enemies, and ultimately escape. The game is played entirely through typed commands in the terminal - things like `go north`, `take sword`, `attack`, and `use key`.

I built it for the CS1OP module to demonstrate the module learning outcomes in practice: object-oriented design, use of software patterns, testing, and technical reporting. Three design patterns were used: Singleton, Factory, and Observer. The Observer pattern was implemented with help from AI (ChatGPT 4.1), which is discussed later in the report.

The game has 7 rooms connected by compass directions, several items the player can collect and use, three enemy types created through a factory, and a win condition that requires finding the amulet and reaching the exit.

This report follows the marking headings directly: Introduction; analysis of AI support in software development; analysis of software patterns in the project; testing; ethical and legal considerations; conclusion; references; and an appendix containing the ChatGPT prompt and output.

---

## 2. Analysis of AI Support in Software Development

### 2.1 How AI Was Used

I used ChatGPT 4.1 to generate the Observer pattern implementation. Specifically, I asked it to write `EventManager` and `GameLogger`. I already had a `GameObserver` interface, so I gave ChatGPT that interface and described what I needed. The prompt asked for simple, well-commented Java code with no packages or frameworks.

### 2.2 Benefits

ChatGPT produced both classes in full. `EventManager` had `subscribe`, `unsubscribe`, and `notify` methods. `GameLogger` used a switch statement to format different event types such as `ROOM_ENTER`, `COMBAT`, and `GAME_OVER`. The output was clean and matched the style of my existing code.

The main benefit was speed: standard boilerplate was produced quickly, letting me focus on integration and gameplay behaviour.

### 2.3 Challenges and Limitations

I did not use the generated code blindly. I reviewed it for correctness and project fit before integrating it. The substantial work I did myself was wiring it into the game: creating an `EventManager` instance in the `Game` constructor, subscribing a `GameLogger` to it, and adding `eventManager.notify(...)` calls throughout `Game.java` at the right moments.

One limitation of AI-generated code is that it can appear correct while hiding misunderstandings. For this reason, I treated the output as a draft to verify, not as an authoritative source.

### 2.4 Overall Impact on Learning and Development

AI was most useful for accelerating implementation of a known pattern, but it did not replace understanding. The educational value came from reviewing the generated code, checking whether it fit my architecture, and integrating it correctly. This reinforced my understanding of loose coupling and event-driven design.

## 3. Analysis of Software Patterns in the Project

### 3.1 Object-Oriented Design

The game is built around several classes that each represent a clear concept: `Room`, `Player`, `Enemy`, `Item`, `Game`. Rather than putting everything in one file, separating concerns into classes makes the code easier to read, change, and test. For example, `Room` knows nothing about combat - it only manages its exits, items, and enemy. `Player` knows nothing about rooms other than which one it is currently in.

Both `Player` and `Enemy` extend an abstract `Character` base class. They share common attributes - a name, health points, the ability to take damage, and an `isAlive()` check - so these are defined once in `Character`. The `getAttackPower()` method is declared abstract, because each subclass provides its own implementation: `Player` returns a configurable `attackPower` field; `Enemy` returns its `damage` stat. This avoids code duplication and makes the relationship between the two classes explicit.

### 3.2 Design Patterns

#### Singleton - `Game` Class

The Singleton pattern ensures there is only ever one instance of the `Game` class. This makes sense because there should only be one game running at a time, and other parts of the code need to access it.

I implemented it with a private constructor and a static `getInstance()` method that creates the instance on first call and returns the same one after that. This is the simplest version of Singleton - it is not thread-safe, but that does not matter here since the game is single-threaded.

**Benefits:** Prevents accidental creation of multiple game instances and gives a global access point to the game engine.

**Drawbacks:** State carries over between calls, which can complicate testing. Some developers argue Singleton is overused and is essentially just a global variable with extra steps.

**Alternative:** I could have created a single `Game` object in `main()` and passed it around. In practice, Singleton is less compelling than Factory and Observer in this project, because dependency injection from `main()` would also have worked cleanly. I used it mainly to demonstrate controlled single-instance game state.

#### Factory - `EnemyFactory` Class

The Factory pattern is used to create enemies. Instead of calling `new Enemy(...)` with specific stats scattered throughout the code, I call `EnemyFactory.createEnemy("goblin")` and it returns the right enemy with the correct health and damage values already set.

**Benefits:** Enemy creation is centralised. If I want to add a new enemy type or change a goblin's stats, only `EnemyFactory` needs to change. The rest of the code is unaffected.

**Drawbacks:** For a game with only three enemy types it is arguably over-engineering. But it demonstrates the pattern clearly and would scale naturally if more enemies were added.

**Alternative:** Enemies could be created directly in `setupRooms()` with `new Enemy("Goblin", 30, 5)`, but that scatters creation logic and hard-codes stats across the codebase.

#### Observer - `EventManager` and `GameLogger`

The Observer pattern lets parts of the code react to events without being tightly coupled to the source of those events. The `EventManager` holds a list of `GameObserver` implementations and notifies them when something significant happens. `GameLogger` is one such observer - it formats and prints log messages to the console.

The strength of the pattern is extensibility: a new observer (for example, an achievement tracker or a statistics counter) can be added later without touching any game logic.

**Benefits:** Decouples the event source from the event handler. Clean separation of concerns. Easy to extend.

**Drawbacks:** For a small project it adds complexity, and the log output can be noisy during gameplay. It is overhead for just printing messages, but it demonstrates the pattern correctly.

**Alternative:** Putting `System.out.println` calls directly in game logic would work, but it would mix concerns and make the logging harder to turn off, extend, or redirect.

---

## 4. Testing

### 4.1 Testing Strategy

I used unit, integration, and system testing. Unit and integration tests were implemented with JUnit 5 in the `tests/` directory; system testing was done manually through gameplay scenarios.

The goal was regression prevention. As mechanics changed during development, automated tests provided quick feedback that existing behaviour still worked.

Tests were run with the following commands:

```bash
javac -cp lib/junit-platform-console-standalone-1.9.3.jar:src -d out/test src/*.java tests/*.java
java -jar lib/junit-platform-console-standalone-1.9.3.jar --class-path out/test --scan-class-path
```

### 4.2 Unit Testing

Unit tests target single classes in isolation so failures are easy to locate.

#### `PlayerTest` (14 tests)

`Player` received the most coverage because it is central to combat and inventory. Tests verify:

- Initial state (`health`, `attackPower`, empty inventory)
- Combat behaviour (`takeDamage`, `isAlive`, zero-health boundary)
- Inventory operations (add/get/remove/has item, including case-insensitive lookup)
- State mutation (`setHealth`, `setAttackPower`, `setCurrentRoom`)

The most important edge case is health clamping at zero, which prevents invalid negative-health states.

#### `RoomTest` (13 tests)

`Room` tests verify navigation and environment state:

- Exit setup and invalid-direction handling
- Item add/remove behaviour (including case-insensitive removal)
- Lock state behaviour for gated progression
- Enemy assignment
- Description output reflecting items, enemies, and exits

Description checks matter because text output is the player's only view of the world.

#### `EnemyFactoryTest` (5 tests)

These tests verify the Factory pattern contract:

- Correct stats for goblin, skeleton, and dragon
- Graceful handling of unknown types (`null`)
- Case-insensitive creation requests

### 4.3 Integration Testing

#### `GameTest` (2 tests)

`GameTest` acts as an integration smoke test because `Game.getInstance()` triggers full initialisation (rooms, exits, enemies, items, and observer wiring).

| Test | What it verifies |
|---|---|
| `testSingletonNotNull` | Full setup completes without error |
| `testSingletonReturnsSameInstance` | Two calls to `getInstance()` return the identical object - the Singleton contract holds |

This catches major setup failures but does not fully validate state correctness (for example, exact enemy placement). More detailed state assertions would require additional getters or refactoring for testability.

### 4.4 System Testing

System testing was performed manually as black-box gameplay.

**Scenarios tested:**

| Scenario | Steps | Expected result | Outcome |
|---|---|---|---|
| Win condition | Collect the amulet, fight or bypass enemies, reach the exit room with the amulet in inventory | Game prints win message and exits | Pass |
| Death by combat | Fight the dragon with no weapon upgrade; take enough hits | Game prints game-over message | Pass |
| Locked room | Attempt to enter the exit room without the key | Game refuses entry with a message | Pass |
| Locked room (with key) | Pick up the key, then attempt to enter the exit room | Entry succeeds | Pass |
| Invalid command | Type a random string | Game prints an unrecognised command message and continues | Pass |
| Invalid direction | Type `go up` | Game reports no exit in that direction | Pass |
| Item boost | Pick up a weapon, then check that attack power increases | `attack` command deals more damage | Pass |
| Healing item | Use a health potion when damaged | Health increases but does not exceed 100 | Pass |

Manual testing is less precise than automated assertions, but it revealed full-flow issues such as output ordering and command-parser edge cases.

### 4.5 Test Results and Conclusions

**Automated test results (34 tests, 0 failures):**

```
Test run finished after 92 ms
[34 tests found]
[34 tests successful]
[0 tests failed]
```

All 34 automated tests pass. Combined with the manual system test results, this gives confidence that:

- Each class behaves correctly on its own (unit tests).
- The components assemble into a working game without errors (integration test via `GameTest`).
- The end-to-end gameplay scenarios - including win, lose, locked rooms, item use, and invalid input - all behave as expected (system tests).

One area not covered by the automated suite is the Observer pattern's runtime behaviour: there are no tests that verify `GameLogger` prints the correct message when `EventManager.notify()` is called. This is because `GameLogger` writes to `System.out`, and capturing console output in JUnit requires additional setup that was out of scope. In a larger project, this would be addressed by passing a logger through dependency injection so it could be replaced with a test double.

---

## 5. Ethical and Legal Considerations

### 5.1 AI in Education

Using AI tools like ChatGPT in coursework raises questions about what counts as the student's own work. In my case, I used AI for two specific classes and did the rest myself. I think this is fair - AI was a tool, not a replacement. The key is being transparent about it, which is why I have documented exactly what was generated and what I did.

There is a risk that students could use AI to generate an entire project and not learn anything. That would defeat the purpose. But used carefully - for specific tasks, with proper review - AI can actually support understanding. I had to read the generated code, understand the Observer pattern, and integrate it properly. That process taught me more than just reading about it.

### 5.2 Code Ownership and Academic Integrity

When AI generates code, the question of ownership is not fully settled. The terms of service for tools like ChatGPT generally allow users to use the output, but it is worth considering whether AI-generated code might reflect patterns from copyrighted training data. For a university project this is not a practical concern, but it matters in commercial and open-source contexts.

This module permits AI use for one design pattern, with proper documentation. I have followed that by only using AI for the Observer pattern and documenting it fully. Using AI without declaring it would be dishonest - the same as copying from another student.

### 5.3 Accessibility and Wider Considerations

AI tools could make programming more accessible. Students who struggle with syntax can use AI to get a starting point and learn from it. But there is a flip side: students with access to better AI tools (paid versions, lower latency) may have an unfair advantage over those without.

There is also a risk of over-reliance. If a student uses AI to generate everything, they may pass an assignment without gaining the underlying skills. AI works best as a learning aid when the student is engaged with what it produces - not as a way to avoid engagement altogether.

### 5.4 Data Handling and Privacy

This project does not collect, store, or process personal data, so data protection concerns such as GDPR compliance are minimal in its current form. However, if the game were extended to include user accounts, analytics, cloud saves, or online multiplayer features, then issues such as consent, data minimisation, secure storage, and access rights would need to be considered carefully.

## 6. Conclusion

This project showed that object-oriented design, software patterns, and testing are most effective when used together rather than treated as separate tasks. The patterns improved structure and extensibility, while testing gave confidence that the design behaved correctly in practice.

AI was useful as a support tool for implementing a standard pattern, but it did not replace understanding. The educational value came from reviewing, integrating, and critically assessing the generated code.

Overall, the work met the core module aims by combining design quality with verification. If extended further, the next improvements would be deeper integration tests for full game state and explicit tests for Observer logging behaviour.

---

## 7. References

1. Gamma, E., Helm, R., Johnson, R. and Vlissides, J. (1994) *Design Patterns: Elements of Reusable Object-Oriented Software*. Addison-Wesley.
2. Freeman, E. and Robson, E. (2004) *Head First Design Patterns*. O'Reilly Media.
3. Oracle (2024) *Java SE 11 Documentation*. Available at: https://docs.oracle.com/en/java/javase/11/docs/api/ (Accessed: March 2026).
4. JUnit Team (2023) *JUnit 5 User Guide*. Available at: https://junit.org/junit5/docs/current/user-guide/ (Accessed: March 2026).
5. OpenAI (2024) *ChatGPT 4.1*. Available at: https://chat.openai.com (Accessed: March 2026). Used to generate the `EventManager` and `GameLogger` classes for the Observer pattern.
6. Refactoring.Guru (2024) *Observer Design Pattern*. Available at: https://refactoring.guru/design-patterns/observer (Accessed: March 2026).
7. Refactoring.Guru (2024) *Factory Method Design Pattern*. Available at: https://refactoring.guru/design-patterns/factory-method (Accessed: March 2026).
8. Refactoring.Guru (2024) *Singleton Design Pattern*. Available at: https://refactoring.guru/design-patterns/singleton (Accessed: March 2026).

---

## 8. Appendix: ChatGPT Prompt and Output

I already had the `GameObserver` interface:

```java
public interface GameObserver {
    void onEvent(String event, String data);
}
```

### Prompt (abridged)

I asked ChatGPT 4.1 to generate two plain Java classes:

- `EventManager` with `subscribe`, `unsubscribe`, and `notify`
- `GameLogger` implementing `GameObserver` and printing formatted logs for events such as `ROOM_ENTER`, `ITEM_PICKUP`, `COMBAT`, and `GAME_OVER`

I also requested simple code with no packages, no frameworks, and no `main` method.

### Output Summary

ChatGPT returned valid implementations of both classes. The generated `EventManager` used a `List<GameObserver>` and iterated through observers in `notify`. The generated `GameLogger` used a switch statement for event-specific messages and a default fallback.

### What I Used

I used the generated classes and integrated them manually in `Game.java` by:

- Creating an `EventManager` instance
- Subscribing a `GameLogger`
- Triggering `eventManager.notify(...)` at key gameplay points

This integration work required deciding event boundaries and payloads, which was the main learning step beyond code generation.