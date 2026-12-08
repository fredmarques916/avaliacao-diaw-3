package com.api.service;

import com.api.dto.CursoDtos;
import com.api.exception.BusinessException;
import com.api.exception.ResourceNotFoundException;
import com.api.model.Curso;
import com.api.model.Disciplina;
import com.api.repository.CursoRepository;
import com.api.repository.DisciplinaRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;

    public CursoService(CursoRepository cursoRepository, DisciplinaRepository disciplinaRepository) {
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
    }

    public List<CursoDtos.CursoResponse> listarTodos() {
        List<Disciplina> todasDisciplinas = disciplinaRepository.findAll();
        Map<String, List<Disciplina>> porCurso = todasDisciplinas.stream()
                .filter(d -> d.getCursoId() != null)
                .collect(Collectors.groupingBy(Disciplina::getCursoId));

        return cursoRepository.findAll().stream()
                .sorted(Comparator.comparing(Curso::getNome, String.CASE_INSENSITIVE_ORDER))
                .map(c -> toResponse(c, porCurso.getOrDefault(c.getId(), List.of())))
                .toList();
    }

    public CursoDtos.CursoResponse buscarPorId(String id) {
        Curso curso = cursoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Curso não encontrado."));
        List<Disciplina> disciplinas = disciplinaRepository.findByCursoIdOrderByCodigoAsc(id);
        return toResponse(curso, disciplinas);
    }

    public CursoDtos.CursoResponse criar(CursoDtos.CursoRequest request) {
        String codigo = request.codigo().trim().toUpperCase();
        if (cursoRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new BusinessException("Já existe um curso cadastrado com o código '" + codigo + "'.");
        }

        Curso curso = new Curso(codigo, request.nome().trim(), request.numeroCreditos());
        if (request.disciplinasIds() != null) {
            curso.setDisciplinasIds(request.disciplinasIds());
        }
        Curso salvo = cursoRepository.save(curso);
        return toResponse(salvo, disciplinaRepository.findByCursoIdOrderByCodigoAsc(salvo.getId()));
    }

    public CursoDtos.CursoResponse atualizar(String id, CursoDtos.CursoRequest request) {
        Curso curso = cursoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Curso não encontrado."));

        String novoCodigo = request.codigo().trim().toUpperCase();
        if (!curso.getCodigo().equalsIgnoreCase(novoCodigo)
                && cursoRepository.existsByCodigoIgnoreCase(novoCodigo)) {
            throw new BusinessException("Já existe outro curso cadastrado com o código '" + novoCodigo + "'.");
        }

        curso.setCodigo(novoCodigo);
        curso.setNome(request.nome().trim());
        curso.setNumeroCreditos(request.numeroCreditos());
        if (request.disciplinasIds() != null) {
            curso.setDisciplinasIds(new ArrayList<>(request.disciplinasIds()));
        }

        Curso salvo = cursoRepository.save(curso);
        return toResponse(salvo, disciplinaRepository.findByCursoIdOrderByCodigoAsc(salvo.getId()));
    }

    public void excluir(String id) {
        Curso curso = cursoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Curso não encontrado."));
        if (!disciplinaRepository.findByCursoIdOrderByCodigoAsc(id).isEmpty()) {
            throw new BusinessException("Não é possível excluir um curso que possui disciplinas vinculadas.");
        }
        cursoRepository.delete(curso);
    }

    private CursoDtos.CursoResponse toResponse(Curso curso, List<Disciplina> disciplinasDoCurso) {
        List<CursoDtos.DisciplinaResumo> resumos = disciplinasDoCurso.stream()
                .sorted(Comparator.comparing(Disciplina::getCodigo, String.CASE_INSENSITIVE_ORDER))
                .map(d -> new CursoDtos.DisciplinaResumo(
                        d.getId(),
                        d.getCodigo(),
                        d.getNome(),
                        d.getSemestre(),
                        d.getTipo().name(),
                        d.getStatus().name()
                ))
                .toList();

        List<String> ids = disciplinasDoCurso.stream().map(Disciplina::getId).toList();
        return new CursoDtos.CursoResponse(
                curso.getId(),
                curso.getCodigo(),
                curso.getNome(),
                curso.getNumeroCreditos(),
                ids.isEmpty() ? curso.getDisciplinasIds() : ids,
                resumos
        );
    }
}
