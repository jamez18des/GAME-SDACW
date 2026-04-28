package com.lab.weektwo;

public class FixedSingleDiceShaker implements DiceShaker {

 private final int[] shakes = new int [] {
         1,2,3,4,5,6
 };

 private int index ;

    @Override
    public boolean hasNext() {
       return index< shakes.length;
    }

    @Override
    public int next() {

        return shakes[index++];
    }
}
