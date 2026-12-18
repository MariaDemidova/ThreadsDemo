package org.example.lifeLock;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

public class LifeLockDemo {
    //false - свободно, тру - занято
    private final AtomicBoolean isDoorOccupied = new AtomicBoolean(false);

    //в лайфлок всегда фолс
    private final AtomicBoolean someOneInside = new AtomicBoolean(false);

    //счетчики
    private final AtomicLong attempts = new AtomicLong();
    private final AtomicLong giveWays = new AtomicLong();
    //чтоб выйти из цикла
    private volatile boolean running = true;

    private static final class Person {
        final String name;

        //намерение человека, которое будет считывать другой человек и реагировать
        volatile boolean wantsToEnter;

        Person(final String name) {
            this.name = name;
        }
    }

    public void run() {
        int seconds = 3;
        isDoorOccupied.set(false);
        someOneInside.set(false);
        attempts.set(0);
        giveWays.set(0);
        running = true;

        Person biba = new Person("Biba");
        Person boba = new Person("Boba");
        //оба хотят в туалет
        biba.wantsToEnter = true;
        boba.wantsToEnter = true;

        Thread person1 = new Thread(() -> tryEnterToilet(biba, boba), "Person1");
        Thread person2 = new Thread(() -> tryEnterToilet(boba, biba), "Person2");

        System.out.println("===Два человека одновременно захотели в туалет===");
        person1.start();
        person2.start();

        try {
            //чисто для удобной демонстрации работы потоков
            for (int sec = 1; sec <= seconds; sec++) {
                Thread.sleep(1000);
                System.out.printf("[%d c] попыток=%,d уступок=%,d вошли=%b | %s=%s %s=%s%n",
                        sec, attempts.get(), giveWays.get(), someOneInside.get(),
                        person1.getName(), person1.getState(),
                        person2.getName(), person2.getState());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            //тут гарантированная остановка
            running = false;
            person1.interrupt();
            person2.interrupt();
            joinQuietly(person1);
            joinQuietly(person2);
        }
        System.out.println(someOneInside.get()
                ? "Кто-то вошёл — это уже не LiveLock."
                : "LIVELOCK: потоки активны (RUNNABLE), флаг меняется, но никто не вошёл.");
    }

    private static void joinQuietly(Thread thread) {
        try {
            thread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void tryEnterToilet(Person me, Person other) {
        boolean isInside = false;
        long step = 0;

        try {
            while (!isInside && running && !Thread.currentThread().isInterrupted()) {
                step++;
                boolean trace = step <= 6; //печатает только первые шаги
                //занято - уступаю
                if (isDoorOccupied.get()) {
                    giveWays.incrementAndGet();
                    isDoorOccupied.set(false);
                    if (trace) System.out.println(me.name + ": Ой, извините, проходите первым! (отходит)");
                    Thread.yield();
                    continue;
                }

                //свободно - пробую занять
                attempts.incrementAndGet();
                isDoorOccupied.set(true);
                if (trace) System.out.println(me.name + ": проход свободен, шагаю к двери туалета...");
                Thread.yield();

                //реакция соседа. если остановка программы = отступаю, сбросил флаг (тоже уступил) = столкновение. он все еще хочет войти - отступаю
                if (!running || !isDoorOccupied.get() || other.wantsToEnter) {
                    giveWays.incrementAndGet();
                    isDoorOccupied.set(false);
                    if (trace) System.out.println(me.name + ": Ой, мы опять столкнулись, проходите! (отступает)");
                    Thread.yield();
                    continue;
                }
                //сосед не претендует - захожу. в лайфлоке недостижимо
                isInside = true;
                someOneInside.set(true);
                System.out.println(me.name + ": Наконец-то зашёл в туалет и закрыл дверь!");
            }
        } finally {
            me.wantsToEnter = false; //перестал претендовать
        }
    }

}

