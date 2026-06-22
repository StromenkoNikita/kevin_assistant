package com.lapka;

import com.lapka.srv.TelegramService;

import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws IOException {
        Runnable runnable = () -> {
            Scanner scanner = new Scanner(System.in);
            while (true) {
                String s = scanner.nextLine();
                if (s != null && s.equals("stop")) {
                    break;
                }
            }
        };
        TelegramService telegramService = new TelegramService("telegram_token", "qwen_token");
        runnable.run();
    }
}