# Snakes and Ladders Simulation

## Overview

This is a Java console application that simulates a board game loosely based on Snakes and Ladders, built for the 6G5Z0039 Software Design and Architecture module.

---

## Variations Implemented

| Variation | Status | Description |
|-----------|--------|-------------|
| Single Die | ✅ | `Dice` accepts a `numberOfDice` parameter (1 or 2) |
| Exact End (Bounce Back) | ✅ | `BounceBackEndRule` — player bounces off the end if they overshoot |
| Overshoot End | ✅ | `OvershootEndRule` — player wins by landing on or past the end |
| Hit (Stay) | ✅ | `StayHitRule` — turn is forfeit if move would land on another player |
| Hit (Ignore) | ✅ | `IgnoreHitRule` — both players can occupy the same position |
| Teleport (Wormhole) | ✅ | `WormholeRule` — player is teleported to the other end of a wormhole |
| No Teleport | ✅ | `NoWormholeRule` — wormholes are ignored |

The `Main.java` runs six games demonstrating each variation. Games can be configured without recompiling — simply choose different strategy implementations when constructing `Game`.

---

## Design Patterns Used

### Strategy Pattern

The game uses the **Strategy pattern** for all three variable game rules.

**Why:** The board game designers need to run the simulation with different combinations of rules. Using the Strategy pattern means each rule can be swapped at runtime without changing the game logic. This avoids large `if/else` or `switch` blocks in `Game.play()`.

**Where:**

- `EndRuleStrategy` — interface with two implementations:
  - `OvershootEndRule`: player wins by landing on or past the end position
  - `BounceBackEndRule`: player bounces back if they overshoot the end

- `HitRuleStrategy` — interface with two implementations:
  - `IgnoreHitRule`: always returns `true` (move is always allowed)
  - `StayHitRule`: returns `false` if the new position is occupied (turn is forfeit)

- `TeleportRuleStrategy` — interface with two implementations:
  - `NoWormholeRule`: returns the position unchanged
  - `WormholeRule`: maps wormhole entrance positions to their exit positions using a `HashMap`

```
EndRuleStrategy         HitRuleStrategy         TeleportRuleStrategy
      |                       |                          |
OvershootEndRule        IgnoreHitRule              NoWormholeRule
BounceBackEndRule       StayHitRule                WormholeRule
```

---

## SOLID Principles Applied

### Single Responsibility Principle (SRP)
Each class has one clear job:
- `Dice` — rolls dice
- `Board` — stores board dimensions
- `Red` / `Blue` — track player position and apply movement rules
- `Game` — orchestrates turns, detects wins, and outputs results
- Each strategy class — applies a single rule variant

### Open/Closed Principle (OCP)
The `Game` class is open for extension (new strategy implementations) but closed for modification. Adding a new end rule only requires creating a new class implementing `EndRuleStrategy` — no changes to `Game` or `Player`.

### Liskov Substitution Principle (LSP)
Any `EndRuleStrategy` implementation can be substituted for another without changing the behaviour expected by `Red`, `Blue`, or `Game`. The same applies to `HitRuleStrategy` and `TeleportRuleStrategy`.

### Interface Segregation Principle (ISP)
Rule interfaces are kept small and focused. `EndRuleStrategy`, `HitRuleStrategy`, and `TeleportRuleStrategy` each define only the one method needed for that concern.

### Dependency Inversion Principle (DIP)
`Game` depends on the abstractions (`EndRuleStrategy`, `HitRuleStrategy`, `TeleportRuleStrategy`, `DiceShaker`) rather than concrete implementations. Concrete implementations are injected via the constructor.

---

## Architecture

The application uses **constructor-based Dependency Injection**. All dependencies (`DiceShaker`, `EndRuleStrategy`, `HitRuleStrategy`, `TeleportRuleStrategy`) are passed into the `Game` constructor. This means:

- The game logic in `Game.java` has no `new` keywords for strategies — it does not know which implementation it is using.
- Configuration and wiring of components happens in `Main.java`.
- Strategies can be swapped without touching `Game`, `Red`, or `Blue`.

### Package Structure

```
src/
├── Main.java              — entry point, wires dependencies
├── Game.java              — game loop and output
├── Board.java             — board dimensions
├── Player/
│   ├── Player.java        — player interface
│   ├── Red.java           — Red player (moves 1→25)
│   └── Blue.java          — Blue player (moves 25→1)
├── Dice/
│   ├── DiceShaker.java    — interface for dice rolling
│   ├── Dice.java          — rolls one or two dice
│   ├── FixedDiceShaker.java — fixed sequence (for testing)
│   └── RandomDiceShaker.java — random rolls
└── Strategy/
    ├── EndRuleStrategy.java
    ├── OvershootEndRule.java
    ├── BounceBackEndRule.java
    ├── HitRuleStrategy.java
    ├── IgnoreHitRule.java
    ├── StayHitRule.java
    ├── TeleportRuleStrategy.java
    ├── WormholeRule.java
    └── NoWormholeRule.java
```

---

## Evaluation

### What works well

- All four functional variations (single die, exact end, hit rule, wormhole teleport) are implemented and demonstrated.
- The use of the Strategy pattern makes the code easy to extend — a new rule only requires a new class, not changes to existing code.
- `FixedDiceShaker` allows deterministic testing with a known dice sequence, which is important for verifying correct game behaviour against the spec examples.
- `Red` and `Blue` encapsulate their own movement track and use the injected `EndRuleStrategy` for all position calculations, so game rules are not duplicated.

### Limitations

- The `Player` interface is not fully generic — `Red` and `Blue` have their tracks hardcoded. A more extensible design would allow the track to be injected.
- The current implementation only supports two players on a 5×5 board. The four-player, 6×6 board variation is not yet implemented.
- There is no Spring Boot DI container — dependency injection is done manually in `Main.java`. Migrating to Spring Boot would allow the DI configuration to be managed declaratively.
- The `Game` class handles both game logic and console output, which violates Clean Architecture's principle of separating domain logic from infrastructure (I/O). A refactor would introduce a `GameOutput` port and a `ConsoleOutputAdapter`.

### Reflection on design iterations

The first version had all game logic in a single `Game` class with `if/else` for each rule variant. Refactoring to the Strategy pattern removed conditional logic from `Game.play()` and made each rule independently testable. The `EndRuleStrategy` being used inside the `Player.advance()` method ensures that bounce-back logic is encapsulated at the movement level, not scattered throughout the game loop.
