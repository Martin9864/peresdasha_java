package org.example.daos;

import org.example.model.Part;

import java.util.List;
import java.util.Optional;

public interface PartDao {
    long create(Part part);
    Optional<Part> findById(long id);
    List<Part> findAll();
    List<Part> findByNameLike(String pattern); // поиск LIKE
    boolean update(Part part);
    boolean delete(long id);
}