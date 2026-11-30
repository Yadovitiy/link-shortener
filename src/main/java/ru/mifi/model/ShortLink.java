package ru.mifi.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class ShortLink {
    private final String shortCode;
    private final String originalUrl;
    private final UUID ownerId;
    private int clickCount;
    private int maxClicks;
    private final LocalDateTime createdAt;
    private final LocalDateTime expiresAt;

    public ShortLink(String shortCode, String originalUrl, UUID ownerId, int maxClicks, LocalDateTime expiresAt) {
        this.shortCode = shortCode;
        this.originalUrl = originalUrl;
        this.ownerId = ownerId;
        this.clickCount = 0;
        this.maxClicks = maxClicks;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = expiresAt;
    }

    // --- Геттеры ---
    public String getShortCode() { return shortCode; }
    public String getOriginalUrl() { return originalUrl; }
    public UUID getOwnerId() { return ownerId; }
    public int getClickCount() { return clickCount; }
    public int getMaxClicks() { return maxClicks; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }

    // --- Сеттеры (с валидацией) ---
    public void setMaxClicks(int maxClicks) {
        if (maxClicks < 1) {
            throw new IllegalArgumentException("Лимит переходов должен быть больше 0");
        }
        this.maxClicks = maxClicks;
    }

    // --- Бизнес-логика ---
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isLimitReached() {
        return clickCount >= maxClicks;
    }

    public void incrementClickCount() {
        this.clickCount++;
    }

    @Override
    public String toString() {
        return String.format("Код: %s | URL: %s | Клики: %d/%d | Истекает: %s", 
                shortCode, originalUrl, clickCount, maxClicks, expiresAt);
    }
}