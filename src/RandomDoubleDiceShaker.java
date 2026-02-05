import java.util.Random;

public class RandomDoubleDiceShaker implements DiceShaker {

    private static final Random random = new Random();


    @Override
    public int next() {
        int die1 = 1+ random.nextInt(6);
        int die2 = 1 + random.nextInt(6);
        return die1 + die2;
    }
}
