package com.api.repository;

import com.api.model.Matricula;
import com.api.model.enums.StatusMatricula;
import com.api.model.enums.TipoDisciplina;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {
    List<Matricula> findByAlunoIdAndSemestreAndStatus(String alunoId, String semestre, StatusMatricula status);
    List<Matricula> findByAlunoIdAndSemestreOrderByDataMatriculaDesc(String alunoId, String semestre);
    List<Matricula> findByDisciplinaIdAndStatusOrderByDataMatriculaAsc(String disciplinaId, StatusMatricula status);
    List<Matricula> findByDisciplinaId(String disciplinaId);
    long countByDisciplinaIdAndStatus(String disciplinaId, StatusMatricula status);
    long countByAlunoIdAndSemestreAndTipoDisciplinaAndStatus(
            String alunoId, String semestre, TipoDisciplina tipoDisciplina, StatusMatricula status);
    Optional<Matricula> findByAlunoIdAndDisciplinaIdAndSemestreAndStatus(
            String alunoId, String disciplinaId, String semestre, StatusMatricula status);
    boolean existsByAlunoIdAndDisciplinaIdAndSemestreAndStatus(
            String alunoId, String disciplinaId, String semestre, StatusMatricula status);
}
