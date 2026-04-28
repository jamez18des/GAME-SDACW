package uk.ac.mmu.game.usecase;

import uk.ac.mmu.game.domain.Board;
import uk.ac.mmu.game.domain.Dice;
import uk.ac.mmu.game.domain.Player;
import uk.ac.mmu.game.domain.rules.HitRuleStrategy;
import uk.ac.mmu.game.domain.rules.TeleportRuleStrategy;
import uk.ac.mmu.game.usecase.port.GameOutputPort;

import java.util.List;

public class Game {

    private final List<Player> players;
    private final Dice dice;
    private final Board board;
    private final HitRuleStrategy hitRule;
    private final TeleportRuleStrategy teleportRule;
    private final String endRuleDescription;
    private final String hitRuleDescription;
    private final String teleportDescription;
    private final GameOutputPort output;

    public Game(
            List<Player> players,
            Dice dice,
            Board board,
            HitRuleStrategy hitRule,
            TeleportRuleStrategy teleportRule,
            String endRuleDescription,
            String hitRuleDescription,
            String teleportDescription,
            GameOutputPort output) {
        this.players = players;
        this.dice = dice;
        this.board = board;
        this.hitRule = hitRule;
        this.teleportRule = teleportRule;
        this.endRuleDescription = endRuleDescription;
        this.hitRuleDescription = hitRuleDescription;
        this.teleportDescription = teleportDescription;
        this.output = output;
    }

    public void play() {
        printGameHeader();

        int[] turnCounts = new int[players.size()];
        int totalTurns = 0;

        outer:
        while (true) {
            for (int i = 0; i < players.size(); i++) {
                Player current = players.get(i);
                turnCounts[i]++;
                totalTurns++;

                int roll = dice.roll();
                output.printLine(current.getName() + " turn " + turnCounts[i] + " rolls " + roll);

                String fromLabel = formatPosition(current.getPosition(), current);
                int peekPos = current.peekPosition(roll);

                output.printLine(current.getName() + " moves from " + fromLabel
                        + " to " + formatPosition(peekPos, current));

                Player hitTarget = findHit(current, peekPos);

                if (hitTarget != null && peekPos != current.getEndPosition()) {
                    output.printLine(current.getName() + " hit " + hitTarget.getName()
                            + " at position Position " + peekPos);
                    if (hitRule.allowMove(peekPos, hitTarget.getPosition())) {
                        current.advance(roll);
                    } else {
                        output.printLine(current.getName() + " moves from " + peekPos + " to " + fromLabel);
                    }
                } else {
                    current.advance(roll);
                }

                if (!current.isAtEnd()) {
                    applyTeleport(current);
                }

                if (current.isAtEnd()) {
                    output.printLine(current.getName() + " wins in " + turnCounts[i]
                            + " turns. Total turns: " + totalTurns + ".");
                    output.printLine("Game State: InPlay -> GameOver");
                    break outer;
                }
            }
        }
    }

    private Player findHit(Player current, int peekPos) {
        for (Player other : players) {
            if (other != current && other.getPosition() == peekPos) {
                return other;
            }
        }
        return null;
    }

    private void applyTeleport(Player player) {
        int current = player.getPosition();
        int teleported = teleportRule.applyRule(current);
        if (teleported != current) {
            output.printLine(player.getName() + " is teleported. "
                    + player.getName() + " moves from " + current + " to " + teleported);
            player.setPosition(teleported);
        }
    }

    private void printGameHeader() {
        String boardSize = board.getTotalPositions() == 25 ? "Small" : "Large";
        output.printLine("Board: " + boardSize + ", Players: " + players.size()
                + ", Exact End: " + endRuleDescription
                + ", Hit: " + hitRuleDescription
                + ", Teleport: " + teleportDescription);
        output.printBlankLine();
        output.printLine("Game Board: " + board);
        for (Player player : players) {
            output.printLine(player.getName() + " " + player.getTrackDescription());
        }
        output.printBlankLine();
        output.printLine("Game State: Ready -> InPlay");
        output.printBlankLine();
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
