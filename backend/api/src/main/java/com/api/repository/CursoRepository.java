package com.api.repository;

import com.api.model.Curso;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface CursoRepository extends MongoRepository<Curso, String> {
    Optional<Curso> findByCodigoIgnoreCase(String codigo);
    boolean existsByCodigoIgnoreCase(String codigo);
}
