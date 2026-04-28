import Dice.FixedDiceShaker;
import Dice.RandomDiceShaker;
import Strategy.BounceBackEndRule;
import Strategy.IgnoreHitRule;
import Strategy.NoWormholeRule;
import Strategy.OvershootEndRule;
import Strategy.StayHitRule;
import Strategy.WormholeRule;

public class Main {

    public static void main(String[] args) {

        // Game 1: Basic game = overshoot wins, hits ignored, no wormholes

        System.out.println("=== Game 1: Basic game, 2 dice (fixed rolls) ===");
        Game game1 = new Game(
                new FixedDiceShaker(new int[]{12, 10, 12}),
                new OvershootEndRule(),
                new IgnoreHitRule(),
                new NoWormholeRule(),
                "Player can land on or overshoot the END position to win",
                "HITS are ignored, multiple players can occupy the same position",
                "Wormholes are ignored");
        game1.play();

        System.out.println();

        // Game 2: Exact end (bounce back), hits ignored, no wormholes

        System.out.println("=== Game 2: Bounce back end rule, 2 dice (fixed rolls) ===");
        Game game2 = new Game(
                new FixedDiceShaker(new int[]{9, 10, 10, 9, 12, 7, 2, 2}),
                new BounceBackEndRule(),
                new IgnoreHitRule(),
                new NoWormholeRule(),
                "Player must land exactly on the END position to win else the player bounces back",
                "HITS are ignored, multiple players can occupy the same position",
                "Wormholes are ignored");
        game2.play();

        System.out.println();

        // Game 3: Stay hit rule, overshoot wins, no wormholes

        System.out.println("=== Game 3: Stay-hit rule, 2 dice (fixed rolls) ===");
        Game game3 = new Game(
                new FixedDiceShaker(new int[]{12, 6, 6, 12, 5, 6}),
                new OvershootEndRule(),
                new StayHitRule(),
                new NoWormholeRule(),
                "Player can land on or overshoot the END position to win",
                "Player's turn is forfeit if the player would HIT another player",
                "Wormholes are ignored");
        game3.play();

        System.out.println();

        // Game 4: Wormhole teleport, overshoot wins, hits ignored

        System.out.println("=== Game 4: Teleport through wormholes, 2 dice (fixed rolls) ===");
        Game game4 = new Game(
                new FixedDiceShaker(new int[]{3, 2, 12, 10, 2, 3}),
                new OvershootEndRule(),
                new IgnoreHitRule(),
                new WormholeRule(new int[][]{{4, 9}, {23, 19}}),
                "Player can land on or overshoot the END position to win",
                "HITS are ignored, multiple players can occupy the same position",
                "Player is teleported to the other end of the wormhole");
        game4.play();

        System.out.println();

        // Game 5: Single die, random rolls, overshoot wins
        System.out.println("=== Game 5: Single die, random rolls ===");
        Game game5 = new Game(
                new RandomDiceShaker(1),
                new OvershootEndRule(),
                new IgnoreHitRule(),
                new NoWormholeRule(),
                "Player can land on or overshoot the END position to win",
                "HITS are ignored, multiple players can occupy the same position",
                "Wormholes are ignored");
        game5.play();

        System.out.println();

        // Game 6: Two dice, random, bounce back, stay hit
        System.out.println("=== Game 6: Two dice random, bounce back + stay hit ===");
        Game game6 = new Game(
                new RandomDiceShaker(2),
                new BounceBackEndRule(),
                new StayHitRule(),
                new NoWormholeRule(),
                "Player must land exactly on the END position to win else the player bounces back",
                "Player's turn is forfeit if the player would HIT another player",
                "Wormholes are ignored");
        game6.play();
    }
}
