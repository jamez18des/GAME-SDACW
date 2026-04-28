package Dice;

public class FixedDiceShaker implements DiceShaker {
    private final int[] shakes ;
    private int index = 0 ;

    public FixedDiceShaker (int[] shakes) {
        this.shakes = shakes;
    }

    @Override
    public int shake() {
        return shakes [index++];
    }

    @Override
    public boolean hasNext() {
        return index < shakes.length;
    }

}
