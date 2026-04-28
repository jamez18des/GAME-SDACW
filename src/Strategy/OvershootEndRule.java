package Strategy;

public class OvershootEndRule implements EndRuleStrategy {
    @Override
    public int applyRule(int currentIndex, int steps, int endIndex) {
        int newIndex = currentIndex + steps;
        if (newIndex >= endIndex) {
            return endIndex; // overshoot = win
        }
        return newIndex;
    }
}
