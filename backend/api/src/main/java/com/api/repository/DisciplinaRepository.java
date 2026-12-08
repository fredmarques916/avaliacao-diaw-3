package com.api.repository;

import com.api.model.Disciplina;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface DisciplinaRepository extends MongoRepository<Disciplina, String> {
    List<Disciplina> findBySemestreOrderByCodigoAsc(String semestre);
    List<Disciplina> findByProfessorIdOrderBySemestreDescCodigoAsc(String professorId);
    List<Disciplina> findByProfessorIdAndSemestreOrderByCodigoAsc(String professorId, String semestre);
    List<Disciplina> findByCursoIdOrderByCodigoAsc(String cursoId);
    Optional<Disciplina> findByCodigoIgnoreCaseAndSemestre(String codigo, String semestre);
    boolean existsByCodigoIgnoreCaseAndSemestre(String codigo, String semestre);
}
