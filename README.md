# Snakes and Ladders Simulation

A Java console application simulating a board game loosely based on Snakes and Ladders.
Built for the 6G5Z0039 Software Design and Architecture module using Spring Boot and Clean Architecture.

---

## Variations Implemented

| Variation | Status | Description |
|-----------|--------|-------------|
| Single Die | ✅ | `RandomDiceShaker(1)` — one 6-sided die per turn |
| Two Dice | ✅ | `RandomDiceShaker(2)` — two 6-sided dice per turn |
| Overshoot End | ✅ | `OvershootEndRule` — player wins by landing on or past the end |
| Exact End (Bounce Back) | ✅ | `BounceBackEndRule` — player bounces off the end if they overshoot |
| Hit (Ignore) | ✅ | `IgnoreHitRule` — multiple players can occupy the same position |
| Hit (Stay) | ✅ | `StayHitRule` — turn is forfeit if move would land on another player |
| No Teleport | ✅ | `NoWormholeRule` — wormholes have no effect |
| Teleport (Wormhole) | ✅ | `WormholeRule` — player teleports to the other end of a wormhole |
| Large Board, 4 Players | ✅ | `6x6` board with Red, Blue, Yellow and Green players |

All variations are demonstrated in `GameRunner.java` across 7 games without recompiling.

---

## Design Patterns Used

### Strategy Pattern

The **Strategy pattern** is applied to all three variable game rules. Each rule is represented by an interface in the domain layer, with concrete implementations in the infrastructure layer.

**Why:** The board game designers need to run simulations with different combinations of rules. Using Strategy means each rule can be swapped at runtime with no changes to `Game` or `Player`. This eliminates `if/else` or `switch` branching inside game logic.

**Where:**

```mermaid
classDiagram
    class EndRuleStrategy {
        <<interface>>
        +applyRule(currentIndex, steps, endIndex) int
    }
    class OvershootEndRule {
        +applyRule(currentIndex, steps, endIndex) int
    }
    class BounceBackEndRule {
        +applyRule(currentIndex, steps, endIndex) int
    }
    EndRuleStrategy <|.. OvershootEndRule
    EndRuleStrategy <|.. BounceBackEndRule

    class HitRuleStrategy {
        <<interface>>
        +allowMove(newPosition, otherPosition) bool
    }
    class IgnoreHitRule {
        +allowMove(newPosition, otherPosition) bool
    }
    class StayHitRule {
        +allowMove(newPosition, otherPosition) bool
    }
    HitRuleStrategy <|.. IgnoreHitRule
    HitRuleStrategy <|.. StayHitRule

    class TeleportRuleStrategy {
        <<interface>>
        +applyRule(position) int
    }
    class NoWormholeRule {
        +applyRule(position) int
    }
    class WormholeRule {
        -wormholes Map
        +applyRule(position) int
    }
    TeleportRuleStrategy <|.. NoWormholeRule
    TeleportRuleStrategy <|.. WormholeRule
```

### Dependency Injection (DI)

Spring Boot's DI container wires concrete implementations to interfaces. `ConsoleGameOutput` is annotated `@Component` so Spring auto-detects it and injects it wherever `GameOutputPort` is required. `GameRunner` and `GameApplication` receive their dependencies through constructor injection — no `new` keywords appear in those classes.

---

## SOLID Principles Applied

### Single Responsibility Principle (SRP)
Each class has exactly one job:
- `Board` — stores board dimensions only
- `Dice` — delegates a roll to a `DiceShaker`
- `BasePlayer` — tracks one player's position and delegates movement to `EndRuleStrategy`
- `Game` — runs the game loop; all I/O goes through `GameOutputPort`
- `ConsoleGameOutput` — prints to `System.out`; knows nothing about game rules
- Each rule class — implements one rule variant

### Open/Closed Principle (OCP)
`Game` is open for extension and closed for modification. Adding a new end rule, hit rule or teleport rule only requires a new class implementing the relevant interface. `Game.java` never needs to change.

### Liskov Substitution Principle (LSP)
Any `EndRuleStrategy` can be substituted for any other without breaking `Game` or `BasePlayer`. The same applies to `HitRuleStrategy`, `TeleportRuleStrategy`, and `DiceShaker`.

### Interface Segregation Principle (ISP)
Each rule interface declares exactly one method. `GameOutputPort` declares only `printLine` and `printBlankLine`. No class is forced to implement methods it does not use.

### Dependency Inversion Principle (DIP)
`Game` (use case) depends only on domain interfaces (`Player`, `HitRuleStrategy`, `TeleportRuleStrategy`, `GameOutputPort`). It has zero imports from the infrastructure package. Concrete objects are assembled in `GameRunner` (infrastructure) and wired by Spring.

---

## Architecture — Clean Architecture (Ports and Adapters)

The application follows the Clean Architecture style with three layers. **Dependencies only point inward**: infrastructure depends on use case, use case depends on domain. Domain has no outward dependencies at all.

