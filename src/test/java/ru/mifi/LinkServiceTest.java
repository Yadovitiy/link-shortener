package ru.mifi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ru.mifi.model.ShortLink;
import ru.mifi.model.User;
import ru.mifi.repository.InMemoryLinkRepository;
import ru.mifi.service.CodeGenerator;
import ru.mifi.service.LinkService;

public class LinkServiceTest {
    private LinkService linkService;
    private User testUser;

    @BeforeEach
    void setUp() {
        // Инициализируем сервис перед каждым тестом
        linkService = new LinkService(new InMemoryLinkRepository(), new CodeGenerator());
        testUser = new User();
    }

    @Test
    void testCreateShortLink() {
        String originalUrl = "https://www.example.com/some/very/long/path";
        ShortLink link = linkService.createShortLink(originalUrl, testUser, 5);

        assertNotNull(link.getShortCode());
        assertEquals(originalUrl, link.getOriginalUrl());
        assertEquals(5, link.getMaxClicks());
        assertEquals(0, link.getClickCount());
    }

    @Test
    void testUniqueLinksForDifferentUsers() {
        String originalUrl = "https://www.example.com";
        User user2 = new User();

        ShortLink link1 = linkService.createShortLink(originalUrl, testUser, 5);
        ShortLink link2 = linkService.createShortLink(originalUrl, user2, 5);

        // Коды должны быть разными, даже если URL одинаковый
        assertNotEquals(link1.getShortCode(), link2.getShortCode());
    }

    @Test
    void testRedirectIncrementsClicks() {
        ShortLink link = linkService.createShortLink("https://www.example.com", testUser, 2);
        String code = link.getShortCode();

        // Первый переход
        String redirectedUrl = linkService.processRedirect(code);
        assertEquals("https://www.example.com", redirectedUrl);

        // Проверяем, что счетчик увеличился
        ShortLink updatedLink = linkService.getLinkByCode(code).orElseThrow();
        assertEquals(1, updatedLink.getClickCount());
    }

    @Test
    void testLimitReachedThrowsException() {
        ShortLink link = linkService.createShortLink("https://www.example.com", testUser, 1);
        String code = link.getShortCode();

        // Первый переход проходит успешно
        linkService.processRedirect(code);

        // Второй переход должен выбросить исключение
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            linkService.processRedirect(code);
        });

        assertTrue(exception.getMessage().contains("Лимит переходов исчерпан"));
    }

    @Test
    void testDeleteLinkByNonOwnerThrowsException() {
        ShortLink link = linkService.createShortLink("https://www.example.com", testUser, 5);
        String code = link.getShortCode();
        User hacker = new User();

        // Попытка удалить чужую ссылку
        Exception exception = assertThrows(SecurityException.class, () -> {
            linkService.deleteLink(code, hacker);
        });

        assertTrue(exception.getMessage().contains("нет прав"));
    }
}