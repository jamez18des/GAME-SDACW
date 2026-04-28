package Player;

import Strategy.EndRuleStrategy;

public class Blue implements Player {

    private static final int HOME_INDEX = 0;
    private static final int END_INDEX = 24;
    private static final int[] POSITIONS = {
        25, 24, 23, 22, 21, 20, 19, 18, 17, 16, 15, 14, 13, 12, 11,
        10, 9, 8, 7, 6, 5, 4, 3, 2, 1
    };

    private int currentIndex = 0;
    private final EndRuleStrategy endRule;

    public Blue(EndRuleStrategy endRule) {
        this.endRule = endRule;
    }

    @Override
    public boolean isHome() {
        return currentIndex == HOME_INDEX;
    }

    @Override
    public boolean isAtEnd() {
        return currentIndex == END_INDEX;
    }

    @Override
    public int getPostions() {
        return POSITIONS[currentIndex];
    }

    @Override
    public String getName() {
        return "Blue";
    }

    @Override
    public int getHomePosition() {
        return POSITIONS[HOME_INDEX];
    }

    @Override
    public int getEndPosition() {
        return POSITIONS[END_INDEX];
    }

    @Override
    public int peekPosition(int steps) {
        int newIndex = endRule.applyRule(currentIndex, steps, END_INDEX);
        return POSITIONS[newIndex];
    }

    @Override
    public void advance(int steps) {
        currentIndex = endRule.applyRule(currentIndex, steps, END_INDEX);
    }

    @Override
    public void setPosition(int boardPosition) {
        for (int i = 0; i < POSITIONS.length; i++) {
            if (POSITIONS[i] == boardPosition) {
                currentIndex = i;
                return;
            }
        }
    }

    public String trackDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append("Home (Position ").append(POSITIONS[HOME_INDEX]).append(")");
        for (int i = 1; i < END_INDEX; i++) {
            sb.append(", ").append(POSITIONS[i]);
        }
        sb.append(", End (Position ").append(POSITIONS[END_INDEX]).append(")");
        return sb.toString();
    }
}
