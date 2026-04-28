import Player.Blue;
import Player.Player;
import Player.Red;
import Dice.Dice;
import Dice.DiceShaker;
import Strategy.EndRuleStrategy;
import Strategy.HitRuleStrategy;
import Strategy.TeleportRuleStrategy;

public class Game {

    private final Red red;
    private final Blue blue;
    private final Dice dice;
    private final Board board;
    private final HitRuleStrategy hitRule;
    private final TeleportRuleStrategy teleportRule;
    private final String endRuleDescription;
    private final String hitRuleDescription;
    private final String teleportDescription;

    public Game(
            DiceShaker shaker,
            EndRuleStrategy endRule,
            HitRuleStrategy hitRule,
            TeleportRuleStrategy teleportRule,
            String endRuleDescription,
            String hitRuleDescription,
            String teleportDescription) {
        this.red = new Red(endRule);
        this.blue = new Blue(endRule);
        this.dice = new Dice(shaker);
        this.board = new Board(5, 5);
        this.hitRule = hitRule;
        this.teleportRule = teleportRule;
        this.endRuleDescription = endRuleDescription;
        this.hitRuleDescription = hitRuleDescription;
        this.teleportDescription = teleportDescription;
    }

    public void play() {

        System.out.println("Board: Small, Players: 2, "
                + "Exact End: " + endRuleDescription + ", "
                + "Hit: " + hitRuleDescription + ", "
                + "Teleport: " + teleportDescription);
        System.out.println();
        System.out.println("Game Board: rows=" + board.getRows() + " columns=" + board.getColumns());
        System.out.println("Red " + red.trackDescription());
        System.out.println("Blue " + blue.trackDescription());
        System.out.println();
        System.out.println("Game State: Ready -> InPlay");
        System.out.println();

        int redTurns = 0;
        int blueTurns = 0;
        int totalTurns = 0;

        while (true) {
            // --- Red's turn ---
            redTurns++;
            totalTurns++;
            int redRoll = dice.roll();
            System.out.println("Red turn " + redTurns + " rolls " + redRoll);

            String redFrom = formatPosition(red.getPostions(), red);
            int redPeek = red.peekPosition(redRoll);

            System.out.println("Red moves from " + redFrom + " to " + formatPosition(redPeek, red));

            if (redPeek == blue.getPostions() && !red.isAtEnd()) {
                System.out.println("Red hit Blue at position Position " + redPeek);
                if (hitRule.allowMove(redPeek, blue.getPostions())) {
                    // Ignore hit: advance anyway
                    red.advance(redRoll);
                } else {
                    // Stay hit: revert
                    System.out.println("Red moves from " + redPeek + " to " + redFrom);
                    // Red does not advance
                    totalTurns++;
                    redTurns++;
                    // Actually just continue - the turn was forfeit
                    // Recount: we incremented before, undo the extra
                    totalTurns--;
                    redTurns--;
                }
            } else {
                red.advance(redRoll);
            }

            if (!red.isAtEnd()) {
                applyTeleport(red, "Red");
            }

            if (red.isAtEnd()) {
                System.out.println("Red wins in " + redTurns + " turns. Total turns: " + totalTurns + ".");
                System.out.println("Game State: InPlay -> GameOver");
                return;
            }

            // --- Blue's turn ---
            blueTurns++;
            totalTurns++;
            int blueRoll = dice.roll();
            System.out.println("Blue turn " + blueTurns + " rolls " + blueRoll);

            String blueFrom = formatPosition(blue.getPostions(), blue);
            int bluePeek = blue.peekPosition(blueRoll);

            System.out.println("Blue moves from " + blueFrom + " to " + formatPosition(bluePeek, blue));

            if (bluePeek == red.getPostions() && !blue.isAtEnd()) {
                System.out.println("Blue hit Red at position Position " + bluePeek);
                if (hitRule.allowMove(bluePeek, red.getPostions())) {
                    blue.advance(blueRoll);
                } else {
                    System.out.println("Blue moves from " + bluePeek + " to " + blueFrom);
                }
            } else {
                blue.advance(blueRoll);
            }

            if (!blue.isAtEnd()) {
                applyTeleport(blue, "Blue");
            }

            if (blue.isAtEnd()) {
                System.out.println("Blue wins in " + blueTurns + " turns. Total turns: " + totalTurns + ".");
                System.out.println("Game State: InPlay -> GameOver");
                return;
            }
        }
    }

    private void applyTeleport(Player player, String name) {
        int current = player.getPostions();
        int teleported = teleportRule.applyRule(current);
        if (teleported != current) {
            System.out.println(name + " is teleported. " + name + " moves from " + current + " to " + teleported);
            player.setPosition(teleported);
        }
    }

    private String formatPosition(int boardPos, Player player) {
        if (boardPos == player.getHomePosition()) {
            return "Home (Position " + boardPos + ")";
        }
        if (boardPos == player.getEndPosition()) {
            return "End (Position " + boardPos + ")";
        }
        return String.valueOf(boardPos);
    }
}
