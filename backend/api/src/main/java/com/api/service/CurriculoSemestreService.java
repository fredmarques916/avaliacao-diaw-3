package com.api.service;

import com.api.dto.CurriculoDtos;
import com.api.dto.DisciplinaDtos;
import com.api.exception.BusinessException;
import com.api.exception.ResourceNotFoundException;
import com.api.model.CurriculoSemestre;
import com.api.model.Disciplina;
import com.api.model.Matricula;
import com.api.model.enums.StatusDisciplina;
import com.api.model.enums.StatusMatricula;
import com.api.repository.CurriculoSemestreRepository;
import com.api.repository.DisciplinaRepository;
import com.api.repository.MatriculaRepository;
import com.api.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class CurriculoSemestreService {

    private final CurriculoSemestreRepository curriculoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;
    private final UsuarioRepository usuarioRepository;
    private final DisciplinaService disciplinaService;
    private final CobrancaService cobrancaService;

    public CurriculoSemestreService(CurriculoSemestreRepository curriculoRepository,
                                    DisciplinaRepository disciplinaRepository,
                                    MatriculaRepository matriculaRepository,
                                    UsuarioRepository usuarioRepository,
                                    DisciplinaService disciplinaService,
                                    CobrancaService cobrancaService) {
        this.curriculoRepository = curriculoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.matriculaRepository = matriculaRepository;
        this.usuarioRepository = usuarioRepository;
        this.disciplinaService = disciplinaService;
        this.cobrancaService = cobrancaService;
    }

    public List<CurriculoDtos.CurriculoResponse> listarTodos() {
        return curriculoRepository.findAllByOrderBySemestreDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    public CurriculoSemestre obterEntidadeAtiva() {
        return curriculoRepository.findFirstByAtivoTrueOrderBySemestreDesc()
                .orElseThrow(() -> new ResourceNotFoundException("Nenhum currículo de semestre ativo encontrado."));
    }

    public CurriculoDtos.CurriculoResponse obterAtivo() {
        return curriculoRepository.findFirstByAtivoTrueOrderBySemestreDesc()
                .map(this::toResponse)
                .orElse(null);
    }

    public CurriculoDtos.CurriculoResponse criar(CurriculoDtos.CurriculoRequest request) {
        String semestre = request.semestre().trim();
        if (curriculoRepository.existsBySemestre(semestre)) {
            throw new BusinessException("Já existe um currículo cadastrado para o semestre '" + semestre + "'.");
        }

        CurriculoSemestre curriculo = new CurriculoSemestre(
                semestre,
                request.descricao() != null ? request.descricao().trim() : "Currículo do semestre " + semestre,
                request.dataInicioMatriculas(),
                request.dataFimMatriculas()
        );

        boolean tornarAtivo = request.ativo() == null || request.ativo();
        if (tornarAtivo) {
            desativarOutrosCurriculos(null);
            curriculo.setAtivo(true);
        } else {
            curriculo.setAtivo(false);
        }

        if (request.disciplinasIds() != null && !request.disciplinasIds().isEmpty()) {
            curriculo.setDisciplinasIds(request.disciplinasIds());
        } else {
            List<String> discIds = disciplinaRepository.findBySemestreOrderByCodigoAsc(semestre).stream()
                    .map(Disciplina::getId)
                    .toList();
            curriculo.setDisciplinasIds(discIds);
        }

        return toResponse(curriculoRepository.save(curriculo));
    }

    public CurriculoDtos.CurriculoResponse atualizar(String id, CurriculoDtos.CurriculoRequest request) {
        CurriculoSemestre curriculo = curriculoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Currículo do semestre não encontrado."));

        String novoSemestre = request.semestre().trim();
        if (!curriculo.getSemestre().equals(novoSemestre) && curriculoRepository.existsBySemestre(novoSemestre)) {
            throw new BusinessException("Já existe outro currículo cadastrado para o semestre '" + novoSemestre + "'.");
        }

        curriculo.setSemestre(novoSemestre);
        if (request.descricao() != null) {
            curriculo.setDescricao(request.descricao().trim());
        }
        curriculo.setDataInicioMatriculas(request.dataInicioMatriculas());
        curriculo.setDataFimMatriculas(request.dataFimMatriculas());
        if (request.disciplinasIds() != null) {
            curriculo.setDisciplinasIds(request.disciplinasIds());
        }
        if (Boolean.TRUE.equals(request.ativo())) {
            desativarOutrosCurriculos(curriculo.getId());
            curriculo.setAtivo(true);
        } else if (Boolean.FALSE.equals(request.ativo())) {
            curriculo.setAtivo(false);
        }

        return toResponse(curriculoRepository.save(curriculo));
    }

    public CurriculoDtos.CurriculoResponse abrirPeriodo(String id) {
        CurriculoSemestre curriculo = curriculoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Currículo do semestre não encontrado."));

        desativarOutrosCurriculos(curriculo.getId());
        curriculo.setAtivo(true);
        curriculo.abrirPeriodoMatriculas();

        List<Disciplina> disciplinas = obterDisciplinasDoCurriculo(curriculo);
        for (Disciplina d : disciplinas) {
            long inscritos = matriculaRepository.countByDisciplinaIdAndStatus(d.getId(), StatusMatricula.ATIVA);
            if (inscritos >= d.getCapacidadeMaxima()) {
                d.setStatus(StatusDisciplina.ENCERRADA);
            } else {
                d.setStatus(StatusDisciplina.ABERTA);
            }
            disciplinaRepository.save(d);
        }

        return toResponse(curriculoRepository.save(curriculo));
    }

    public CurriculoDtos.CurriculoResponse fecharPeriodo(String id) {
        CurriculoSemestre curriculo = curriculoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Currículo do semestre não encontrado."));

        curriculo.fecharPeriodoMatriculas();
        return toResponse(curriculoRepository.save(curriculo));
    }

    public CurriculoDtos.EncerramentoPeriodoResponse encerrarPeriodo(String id) {
        CurriculoSemestre curriculo = curriculoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Currículo do semestre não encontrado."));

        curriculo.encerrarPeriodoMatriculas();
        curriculoRepository.save(curriculo);

        List<Disciplina> disciplinas = obterDisciplinasDoCurriculo(curriculo);
        List<CurriculoDtos.ResultadoDisciplinaEncerramento> resultados = new ArrayList<>();
        Set<String> alunosAfetadosPorCancelamento = new HashSet<>();

        int totalAtivas = 0;
        int totalCanceladas = 0;

        for (Disciplina disciplina : disciplinas) {
            StatusDisciplina anterior = disciplina.getStatus();
            long inscritos = matriculaRepository.countByDisciplinaIdAndStatus(disciplina.getId(), StatusMatricula.ATIVA);
            StatusDisciplina finalStatus = disciplina.avaliarEncerramentoPeriodo(inscritos);
            disciplinaRepository.save(disciplina);

            if (finalStatus == StatusDisciplina.CANCELADA) {
                totalCanceladas++;
                List<Matricula> matriculasAtivas = matriculaRepository
                        .findByDisciplinaIdAndStatusOrderByDataMatriculaAsc(disciplina.getId(), StatusMatricula.ATIVA);
                for (Matricula m : matriculasAtivas) {
                    m.cancelarPorTurma();
                    matriculaRepository.save(m);
                    alunosAfetadosPorCancelamento.add(m.getAlunoId());
                }
            } else {
                totalAtivas++;
            }

            resultados.add(new CurriculoDtos.ResultadoDisciplinaEncerramento(
                    disciplina.getId(),
                    disciplina.getCodigo(),
                    disciplina.getNome(),
                    inscritos,
                    anterior,
                    finalStatus
            ));
        }

        for (String alunoId : alunosAfetadosPorCancelamento) {
            usuarioRepository.findById(alunoId).ifPresent(aluno ->
                    cobrancaService.notificarSistemaCobrancas(
                            aluno,
                            curriculo.getSemestre(),
                            "TURMA_CANCELADA",
                            "Cobrança recalculada após cancelamento de disciplina(s) com menos de 3 inscritos no encerramento do período " + curriculo.getSemestre() + "."
                    )
            );
        }

        return new CurriculoDtos.EncerramentoPeriodoResponse(
                curriculo.getId(),
                curriculo.getSemestre(),
                curriculo.getStatusPeriodo(),
                curriculo.getEncerradoEm(),
                disciplinas.size(),
                totalAtivas,
                totalCanceladas,
                resultados
        );
    }

    public void excluir(String id) {
        CurriculoSemestre curriculo = curriculoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Currículo do semestre não encontrado."));
        curriculoRepository.delete(curriculo);
    }

    private void desativarOutrosCurriculos(String manterId) {
        for (CurriculoSemestre outro : curriculoRepository.findAll()) {
            if (outro.isAtivo() && (manterId == null || !outro.getId().equals(manterId))) {
                outro.setAtivo(false);
                curriculoRepository.save(outro);
            }
        }
    }

    private List<Disciplina> obterDisciplinasDoCurriculo(CurriculoSemestre curriculo) {
        Map<String, Disciplina> mapa = new LinkedHashMap<>();
        for (Disciplina d : disciplinaRepository.findBySemestreOrderByCodigoAsc(curriculo.getSemestre())) {
            mapa.put(d.getId(), d);
        }
        if (curriculo.getDisciplinasIds() != null && !curriculo.getDisciplinasIds().isEmpty()) {
            for (Disciplina d : disciplinaRepository.findAllById(curriculo.getDisciplinasIds())) {
                mapa.putIfAbsent(d.getId(), d);
            }
        }
        return new ArrayList<>(mapa.values());
    }

    public CurriculoDtos.CurriculoResponse toResponse(CurriculoSemestre curriculo) {
        List<Disciplina> disciplinas = obterDisciplinasDoCurriculo(curriculo);
        List<DisciplinaDtos.DisciplinaResponse> enriquecidas = disciplinaService.enriquecerLista(disciplinas, Set.of());
        List<String> ids = disciplinas.stream().map(Disciplina::getId).toList();

        return new CurriculoDtos.CurriculoResponse(
                curriculo.getId(),
                curriculo.getSemestre(),
                curriculo.getDescricao(),
                curriculo.isAtivo(),
                curriculo.isPeriodoMatriculasAberto(),
                curriculo.getStatusPeriodo(),
                curriculo.getDataInicioMatriculas(),
                curriculo.getDataFimMatriculas(),
                curriculo.getEncerradoEm(),
                ids,
                enriquecidas
        );
    }
}
