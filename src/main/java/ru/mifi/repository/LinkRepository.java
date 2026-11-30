package ru.mifi.repository;

import ru.mifi.model.ShortLink;
import java.util.List;
import java.util.Optional;

public interface LinkRepository {
    void save(ShortLink link);
    Optional<ShortLink> findByCode(String shortCode);
    List<ShortLink> findAllByOwner(String ownerId);
    void delete(String shortCode);
    List<ShortLink> findAll();
}