package com.api.service;

import com.api.model.CobrancaNotificacao;
import com.api.model.Disciplina;
import com.api.model.ItemCobranca;
import com.api.model.Matricula;
import com.api.model.Usuario;
import com.api.model.enums.StatusCobranca;
import com.api.model.enums.StatusMatricula;
import com.api.repository.CobrancaNotificacaoRepository;
import com.api.repository.DisciplinaRepository;
import com.api.repository.MatriculaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CobrancaService {

    private static final Logger log = LoggerFactory.getLogger(CobrancaService.class);

    private final CobrancaNotificacaoRepository cobrancaRepository;
    private final MatriculaRepository matriculaRepository;
    private final DisciplinaRepository disciplinaRepository;

    public CobrancaService(CobrancaNotificacaoRepository cobrancaRepository,
                           MatriculaRepository matriculaRepository,
                           DisciplinaRepository disciplinaRepository) {
        this.cobrancaRepository = cobrancaRepository;
        this.matriculaRepository = matriculaRepository;
        this.disciplinaRepository = disciplinaRepository;
    }

    public CobrancaNotificacao notificarSistemaCobrancas(Usuario aluno, String semestre,
                                                         String tipoEvento, String mensagem) {
        List<Matricula> ativas = matriculaRepository.findByAlunoIdAndSemestreAndStatus(
                aluno.getId(), semestre, StatusMatricula.ATIVA);

        List<String> discIds = ativas.stream().map(Matricula::getDisciplinaId).toList();
        Map<String, Disciplina> discMap = disciplinaRepository.findAllById(discIds).stream()
                .collect(Collectors.toMap(Disciplina::getId, Function.identity(), (a, b) -> a));

        List<ItemCobranca> itens = new ArrayList<>();
        for (Matricula m : ativas) {
            Disciplina d = discMap.get(m.getDisciplinaId());
            if (d != null) {
                itens.add(new ItemCobranca(d.getId(), d.getCodigo(), d.getNome(), d.getTipo(), d.getValor()));
            }
        }

        StatusCobranca status;
        if (itens.isEmpty()) {
            status = StatusCobranca.CANCELADA;
        } else if ("MATRICULA_EFETIVADA".equals(tipoEvento)) {
            status = StatusCobranca.ENVIADA;
        } else {
            status = StatusCobranca.ATUALIZADA;
        }

        CobrancaNotificacao notificacao = new CobrancaNotificacao(
                aluno.getId(),
                aluno.getNome(),
                aluno.getEmail(),
                semestre,
                tipoEvento,
                itens,
                status,
                mensagem
        );

        CobrancaNotificacao salva = cobrancaRepository.save(notificacao);
        log.info("[Sistema de Cobranças] Evento={} | Aluno={} ({}) | Semestre={} | Disciplinas={} | Total=R$ {}",
                tipoEvento, aluno.getNome(), aluno.getEmail(), semestre, itens.size(), salva.getValorTotal());
        return salva;
    }

    public List<CobrancaNotificacao> listarTodas() {
        return cobrancaRepository.findAllByOrderByDataHoraDesc();
    }

    public List<CobrancaNotificacao> listarPorAluno(String alunoId) {
        return cobrancaRepository.findByAlunoIdOrderByDataHoraDesc(alunoId);
    }
}