```mermaid
graph TD
    subgraph Infrastructure
        GR[GameRunner]
        CG[ConsoleGameOutput]
        BP[BasePlayer]
        FDS[FixedDiceShaker]
        RDS[RandomDiceShaker]
        OR[OvershootEndRule]
        BR[BounceBackEndRule]
        IH[IgnoreHitRule]
        SH[StayHitRule]
        NW[NoWormholeRule]
        WR[WormholeRule]
    end

    subgraph UseCase
        G[Game]
        GOP[GameOutputPort interface]
    end

    subgraph Domain
        P[Player interface]
        B[Board]
        D[Dice]
        DS[DiceShaker interface]
        E[EndRuleStrategy interface]
        H[HitRuleStrategy interface]
        T[TeleportRuleStrategy interface]
    end

    GR --> G
    GR --> BP
    GR --> FDS
    GR --> RDS
    GR --> OR
    GR --> BR
    CG --> GOP
    G --> P
    G --> B
    G --> D
    G --> H
    G --> T
    G --> GOP
    BP --> P
    BP --> E
    FDS --> DS
    RDS --> DS
    D --> DS
```

### Package Structure

```
uk.ac.mmu.game/
├── GameApplication.java          ← Spring Boot entry point (@SpringBootApplication)
├── domain/
│   ├── Player.java               ← Player interface (move, peek, position)
│   ├── Board.java                ← Board dimensions
│   ├── Dice.java                 ← Delegates roll to DiceShaker
│   ├── DiceShaker.java           ← Interface for producing dice rolls
│   └── rules/
│       ├── EndRuleStrategy.java  ← Interface: what happens at the end position
│       ├── HitRuleStrategy.java  ← Interface: what happens when players collide
│       └── TeleportRuleStrategy.java ← Interface: wormhole behaviour
├── usecase/
│   ├── Game.java                 ← Game loop; pure logic, no System.out
│   └── port/
│       └── GameOutputPort.java   ← Output port interface (Ports and Adapters)
└── infrastructure/
    ├── GameRunner.java           ← @Component; assembles and runs all games
    ├── console/
    │   └── ConsoleGameOutput.java  ← @Component; adapter for System.out
    ├── dice/
    │   ├── FixedDiceShaker.java  ← Deterministic rolls for testing
    │   └── RandomDiceShaker.java ← Random rolls (supports 1 or 2 dice)
    ├── player/
    │   └── BasePlayer.java       ← Concrete player; track injected at construction
    └── rules/
        ├── OvershootEndRule.java
        ├── BounceBackEndRule.java
        ├── IgnoreHitRule.java
        ├── StayHitRule.java
        ├── NoWormholeRule.java
        └── WormholeRule.java
```

### Key Clean Architecture decisions

- **`Game.java` has no `System.out`** — it calls `GameOutputPort.printLine()`. The console adapter (`ConsoleGameOutput`) is injected by Spring at runtime. A file or GUI adapter could replace it with no changes to `Game`.
- **`Game.java` imports only domain packages** — it depends on `Player`, `Board`, `Dice`, `HitRuleStrategy`, `TeleportRuleStrategy`, and `GameOutputPort`. It has zero knowledge of `BasePlayer`, `ConsoleGameOutput`, or any concrete rule class.
- **`BasePlayer` is in infrastructure** because it is a concrete implementation of the `Player` domain interface. The player's track (the ordered array of board positions) is injected at construction, meaning the same class can represent Red, Blue, Yellow, or Green on any board size.
- **Spring DI wires the application** — `@SpringBootApplication` triggers component scanning. `ConsoleGameOutput` (`@Component`) is auto-detected and injected into `GameRunner`. `GameRunner` (`@Component`) is injected into `GameApplication`.

---

## Evaluation

### What works well

- **All 5 functional variations implemented** including the 4-player 6×6 board.
- **Clean Architecture is strictly observed**: `Game.java` has no infrastructure imports. Adding a new output target (file, GUI) requires only a new class implementing `GameOutputPort`.
- **Strategy pattern eliminates conditional logic** from the game loop. `Game.play()` contains no `if/else` for rule variants.
- **`BasePlayer` removes all duplication** between player colours. The four players in the 4-player game differ only in their injected track array — a single class handles all of them.
- **`FixedDiceShaker` enables deterministic testing** — Games 1–4 and Game 7 use fixed dice sequences from the specification, and their outputs match exactly.
- **Spring DI container** manages the component graph. No manual `new` in `GameApplication` or `GameRunner` for injected dependencies.

### Limitations and future improvements

- **No JUnit tests** — the use of `GameOutputPort` means `Game` could be unit tested with a mock output (e.g., collecting output lines into a list). This would be the next step.
- **No Save and Replay** — the game configuration and dice rolls are not persisted. A persistence port (`GameRepositoryPort`) and a file or in-memory adapter would implement this using the Repository Pattern.
- **No State Machine** — game state transitions (Ready → InPlay → GameOver) are implicit. Implementing the State pattern would give explicit state objects and prevent moves after game over.
- **`GameRunner` creates concrete objects directly** — this is acceptable as the composition root, but a declarative Spring `@Configuration` class with `@Bean` methods would make the configuration more explicit and easier to swap.
