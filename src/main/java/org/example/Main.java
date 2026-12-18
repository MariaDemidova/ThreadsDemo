package org.example;

import org.example.deadLock.DeadLockDemo;
import org.example.lifeLock.LifeLockDemo;

public class Main {

    public static void main(String[] args) {
//        DeadLockDemo.run();
        new LifeLockDemo().run();
    }
}