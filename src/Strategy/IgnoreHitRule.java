package Strategy;

public class IgnoreHitRule implements HitRuleStrategy{
    @Override
    public boolean allowMove(int newPositon, int otherPlayerPosition) {
        return true;
    }
}
