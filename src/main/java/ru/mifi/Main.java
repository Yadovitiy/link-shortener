package ru.mifi;

import ru.mifi.repository.InMemoryLinkRepository;
import ru.mifi.repository.LinkRepository;
import ru.mifi.service.CodeGenerator;
import ru.mifi.service.LinkService;
import ru.mifi.ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        // 1. Инициализация хранилища
        LinkRepository repository = new InMemoryLinkRepository();

        // 2. Инициализация утилит
        CodeGenerator codeGenerator = new CodeGenerator();

        // 3. Сборка сервиса (Внедрение зависимостей)
        LinkService linkService = new LinkService(repository, codeGenerator);

        // 4. Запуск консольного интерфейса
        ConsoleUI ui = new ConsoleUI(linkService);
        ui.start();
    }
}