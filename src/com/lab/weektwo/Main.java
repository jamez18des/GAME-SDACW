package com.lab.weektwo;

public class Main {

    public static void main(String[] args) {

        diceUseInterfaceWell(1);
        diceUseInterfaceWell(2);
        diceUseInterfaceWell(99); // tests NullDiceShaker

    }

    public static void diceUseInterfaceWell(int option) {
        System.out.format("diceUseInterfaceWell option %d%n", option);

        DiceShaker shaker;

        if (option == 1) {
            shaker = new RandomSingleDiceShaker();
        } else if (option == 2) {
            shaker = new RandomDoubleDiceShaker();
        } else {
            shaker = new NullDiceShaker();
        }

        for (int i = 0; (i < 10) && shaker.hasNext(); i++) {
            System.out.format("%s shake %d = %d%n",
                    shaker.getClass().getSimpleName(),
                    i,
                    shaker.next());
        }
    }
}
