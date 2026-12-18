package org.example.AlternatingPrinter;

public class APrinter {
    private final Object monitor = new Object();
    private boolean turn = true;
    private volatile boolean running = false;

    private Thread thread1;
    private Thread thread2;

    public void start() {
        if (running) return;

        synchronized (monitor) {
            turn = true;
        }
        running = true;

        thread1 = new Thread(this::printOne, "Thread1");
        thread2 = new Thread(this::printTwo, "Thread2");
        thread1.start();
        thread2.start();

    }

    public void stop() {
        running = false;
        synchronized (monitor) {
            monitor.notifyAll();
        }
        Thread t1 = thread1;
        Thread t2 = thread2;
        if (t1 != null) t1.interrupt();
        if (t2 != null) t2.interrupt();

        joinQuietly(t1);
        joinQuietly(t2);

        System.out.println();
    }

    private static void joinQuietly(Thread thread) {
        if (thread == null) return;
        try {
            thread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void printOne() {
        while (running) {
            synchronized (monitor) {
                while (!turn && running) {
                    try {
                        monitor.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                if (!running) {
                    break;
                }
                System.out.print("1 ");
                turn = false;
                monitor.notify();
            }
        }
    }

    private void printTwo() {
        while (running) {
            synchronized (monitor) {
                while (turn && running) {
                    try {
                        monitor.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                if (!running) {
                    break;
                }
                System.out.print("2 ");
                turn = true;
                monitor.notify();
            }
        }
    }
}
