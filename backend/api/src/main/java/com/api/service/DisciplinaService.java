package com.api.service;

import com.api.dto.DisciplinaDtos;
import com.api.exception.BusinessException;
import com.api.exception.ResourceNotFoundException;
import com.api.model.Curso;
import com.api.model.Disciplina;
import com.api.model.Usuario;
import com.api.model.enums.PerfilUsuario;
import com.api.model.enums.StatusDisciplina;
import com.api.model.enums.StatusMatricula;
import com.api.repository.CurriculoSemestreRepository;
import com.api.repository.CursoRepository;
import com.api.repository.DisciplinaRepository;
import com.api.repository.MatriculaRepository;
import com.api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DisciplinaService {

    private final DisciplinaRepository disciplinaRepository;
    private final CursoRepository cursoRepository;
    private final UsuarioRepository usuarioRepository;
    private final MatriculaRepository matriculaRepository;
    private final CurriculoSemestreRepository curriculoRepository;

    public DisciplinaService(DisciplinaRepository disciplinaRepository,
                             CursoRepository cursoRepository,
                             UsuarioRepository usuarioRepository,
                             MatriculaRepository matriculaRepository,
                             CurriculoSemestreRepository curriculoRepository) {
        this.disciplinaRepository = disciplinaRepository;
        this.cursoRepository = cursoRepository;
        this.usuarioRepository = usuarioRepository;
        this.matriculaRepository = matriculaRepository;
        this.curriculoRepository = curriculoRepository;
    }

    public List<DisciplinaDtos.DisciplinaResponse> listarTodas(String semestre) {
        List<Disciplina> disciplinas = (semestre != null && !semestre.isBlank())
                ? disciplinaRepository.findBySemestreOrderByCodigoAsc(semestre.trim())
                : disciplinaRepository.findAll().stream()
                .sorted(Comparator.comparing(Disciplina::getSemestre).reversed()
                        .thenComparing(Disciplina::getCodigo, String.CASE_INSENSITIVE_ORDER))
                .toList();
        return enriquecerLista(disciplinas, Set.of());
    }

    public DisciplinaDtos.DisciplinaResponse buscarPorId(String id) {
        Disciplina disciplina = disciplinaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Disciplina não encontrada."));
        return enriquecer(disciplina, false);
    }

    public DisciplinaDtos.DisciplinaResponse criar(DisciplinaDtos.DisciplinaRequest request) {
        String codigo = request.codigo().trim().toUpperCase();
        String semestre = request.semestre().trim();

        if (disciplinaRepository.existsByCodigoIgnoreCaseAndSemestre(codigo, semestre)) {
            throw new BusinessException("Já existe uma disciplina com código '" + codigo + "' no semestre " + semestre + ".");
        }

        Curso curso = cursoRepository.findById(request.cursoId())
                .orElseThrow(() -> new ResourceNotFoundException("Curso informado não encontrado."));

        Usuario professor = usuarioRepository.findById(request.professorId())
                .orElseThrow(() -> new ResourceNotFoundException("Professor informado não encontrado."));
        if (professor.getPerfil() != PerfilUsuario.PROFESSOR) {
            throw new BusinessException("O usuário selecionado não possui perfil de PROFESSOR.");
        }

        Disciplina disciplina = new Disciplina(
                codigo,
                request.nome().trim(),
                curso.getId(),
                professor.getId(),
                semestre,
                request.tipo(),
                request.creditos(),
                request.valor() != null ? request.valor() : new BigDecimal("350.00")
        );
        if (request.status() != null) {
            disciplina.setStatus(request.status());
        }
        if (request.capacidadeMaxima() != null) {
            disciplina.setCapacidadeMaxima(request.capacidadeMaxima());
        }

        Disciplina salva = disciplinaRepository.save(disciplina);

        curso.adicionarDisciplina(salva.getId());
        cursoRepository.save(curso);

        curriculoRepository.findBySemestre(semestre).ifPresent(curriculo -> {
            curriculo.adicionarDisciplina(salva.getId());
            curriculoRepository.save(curriculo);
        });

        return enriquecer(salva, false);
    }

    public DisciplinaDtos.DisciplinaResponse atualizar(String id, DisciplinaDtos.DisciplinaRequest request) {
        Disciplina disciplina = disciplinaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Disciplina não encontrada."));

        String novoCodigo = request.codigo().trim().toUpperCase();
        String novoSemestre = request.semestre().trim();

        if ((!disciplina.getCodigo().equalsIgnoreCase(novoCodigo) || !disciplina.getSemestre().equals(novoSemestre))
                && disciplinaRepository.existsByCodigoIgnoreCaseAndSemestre(novoCodigo, novoSemestre)) {
            throw new BusinessException("Já existe outra disciplina com código '" + novoCodigo + "' no semestre " + novoSemestre + ".");
        }

        Curso novoCurso = cursoRepository.findById(request.cursoId())
                .orElseThrow(() -> new ResourceNotFoundException("Curso informado não encontrado."));

        Usuario professor = usuarioRepository.findById(request.professorId())
                .orElseThrow(() -> new ResourceNotFoundException("Professor informado não encontrado."));
        if (professor.getPerfil() != PerfilUsuario.PROFESSOR) {
            throw new BusinessException("O usuário selecionado não possui perfil de PROFESSOR.");
        }

        String cursoAnteriorId = disciplina.getCursoId();
        String semestreAnterior = disciplina.getSemestre();

        disciplina.setCodigo(novoCodigo);
        disciplina.setNome(request.nome().trim());
        disciplina.setCursoId(novoCurso.getId());
        disciplina.setProfessorId(professor.getId());
        disciplina.setSemestre(novoSemestre);
        disciplina.setTipo(request.tipo());
        disciplina.setCreditos(request.creditos());
        if (request.valor() != null) {
            disciplina.setValor(request.valor());
        }
        if (request.capacidadeMaxima() != null) {
            disciplina.setCapacidadeMaxima(request.capacidadeMaxima());
        }
        if (request.status() != null) {
            disciplina.setStatus(request.status());
        }

        Disciplina salva = disciplinaRepository.save(disciplina);

        if (cursoAnteriorId != null && !cursoAnteriorId.equals(novoCurso.getId())) {
            cursoRepository.findById(cursoAnteriorId).ifPresent(antigo -> {
                antigo.removerDisciplina(salva.getId());
                cursoRepository.save(antigo);
            });
            novoCurso.adicionarDisciplina(salva.getId());
            cursoRepository.save(novoCurso);
        }

        if (!semestreAnterior.equals(novoSemestre)) {
            curriculoRepository.findBySemestre(semestreAnterior).ifPresent(antigo -> {
                antigo.removerDisciplina(salva.getId());
                curriculoRepository.save(antigo);
            });
            curriculoRepository.findBySemestre(novoSemestre).ifPresent(novo -> {
                novo.adicionarDisciplina(salva.getId());
                curriculoRepository.save(novo);
            });
        }

        return enriquecer(salva, false);
    }

    public void excluir(String id) {
        Disciplina disciplina = disciplinaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Disciplina não encontrada."));

        long inscritosAtivos = matriculaRepository.countByDisciplinaIdAndStatus(id, StatusMatricula.ATIVA);
        if (inscritosAtivos > 0) {
            throw new BusinessException("Não é possível excluir uma disciplina que possui " + inscritosAtivos + " aluno(s) matriculado(s).");
        }

        if (disciplina.getCursoId() != null) {
            cursoRepository.findById(disciplina.getCursoId()).ifPresent(c -> {
                c.removerDisciplina(id);
                cursoRepository.save(c);
            });
        }
        curriculoRepository.findBySemestre(disciplina.getSemestre()).ifPresent(curr -> {
            curr.removerDisciplina(id);
            curriculoRepository.save(curr);
        });

        disciplinaRepository.delete(disciplina);
    }

    public List<DisciplinaDtos.DisciplinaResponse> enriquecerLista(List<Disciplina> disciplinas, Set<String> matriculadasIds) {
        Map<String, String> cursosMap = cursoRepository.findAll().stream()
                .collect(Collectors.toMap(Curso::getId, Curso::getNome, (a, b) -> a));
        Map<String, String> professoresMap = usuarioRepository.findByPerfilOrderByNomeAsc(PerfilUsuario.PROFESSOR).stream()
                .collect(Collectors.toMap(Usuario::getId, Usuario::getNome, (a, b) -> a));

        return disciplinas.stream()
                .map(d -> {
                    long inscritos = matriculaRepository.countByDisciplinaIdAndStatus(d.getId(), StatusMatricula.ATIVA);
                    long vagas = Math.max(0, d.getCapacidadeMaxima() - inscritos);
                    return new DisciplinaDtos.DisciplinaResponse(
                            d.getId(),
                            d.getCodigo(),
                            d.getNome(),
                            d.getCursoId(),
                            cursosMap.getOrDefault(d.getCursoId(), "Curso não encontrado"),
                            d.getProfessorId(),
                            professoresMap.getOrDefault(d.getProfessorId(), "Professor não atribuído"),
                            d.getSemestre(),
                            d.getTipo(),
                            d.getStatus(),
                            d.getCreditos(),
                            d.getValor(),
                            d.getCapacidadeMaxima(),
                            inscritos,
                            vagas,
                            matriculadasIds.contains(d.getId())
                    );
                })
                .toList();
    }

    public DisciplinaDtos.DisciplinaResponse enriquecer(Disciplina d, boolean matriculado) {
        String cursoNome = d.getCursoId() != null
                ? cursoRepository.findById(d.getCursoId()).map(Curso::getNome).orElse("Curso não encontrado")
                : "Sem curso";
        String professorNome = d.getProfessorId() != null
                ? usuarioRepository.findById(d.getProfessorId()).map(Usuario::getNome).orElse("Professor não atribuído")
                : "Não atribuído";
        long inscritos = matriculaRepository.countByDisciplinaIdAndStatus(d.getId(), StatusMatricula.ATIVA);
        long vagas = Math.max(0, d.getCapacidadeMaxima() - inscritos);

        return new DisciplinaDtos.DisciplinaResponse(
                d.getId(),
                d.getCodigo(),
                d.getNome(),
                d.getCursoId(),
                cursoNome,
                d.getProfessorId(),
                professorNome,
                d.getSemestre(),
                d.getTipo(),
                d.getStatus(),
                d.getCreditos(),
                d.getValor(),
                d.getCapacidadeMaxima(),
                inscritos,
                vagas,
                matriculado
        );
    }
}
