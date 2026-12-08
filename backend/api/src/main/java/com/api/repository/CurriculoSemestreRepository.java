package com.api.repository;

import com.api.model.CurriculoSemestre;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CurriculoSemestreRepository extends MongoRepository<CurriculoSemestre, String> {
    Optional<CurriculoSemestre> findBySemestre(String semestre);
    Optional<CurriculoSemestre> findFirstByAtivoTrueOrderBySemestreDesc();
    boolean existsBySemestre(String semestre);
    List<CurriculoSemestre> findAllByOrderBySemestreDesc();
}
