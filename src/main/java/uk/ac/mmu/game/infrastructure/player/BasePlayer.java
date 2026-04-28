package uk.ac.mmu.game.infrastructure.player;

import uk.ac.mmu.game.domain.Player;
import uk.ac.mmu.game.domain.rules.EndRuleStrategy;

public class BasePlayer implements Player {

    private static final int HOME_INDEX = 0;

    private final String name;
    private final int[] positions;
    private final int endIndex;
    private final EndRuleStrategy endRule;
    private int currentIndex = 0;

    public BasePlayer(String name, int[] positions, EndRuleStrategy endRule) {
        this.name = name;
        this.positions = positions;
        this.endIndex = positions.length - 1;
        this.endRule = endRule;
    }

    @Override
    public boolean isHome() {
        return currentIndex == HOME_INDEX;
    }

    @Override
    public boolean isAtEnd() {
        return currentIndex == endIndex;
    }

    @Override
    public int getPosition() {
        return positions[currentIndex];
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getHomePosition() {
        return positions[HOME_INDEX];
    }

    @Override
    public int getEndPosition() {
        return positions[endIndex];
    }

    @Override
    public int peekPosition(int steps) {
        int newIndex = endRule.applyRule(currentIndex, steps, endIndex);
        return positions[newIndex];
    }

    @Override
    public void advance(int steps) {
        currentIndex = endRule.applyRule(currentIndex, steps, endIndex);
    }

    @Override
    public void setPosition(int boardPosition) {
        for (int i = 0; i < positions.length; i++) {
            if (positions[i] == boardPosition) {
                currentIndex = i;
                return;
            }
        }
    }

    @Override
    public String getTrackDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append("Home (Position ").append(positions[HOME_INDEX]).append(")");
        for (int i = 1; i < endIndex; i++) {
            sb.append(", ").append(positions[i]);
        }
        sb.append(", End (Position ").append(positions[endIndex]).append(")");
        return sb.toString();
    }
}
