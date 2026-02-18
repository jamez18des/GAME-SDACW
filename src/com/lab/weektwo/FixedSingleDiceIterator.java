package com.lab.weektwo;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class FixedSingleDiceIterator implements Iterator<Integer>{

    private final int[] shakes =new int[]{1,2,3,4,5,6};
    private int index = 0;

    @Override
    public boolean hasNext( ){
        return index<shakes.length;
    }
    @Override
    public Integer next () {
        if (!hasNext()) throw new NoSuchElementException();
        return shakes[index++];
    }
}


