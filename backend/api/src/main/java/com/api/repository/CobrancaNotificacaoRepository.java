package com.api.repository;

import com.api.model.CobrancaNotificacao;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CobrancaNotificacaoRepository extends MongoRepository<CobrancaNotificacao, String> {
    List<CobrancaNotificacao> findAllByOrderByDataHoraDesc();
    List<CobrancaNotificacao> findByAlunoIdOrderByDataHoraDesc(String alunoId);
    List<CobrancaNotificacao> findBySemestreOrderByDataHoraDesc(String semestre);
}
