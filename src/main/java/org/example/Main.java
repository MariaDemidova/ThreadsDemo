package org.example;

import org.example.AlternatingPrinter.APrinter;
import org.example.deadLock.DeadLockDemo;
import org.example.lifeLock.LifeLockDemo;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                //при повторном вызове задачи дедлок, потоки остаются те же и заблочены. не знаю, надо ли это поправлять
                System.out.print("""
                        Выберите задачу:
                        1 - Deadlock
                        2 - Livelock
                        3 - Поочерёдный вывод "1" и "2"
                        0 - Выход из программы
                        Введите номер (1–3):\s""");

                switch (scanner.nextLine().trim()) {
                    case "1" -> {
                        new DeadLockDemo().run();
                        waitForMenu(scanner);
                    }
                    case "2" -> {
                        new LifeLockDemo().run();
                        waitForMenu(scanner);
                    }
                    case "3" -> {
                        APrinter printer = new APrinter();
                        printer.start();
                        System.out.println("\nНажмите Enter, чтобы остановить вывод и вернуться в меню...");
                        scanner.nextLine();
                        printer.stop();
                    }
                    case "0" -> {
                        System.out.println("Завершение работы...");
                        System.exit(0);
                    }
                    default -> {
                        System.out.println("Неверный ввод. Введите 1, 2 или 3.");
                    }
                }
            }
        }
    }

    private static void waitForMenu(Scanner scanner) {
        System.out.print("\nНажмите любую клавишу для возврата в главное меню.");
        scanner.nextLine();
    }
}