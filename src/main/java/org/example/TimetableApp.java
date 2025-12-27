package org.example;

import org.example.controller.TimetableController;

public class TimetableApp {

    public static void main(String[] args) {
        TimetableController.init();
        System.out.println("Сервер запущен: http://localhost:4567");
    }
}