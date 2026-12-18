package org.example.deadLock;

public class DeadLockDemo {
    private static final Object lock1 = new Object();
    private static final Object lock2 = new Object();

    public static void run() {
        Thread thread1 = new Thread(()->{
            synchronized (lock1) {
                System.out.println("Поток 1: захватил lock1");
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                System.out.println("Поток 1: пытается захватить lock2");
                synchronized (lock2) {
                    System.out.println("Поток 1: захватил lock2");

                }
            }
        }, "Thread1");
        Thread thread2 = new Thread(()->{
            synchronized (lock2) {
                System.out.println("Поток 2: захватил lock2");
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                System.out.println("Поток 2: пытается захватить lock1");
                synchronized (lock1) {
                    System.out.println("Поток 2: захва lock1");
                }
            }
        }, "Thread2");
        thread1.start();
        thread2.start();
        try {
            Thread.sleep(500);
            System.out.println(".......Проверка состояний потоков......");
            System.out.println(thread1.getName() + " состояние: " + thread1.getState());
            System.out.println(thread2.getName() + " состояние: " + thread2.getState());
        }catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

    }

}
