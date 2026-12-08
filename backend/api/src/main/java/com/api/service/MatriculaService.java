package com.api.service;

import com.api.dto.DisciplinaDtos;
import com.api.dto.MatriculaDtos;
import com.api.exception.BusinessException;
import com.api.exception.ResourceNotFoundException;
import com.api.model.CurriculoSemestre;
import com.api.model.Curso;
import com.api.model.Disciplina;
import com.api.model.Matricula;
import com.api.model.Usuario;
import com.api.model.enums.PerfilUsuario;
import com.api.model.enums.StatusDisciplina;
import com.api.model.enums.StatusMatricula;
import com.api.model.enums.TipoDisciplina;
import com.api.repository.CursoRepository;
import com.api.repository.DisciplinaRepository;
import com.api.repository.MatriculaRepository;
import com.api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MatriculaService {

    private final MatriculaRepository matriculaRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursoRepository;
    private final CurriculoSemestreService curriculoService;
    private final DisciplinaService disciplinaService;
    private final CobrancaService cobrancaService;

    public MatriculaService(MatriculaRepository matriculaRepository,
                            DisciplinaRepository disciplinaRepository,
                            UsuarioRepository usuarioRepository,
                            CursoRepository cursoRepository,
                            CurriculoSemestreService curriculoService,
                            DisciplinaService disciplinaService,
                            CobrancaService cobrancaService) {
        this.matriculaRepository = matriculaRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
        this.curriculoService = curriculoService;
        this.disciplinaService = disciplinaService;
        this.cobrancaService = cobrancaService;
    }

    public MatriculaDtos.ResumoAlunoResponse obterResumoAluno(String alunoId) {
        CurriculoSemestre curriculo = curriculoService.obterEntidadeAtiva();
        String semestre = curriculo.getSemestre();

        List<Matricula> historico = matriculaRepository.findByAlunoIdAndSemestreOrderByDataMatriculaDesc(alunoId, semestre);
        List<MatriculaDtos.MatriculaDetalheResponse> historicoDetalhado = mapearDetalhes(historico);
        List<MatriculaDtos.MatriculaDetalheResponse> ativas = historicoDetalhado.stream()
                .filter(m -> m.statusMatricula() == StatusMatricula.ATIVA)
                .toList();

        long obrigatorias = ativas.stream().filter(m -> m.tipoDisciplina() == TipoDisciplina.OBRIGATORIA).count();
        long optativas = ativas.stream().filter(m -> m.tipoDisciplina() == TipoDisciplina.OPTATIVA).count();
        BigDecimal valorTotal = ativas.stream()
                .map(m -> m.valor() != null ? m.valor() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new MatriculaDtos.ResumoAlunoResponse(
                semestre,
                curriculo.isPeriodoMatriculasAberto(),
                curriculo.getStatusPeriodo(),
                obrigatorias,
                Matricula.MAX_OBRIGATORIAS_SEMESTRE,
                optativas,
                Matricula.MAX_OPTATIVAS_SEMESTRE,
                valorTotal,
                ativas,
                historicoDetalhado
        );
    }

    public List<DisciplinaDtos.DisciplinaResponse> listarDisciplinasSemestreParaAluno(String alunoId) {
        CurriculoSemestre curriculo = curriculoService.obterEntidadeAtiva();
        String semestre = curriculo.getSemestre();

        Set<String> matriculadasIds = matriculaRepository
                .findByAlunoIdAndSemestreAndStatus(alunoId, semestre, StatusMatricula.ATIVA)
                .stream()
                .map(Matricula::getDisciplinaId)
                .collect(Collectors.toSet());

        List<Disciplina> disciplinas = disciplinaRepository.findBySemestreOrderByCodigoAsc(semestre);
        return disciplinaService.enriquecerLista(disciplinas, matriculadasIds);
    }

    public MatriculaDtos.MatriculaDetalheResponse realizarMatricula(String alunoId, String disciplinaId) {
        Usuario aluno = usuarioRepository.findById(alunoId)
                .orElseThrow(() -> new ResourceNotFoundException("Aluno não encontrado."));
        if (!aluno.isAluno()) {
            throw new BusinessException("Apenas usuários com perfil ALUNO podem realizar matrículas.");
        }

        CurriculoSemestre curriculo = curriculoService.obterEntidadeAtiva();
        if (!curriculo.isPeriodoMatriculasAberto()) {
            throw new BusinessException("O período de matrículas do semestre " + curriculo.getSemestre() + " está fechado. Novas inscrições não são permitidas.");
        }

        Disciplina disciplina = disciplinaRepository.findById(disciplinaId)
                .orElseThrow(() -> new ResourceNotFoundException("Disciplina não encontrada."));

        if (!curriculo.getSemestre().equals(disciplina.getSemestre())) {
            throw new BusinessException("A disciplina selecionada não pertence ao semestre letivo atual (" + curriculo.getSemestre() + ").");
        }

        if (disciplina.getStatus() == StatusDisciplina.CANCELADA) {
            throw new BusinessException("Esta disciplina foi cancelada e não aceita matrículas.");
        }

        long totalInscritos = matriculaRepository.countByDisciplinaIdAndStatus(disciplinaId, StatusMatricula.ATIVA);
        if (disciplina.getStatus() == StatusDisciplina.ENCERRADA || totalInscritos >= disciplina.getCapacidadeMaxima()) {
            throw new BusinessException("Turma lotada! Esta disciplina já atingiu o limite máximo de " + disciplina.getCapacidadeMaxima() + " alunos e encontra-se ENCERRADA.");
        }

        boolean jaMatriculado = matriculaRepository.existsByAlunoIdAndDisciplinaIdAndSemestreAndStatus(
                alunoId, disciplinaId, curriculo.getSemestre(), StatusMatricula.ATIVA);
        if (jaMatriculado) {
            throw new BusinessException("Você já está matriculado nesta disciplina neste semestre.");
        }

        if (disciplina.getTipo() == TipoDisciplina.OBRIGATORIA) {
            long qtdObrigatorias = matriculaRepository.countByAlunoIdAndSemestreAndTipoDisciplinaAndStatus(
                    alunoId, curriculo.getSemestre(), TipoDisciplina.OBRIGATORIA, StatusMatricula.ATIVA);
            if (qtdObrigatorias >= Matricula.MAX_OBRIGATORIAS_SEMESTRE) {
                throw new BusinessException("Limite excedido: um aluno pode se matricular em no máximo "
                        + Matricula.MAX_OBRIGATORIAS_SEMESTRE + " disciplinas obrigatórias por semestre.");
            }
        } else {
            long qtdOptativas = matriculaRepository.countByAlunoIdAndSemestreAndTipoDisciplinaAndStatus(
                    alunoId, curriculo.getSemestre(), TipoDisciplina.OPTATIVA, StatusMatricula.ATIVA);
            if (qtdOptativas >= Matricula.MAX_OPTATIVAS_SEMESTRE) {
                throw new BusinessException("Limite excedido: um aluno pode se matricular em no máximo "
                        + Matricula.MAX_OPTATIVAS_SEMESTRE + " disciplinas optativas por semestre.");
            }
        }

        Matricula matricula = new Matricula(alunoId, disciplinaId, curriculo.getSemestre(), disciplina.getTipo());
        Matricula salva = matriculaRepository.save(matricula);

        long novoTotal = matriculaRepository.countByDisciplinaIdAndStatus(disciplinaId, StatusMatricula.ATIVA);
        disciplina.atualizarStatusPorLotacao(novoTotal, true);
        disciplinaRepository.save(disciplina);

        cobrancaService.notificarSistemaCobrancas(
                aluno,
                curriculo.getSemestre(),
                "MATRICULA_EFETIVADA",
                "Matrícula efetivada na disciplina " + disciplina.getCodigo() + " - " + disciplina.getNome() + "."
        );

        return mapearDetalhes(List.of(salva)).getFirst();
    }

    public void cancelarMatricula(String alunoId, String matriculaId) {
        Usuario aluno = usuarioRepository.findById(alunoId)
                .orElseThrow(() -> new ResourceNotFoundException("Aluno não encontrado."));

        Matricula matricula = matriculaRepository.findById(matriculaId)
                .orElseThrow(() -> new ResourceNotFoundException("Matrícula não encontrada."));

        if (!matricula.getAlunoId().equals(alunoId)) {
            throw new BusinessException("Você só pode cancelar suas próprias matrículas.");
        }
        if (matricula.getStatus() != StatusMatricula.ATIVA) {
            throw new BusinessException("Esta matrícula já foi cancelada.");
        }

        CurriculoSemestre curriculo = curriculoService.obterEntidadeAtiva();
        if (!curriculo.isPeriodoMatriculasAberto() || !curriculo.getSemestre().equals(matricula.getSemestre())) {
            throw new BusinessException("Cancelamentos só são permitidos enquanto o período de matrículas do semestre atual estiver aberto.");
        }

        matricula.cancelar();
        matriculaRepository.save(matricula);

        Disciplina disciplina = disciplinaRepository.findById(matricula.getDisciplinaId()).orElse(null);
        String nomeDisciplina = matricula.getDisciplinaId();
        if (disciplina != null) {
            nomeDisciplina = disciplina.getCodigo() + " - " + disciplina.getNome();
            long novoTotal = matriculaRepository.countByDisciplinaIdAndStatus(disciplina.getId(), StatusMatricula.ATIVA);
            disciplina.atualizarStatusPorLotacao(novoTotal, true);
            disciplinaRepository.save(disciplina);
        }

        cobrancaService.notificarSistemaCobrancas(
                aluno,
                curriculo.getSemestre(),
                "MATRICULA_CANCELADA",
                "Matrícula cancelada na disciplina " + nomeDisciplina + ". Cobrança semestral atualizada."
        );
    }

    private List<MatriculaDtos.MatriculaDetalheResponse> mapearDetalhes(List<Matricula> matriculas) {
        if (matriculas.isEmpty()) {
            return List.of();
        }
        List<String> discIds = matriculas.stream().map(Matricula::getDisciplinaId).distinct().toList();
        Map<String, Disciplina> discMap = disciplinaRepository.findAllById(discIds).stream()
                .collect(Collectors.toMap(Disciplina::getId, Function.identity(), (a, b) -> a));
        Map<String, String> cursosMap = cursoRepository.findAll().stream()
                .collect(Collectors.toMap(Curso::getId, Curso::getNome, (a, b) -> a));
        Map<String, String> profsMap = usuarioRepository.findByPerfilOrderByNomeAsc(PerfilUsuario.PROFESSOR).stream()
                .collect(Collectors.toMap(Usuario::getId, Usuario::getNome, (a, b) -> a));

        return matriculas.stream()
                .map(m -> {
                    Disciplina d = discMap.get(m.getDisciplinaId());
                    return new MatriculaDtos.MatriculaDetalheResponse(
                            m.getId(),
                            m.getDisciplinaId(),
                            d != null ? d.getCodigo() : "-",
                            d != null ? d.getNome() : "Disciplina removida",
                            d != null ? cursosMap.getOrDefault(d.getCursoId(), "-") : "-",
                            d != null ? profsMap.getOrDefault(d.getProfessorId(), "-") : "-",
                            m.getSemestre(),
                            m.getTipoDisciplina(),
                            d != null ? d.getStatus() : StatusDisciplina.CANCELADA,
                            m.getStatus(),
                            d != null ? d.getValor() : BigDecimal.ZERO,
                            m.getDataMatricula(),
                            m.getDataCancelamento()
                    );
                })
                .toList();
    }
}
