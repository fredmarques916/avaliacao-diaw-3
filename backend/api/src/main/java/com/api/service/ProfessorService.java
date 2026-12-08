package com.api.service;

import com.api.dto.DisciplinaDtos;
import com.api.dto.MatriculaDtos;
import com.api.exception.BusinessException;
import com.api.exception.ResourceNotFoundException;
import com.api.model.Curso;
import com.api.model.Disciplina;
import com.api.model.Matricula;
import com.api.model.Usuario;
import com.api.model.enums.StatusDisciplina;
import com.api.model.enums.StatusMatricula;
import com.api.repository.CursoRepository;
import com.api.repository.DisciplinaRepository;
import com.api.repository.MatriculaRepository;
import com.api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ProfessorService {

    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursoRepository;
    private final DisciplinaService disciplinaService;

    public ProfessorService(DisciplinaRepository disciplinaRepository,
                            MatriculaRepository matriculaRepository,
                            UsuarioRepository usuarioRepository,
                            CursoRepository cursoRepository,
                            DisciplinaService disciplinaService) {
        this.disciplinaRepository = disciplinaRepository;
        this.matriculaRepository = matriculaRepository;
        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
        this.disciplinaService = disciplinaService;
    }

    public List<DisciplinaDtos.DisciplinaResponse> listarMinhasDisciplinas(String professorId, String semestre) {
        List<Disciplina> disciplinas = (semestre != null && !semestre.isBlank())
                ? disciplinaRepository.findByProfessorIdAndSemestreOrderByCodigoAsc(professorId, semestre.trim())
                : disciplinaRepository.findByProfessorIdOrderBySemestreDescCodigoAsc(professorId);

        return disciplinaService.enriquecerLista(disciplinas, Set.of());
    }

    public MatriculaDtos.ProfessorTurmaDetalheResponse consultarAlunosDaDisciplina(String professorId, String disciplinaId) {
        Disciplina disciplina = disciplinaRepository.findById(disciplinaId)
                .orElseThrow(() -> new ResourceNotFoundException("Disciplina não encontrada."));

        if (!professorId.equals(disciplina.getProfessorId())) {
            throw new BusinessException("Você só pode consultar a lista de alunos das disciplinas que leciona.");
        }

        StatusMatricula statusBusca = disciplina.getStatus() == StatusDisciplina.CANCELADA
                ? StatusMatricula.CANCELADA_TURMA
                : StatusMatricula.ATIVA;

        List<Matricula> matriculas = matriculaRepository
                .findByDisciplinaIdAndStatusOrderByDataMatriculaAsc(disciplinaId, statusBusca);

        List<String> alunosIds = matriculas.stream().map(Matricula::getAlunoId).distinct().toList();
        Map<String, Usuario> alunosMap = usuarioRepository.findAllById(alunosIds).stream()
                .collect(Collectors.toMap(Usuario::getId, Function.identity(), (a, b) -> a));
        Map<String, String> cursosMap = cursoRepository.findAll().stream()
                .collect(Collectors.toMap(Curso::getId, Curso::getNome, (a, b) -> a));

        List<MatriculaDtos.AlunoMatriculadoResponse> alunos = matriculas.stream()
                .map(m -> {
                    Usuario aluno = alunosMap.get(m.getAlunoId());
                    String cursoNome = (aluno != null && aluno.getCursoId() != null)
                            ? cursosMap.getOrDefault(aluno.getCursoId(), "Sem curso vinculado")
                            : "Sem curso vinculado";
                    return new MatriculaDtos.AlunoMatriculadoResponse(
                            m.getId(),
                            m.getAlunoId(),
                            aluno != null ? aluno.getNome() : "Aluno removido",
                            aluno != null ? aluno.getEmail() : "-",
                            aluno != null ? aluno.getRegistroAcademico() : "-",
                            cursoNome,
                            m.getStatus(),
                            m.getDataMatricula()
                    );
                })
                .toList();

        return new MatriculaDtos.ProfessorTurmaDetalheResponse(
                disciplinaService.enriquecer(disciplina, false),
                alunos
        );
    }
}
