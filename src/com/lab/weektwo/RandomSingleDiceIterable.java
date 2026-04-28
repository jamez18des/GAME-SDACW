package com.lab.weektwo;

import java.util.Iterator;
import java.util.Random;

public class RandomSingleDiceIterable implements Iterable<Integer> {

    private final Random random = new Random();

    public class RandomSingleDiceIterator implements Iterator<Integer> {
        @Override
        public boolean hasNext() {
            return true; // infinite sequence
        }

        @Override
        public Integer next() {
            return random.nextInt(6) + 1;
        }
    }

    @Override
    public Iterator<Integer> iterator() {
        return new RandomSingleDiceIterator();
    }
}