package ru.mifi.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import ru.mifi.config.AppConfig;
import ru.mifi.model.ShortLink;
import ru.mifi.model.User;
import ru.mifi.repository.LinkRepository;

public class LinkService {
    private final LinkRepository repository;
    private final CodeGenerator codeGenerator;
    private final AppConfig config;

    public LinkService(LinkRepository repository, CodeGenerator codeGenerator) {
        this.repository = repository;
        this.codeGenerator = codeGenerator;
        this.config = AppConfig.getInstance();
    }

    // Создание короткой ссылки
    public ShortLink createShortLink(String originalUrl, User user, Integer customMaxClicks) {
        // Валидация URL (простая проверка)
        if (originalUrl == null || !originalUrl.startsWith("http")) {
            throw new IllegalArgumentException("Некорректный URL. Ссылка должна начинаться с http:// или https://");
        }

        // Определяем лимит переходов
        int maxClicks = (customMaxClicks != null) ? customMaxClicks : config.getDefaultMaxClicks();
        if (maxClicks <= 0) {
            throw new IllegalArgumentException("Лимит переходов должен быть больше нуля");
        }

        // Генерируем уникальный код (проверяем, нет ли коллизии в репозитории)
        String shortCode;
        do {
            shortCode = codeGenerator.generate(config.getCodeLength());
        } while (repository.findByCode(shortCode).isPresent());

        // Вычисляем время жизни (TTL)
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(config.getDefaultTtlMinutes());

        // Создаем и сохраняем ссылку
        ShortLink link = new ShortLink(shortCode, originalUrl, user.getId(), maxClicks, expiresAt);
        repository.save(link);

        return link;
    }

    // Получение ссылки по коду (для проверки статуса)
    public Optional<ShortLink> getLinkByCode(String shortCode) {
        return repository.findByCode(shortCode);
    }

    // Обработка перехода по ссылке
    public String processRedirect(String shortCode) {
        ShortLink link = repository.findByCode(shortCode)
                .orElseThrow(() -> new IllegalArgumentException("Ссылка не найдена"));

        // Проверка на владельца не нужна для перехода, но нужны проверки TTL и лимита
        if (link.isExpired()) {
            repository.delete(shortCode); // Автоудаление
            throw new IllegalStateException("Срок действия ссылки истек. Ссылка удалена.");
        }

        if (link.isLimitReached()) {
            throw new IllegalStateException("Лимит переходов исчерпан. Ссылка недоступна.");
        }

        // Увеличиваем счетчик и сохраняем
        link.incrementClickCount();
        repository.save(link);

        return link.getOriginalUrl();
    }

    // Получить все ссылки пользователя
    public List<ShortLink> getUserLinks(User user) {
        return repository.findAllByOwner(user.getId().toString());
    }

    // Изменение лимита переходов (только для владельца)
    public void updateLinkLimit(String shortCode, User user, int newLimit) {
        ShortLink link = repository.findByCode(shortCode)
                .orElseThrow(() -> new IllegalArgumentException("Ссылка не найдена"));

        // Проверка прав: является ли пользователь владельцем
        if (!link.getOwnerId().equals(user.getId())) {
            throw new SecurityException("У вас нет прав на редактирование этой ссылки");
        }

        if (newLimit <= 0) {
            throw new IllegalArgumentException("Новый лимит должен быть больше нуля");
        }

        link.setMaxClicks(newLimit);
        repository.save(link);
    }

    // Удаление ссылки (только для владельца)
    public void deleteLink(String shortCode, User user) {
        ShortLink link = repository.findByCode(shortCode)
                .orElseThrow(() -> new IllegalArgumentException("Ссылка не найдена"));

        if (!link.getOwnerId().equals(user.getId())) {
            throw new SecurityException("У вас нет прав на удаление этой ссылки");
        }

        repository.delete(shortCode);
    }

    // Очистка всех просроченных ссылок (можно вызывать периодически)
    public void cleanupExpiredLinks() {
        List<ShortLink> allLinks = repository.findAll();
        for (ShortLink link : allLinks) {
            if (link.isExpired()) {
                repository.delete(link.getShortCode());
                System.out.println("Уведомление: Ссылка " + link.getShortCode() + " удалена (истек срок действия).");
            }
        }
    }
}