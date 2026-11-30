package ru.mifi.repository;

import ru.mifi.model.ShortLink;
import java.util.*;
import java.util.stream.Collectors;

public class InMemoryLinkRepository implements LinkRepository {
    private final Map<String, ShortLink> storage = new HashMap<>();

    @Override
    public void save(ShortLink link) {
        storage.put(link.getShortCode(), link);
    }

    @Override
    public Optional<ShortLink> findByCode(String shortCode) {
        return Optional.ofNullable(storage.get(shortCode));
    }

    @Override
    public List<ShortLink> findAllByOwner(String ownerId) {
        return storage.values().stream()
                .filter(link -> link.getOwnerId().toString().equals(ownerId))
                .collect(Collectors.toList());
    }

    @Override
    public void delete(String shortCode) {
        storage.remove(shortCode);
    }

    @Override
    public List<ShortLink> findAll() {
        return new ArrayList<>(storage.values());
    }
}