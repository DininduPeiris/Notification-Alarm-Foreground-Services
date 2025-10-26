package com.dcp.notificationalarmtest;

public class Counter {
    private static Counter counter = null;
    private int num;

    private Counter(){
        num = 0;
    }

    public static Counter getInstance()
    {
        if (counter == null)
            counter = new Counter();
        return counter;
    }

    public int increaseCount(){
        int newNum = num + 1;
        num = newNum;
        return newNum;
    }
}
