package com.lab.weektwo;

import java.util.Random;

public abstract class AbstractDiceShaker implements DiceShaker {
    private final Random random = new Random();

    protected int shakeSingleDie(){
        //generate number from 1-6
        return random.nextInt(6)+1;
    }

    public abstract boolean hasNext();
    public abstract int next();

}
