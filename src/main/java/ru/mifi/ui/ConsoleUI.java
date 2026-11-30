package ru.mifi.ui;

import java.awt.Desktop;
import java.net.URI;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

import ru.mifi.model.ShortLink;
import ru.mifi.model.User;
import ru.mifi.service.LinkService;

public class ConsoleUI {
    private final LinkService linkService;
    private final Scanner scanner;
    private User currentUser;

    public ConsoleUI(LinkService linkService) {
        this.linkService = linkService;
        this.scanner = new Scanner(System.in);
        this.currentUser = null;
    }

    public void start() {
        System.out.println("=== Добро пожаловать в Сервис Сокращения Ссылок ===");

        // Идентификация пользователя
        System.out.print("Введите ваш UUID (или нажмите Enter для генерации нового): ");
        String inputUuid = scanner.nextLine().trim();

        if (inputUuid.isEmpty()) {
            currentUser = new User();
            System.out.println("Сгенерирован новый UUID: " + currentUser.getId());
        } else {
            try {
                currentUser = new User(UUID.fromString(inputUuid));
                System.out.println("Вы вошли как: " + currentUser.getId());
            } catch (IllegalArgumentException e) {
                System.out.println("Некорректный UUID. Генерируем новый.");
                currentUser = new User();
                System.out.println("Ваш новый UUID: " + currentUser.getId());
            }
        }

        boolean running = true;
        while (running) {
            printMenu();
            String command = scanner.nextLine().trim().toLowerCase();

            switch (command) {
                case "1":
                    createLink();
                    break;
                case "2":
                    listMyLinks();
                    break;
                case "3":
                    redirect();
                    break;
                case "4":
                    editLimit();
                    break;
                case "5":
                    deleteLink();
                    break;
                case "6":
                    linkService.cleanupExpiredLinks();
                    break;
                case "0":
                    running = false;
                    System.out.println("Выход из программы. До свидания!");
                    break;
                default:
                    System.out.println("Неизвестная команда. Попробуйте снова.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n--- Главное меню ---");
        System.out.println("1. Создать короткую ссылку");
        System.out.println("2. Мои ссылки");
        System.out.println("3. Перейти по короткой ссылке");
        System.out.println("4. Изменить лимит переходов");
        System.out.println("5. Удалить ссылку");
        System.out.println("6. Очистить просроченные ссылки");
        System.out.println("0. Выход");
        System.out.print("Выберите действие: ");
    }

    private void createLink() {
        System.out.print("Введите длинный URL: ");
        String url = scanner.nextLine().trim();

        System.out.print("Введите лимит переходов (или Enter для дефолтного): ");
        String limitInput = scanner.nextLine().trim();

        Integer maxClicks = null;
        if (!limitInput.isEmpty()) {
            try {
                maxClicks = Integer.parseInt(limitInput);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: лимит должен быть числом. Используем дефолтный.");
            }
        }

        try {
            ShortLink link = linkService.createShortLink(url, currentUser, maxClicks);
            System.out.println("Ссылка успешно создана!");
            System.out.println("Короткий код: " + link.getShortCode());
            System.out.println("Действует до: " + link.getExpiresAt());
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void listMyLinks() {
        List<ShortLink> links = linkService.getUserLinks(currentUser);
        if (links.isEmpty()) {
            System.out.println("У вас пока нет созданных ссылок.");
        } else {
            System.out.println("Ваши ссылки:");
            for (ShortLink link : links) {
                System.out.println(link);
            }
        }
    }

    private void redirect() {
        System.out.print("Введите короткий код: ");
        String code = scanner.nextLine().trim();

        try {
            String originalUrl = linkService.processRedirect(code);
            System.out.println("Перенаправление на: " + originalUrl);

            // Открываем в браузере (как требуют в ТЗ)
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(originalUrl));
            } else {
                System.out.println("(Автоматическое открытие браузера не поддерживается системой)");
            }
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void editLimit() {
        System.out.print("Введите короткий код: ");
        String code = scanner.nextLine().trim();

        System.out.print("Введите новый лимит: ");
        try {
            int newLimit = Integer.parseInt(scanner.nextLine().trim());
            linkService.updateLinkLimit(code, currentUser, newLimit);
            System.out.println("Лимит успешно обновлен.");
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: введите число.");
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void deleteLink() {
        System.out.print("Введите короткий код для удаления: ");
        String code = scanner.nextLine().trim();
        try {
            linkService.deleteLink(code, currentUser);
            System.out.println("Ссылка удалена.");
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}