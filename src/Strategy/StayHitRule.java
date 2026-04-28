package Strategy;

public class StayHitRule implements HitRuleStrategy{
    @Override
    public boolean allowMove(int newPositon, int otherPlayerPosition) {
        return newPositon != otherPlayerPosition;
    }
}
