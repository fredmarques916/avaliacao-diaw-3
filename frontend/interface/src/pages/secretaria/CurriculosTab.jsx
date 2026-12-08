import { useState } from 'react';
import { StatusBadge, formatDateTime } from '../../components/StatusBadge';
import { secretariaApi } from '../../services/api';

const EMPTY = {
  semestre: '',
  descricao: '',
  dataInicioMatriculas: '',
  dataFimMatriculas: '',
  ativo: true,
};

export function CurriculosTab({ curriculos, onReload, onNotify, onEncerramentoResultado }) {
  const [form, setForm] = useState(EMPTY);
  const [salvando, setSalvando] = useState(false);
  const [acaoId, setAcaoId] = useState(null);

  async function criar(e) {
    e.preventDefault();
    setSalvando(true);
    try {
      await secretariaApi.criarCurriculo({
        semestre: form.semestre,
        descricao: form.descricao,
        dataInicioMatriculas: form.dataInicioMatriculas || null,
        dataFimMatriculas: form.dataFimMatriculas || null,
        ativo: form.ativo,
      });
      setForm(EMPTY);
      onNotify('success', 'Currículo do semestre criado com sucesso.');
      await onReload();
    } catch (err) {
      onNotify('error', err.message);
    } finally {
      setSalvando(false);
    }
  }

  async function abrirPeriodo(c) {
    setAcaoId(c.id);
    try {
      await secretariaApi.abrirPeriodo(c.id);
      onNotify('success', `Período de matrículas do semestre ${c.semestre} ABERTO.`);
      await onReload();
    } catch (err) {
      onNotify('error', err.message);
    } finally {
      setAcaoId(null);
    }
  }

  async function fecharPeriodo(c) {
    setAcaoId(c.id);
    try {
      await secretariaApi.fecharPeriodo(c.id);
      onNotify('warning', `Período de matrículas do semestre ${c.semestre} FECHADO temporariamente.`);
      await onReload();
    } catch (err) {
      onNotify('error', err.message);
    } finally {
      setAcaoId(null);
    }
  }

  async function encerrarPeriodo(c) {
    const ok = window.confirm(
      `Confirma o ENCERRAMENTO do período de matrículas de ${c.semestre}?\n\n` +
        `Regra automática:\n` +
        `• Disciplinas com menos de 3 alunos serão CANCELADAS.\n` +
        `• Disciplinas com 3 ou mais alunos permanecerão ATIVAS.`
    );
    if (!ok) return;

    setAcaoId(c.id);
    try {
      const resultado = await secretariaApi.encerrarPeriodo(c.id);
      onEncerramentoResultado(resultado);
      onNotify(
        'info',
        `Período ${resultado.semestre} encerrado! ${resultado.totalAtivas} disciplina(s) ATIVA(s) e ${resultado.totalCanceladas} CANCELADA(s).`
      );
      await onReload();
    } catch (err) {
      onNotify('error', err.message);
    } finally {
      setAcaoId(null);
    }
  }

  return (
    <>
      <div className="card">
        <div className="card-header">
          <h2>Novo Currículo de Semestre</h2>
        </div>
        <form onSubmit={criar}>
          <div className="form-grid">
            <div className="field">
              <label>Semestre</label>
              <input
                value={form.semestre}
                onChange={(e) => setForm({ ...form, semestre: e.target.value })}
                placeholder="ex: 2027/1"
                required
              />
            </div>
            <div className="field">
              <label>Descrição</label>
              <input
                value={form.descricao}
                onChange={(e) => setForm({ ...form, descricao: e.target.value })}
                placeholder="ex: Oferta Regular 1º Semestre 2027"
              />
            </div>
            <div className="field">
              <label>Início das Matrículas</label>
              <input
                type="date"
                value={form.dataInicioMatriculas}
                onChange={(e) => setForm({ ...form, dataInicioMatriculas: e.target.value })}
              />
            </div>
            <div className="field">
              <label>Término Previsto</label>
              <input
                type="date"
                value={form.dataFimMatriculas}
                onChange={(e) => setForm({ ...form, dataFimMatriculas: e.target.value })}
              />
            </div>
          </div>
          <div className="form-actions">
            <button type="submit" className="btn btn-primary" disabled={salvando}>
              {salvando ? 'Criando...' : 'Gerar Currículo do Semestre'}
            </button>
          </div>
        </form>
      </div>

      <div className="card">
        <div className="card-header">
          <h2>Currículos e Controle do Período de Matrículas</h2>
        </div>
        {curriculos.length === 0 ? (
          <div className="empty-state">Nenhum currículo de semestre cadastrado.</div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Semestre</th>
                  <th>Descrição</th>
                  <th>Disciplinas</th>
                  <th>Status do Período</th>
                  <th>Encerrado em</th>
                  <th>Controles</th>
                </tr>
              </thead>
              <tbody>
                {curriculos.map((c) => (
                  <tr key={c.id}>
                    <td>
                      <strong>{c.semestre}</strong>{' '}
                      {c.ativo && <span className="badge badge-primary">Atual</span>}
                    </td>
                    <td>{c.descricao || '—'}</td>
                    <td>{c.disciplinas?.length || 0} disciplina(s)</td>
                    <td>
                      <StatusBadge value={c.statusPeriodo} />
                    </td>
                    <td>{formatDateTime(c.encerradoEm)}</td>
                    <td>
                      <div className="actions-cell">
                        <button
                          type="button"
                          className="btn btn-success btn-sm"
                          disabled={acaoId === c.id || c.periodoMatriculasAberto}
                          onClick={() => abrirPeriodo(c)}
                        >
                          Abrir Período
                        </button>
                        <button
                          type="button"
                          className="btn btn-warning btn-sm"
                          disabled={acaoId === c.id || !c.periodoMatriculasAberto}
                          onClick={() => fecharPeriodo(c)}
                        >
                          Fechar
                        </button>
                        <button
                          type="button"
                          className="btn btn-danger btn-sm"
                          disabled={acaoId === c.id}
                          onClick={() => encerrarPeriodo(c)}
                        >
                          Encerrar Período (&lt;3 Cancela)
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </>
  );
}
