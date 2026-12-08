import { useState } from 'react';
import { StatusBadge, formatCurrency } from '../../components/StatusBadge';
import { secretariaApi } from '../../services/api';

const EMPTY = {
  codigo: '',
  nome: '',
  cursoId: '',
  professorId: '',
  semestre: '2026/2',
  tipo: 'OBRIGATORIA',
  status: 'ABERTA',
  creditos: 4,
  valor: 380,
  capacidadeMaxima: 60,
};

export function DisciplinasTab({ disciplinas, cursos, professores, semestrePadrao, onReload, onNotify }) {
  const [form, setForm] = useState({ ...EMPTY, semestre: semestrePadrao || '2026/2' });
  const [editId, setEditId] = useState(null);
  const [salvando, setSalvando] = useState(false);

  function iniciarEdicao(d) {
    setEditId(d.id);
    setForm({
      codigo: d.codigo,
      nome: d.nome,
      cursoId: d.cursoId || '',
      professorId: d.professorId || '',
      semestre: d.semestre,
      tipo: d.tipo,
      status: d.status,
      creditos: d.creditos,
      valor: d.valor,
      capacidadeMaxima: d.capacidadeMaxima,
    });
  }

  function cancelar() {
    setEditId(null);
    setForm({ ...EMPTY, semestre: semestrePadrao || '2026/2' });
  }

  async function salvar(e) {
    e.preventDefault();
    setSalvando(true);
    try {
      const payload = {
        ...form,
        creditos: Number(form.creditos),
        valor: Number(form.valor),
        capacidadeMaxima: Number(form.capacidadeMaxima),
      };
      if (editId) {
        await secretariaApi.atualizarDisciplina(editId, payload);
        onNotify('success', 'Disciplina atualizada com sucesso.');
      } else {
        await secretariaApi.criarDisciplina(payload);
        onNotify('success', 'Disciplina cadastrada com sucesso.');
      }
      cancelar();
      await onReload();
    } catch (err) {
      onNotify('error', err.message);
    } finally {
      setSalvando(false);
    }
  }

  async function excluir(d) {
    if (!window.confirm(`Deseja excluir a disciplina "${d.codigo} - ${d.nome}"?`)) return;
    try {
      await secretariaApi.excluirDisciplina(d.id);
      onNotify('info', 'Disciplina removida.');
      await onReload();
    } catch (err) {
      onNotify('error', err.message);
    }
  }

  return (
    <>
      <div className="card">
        <div className="card-header">
          <h2>{editId ? 'Editar Disciplina' : 'Nova Disciplina'}</h2>
        </div>
        <form onSubmit={salvar}>
          <div className="form-grid">
            <div className="field">
              <label>Código</label>
              <input
                value={form.codigo}
                onChange={(e) => setForm({ ...form, codigo: e.target.value })}
                placeholder="ex: DIAW-401"
                required
              />
            </div>
            <div className="field">
              <label>Nome</label>
              <input
                value={form.nome}
                onChange={(e) => setForm({ ...form, nome: e.target.value })}
                placeholder="Nome da disciplina"
                required
              />
            </div>
            <div className="field">
              <label>Curso</label>
              <select value={form.cursoId} onChange={(e) => setForm({ ...form, cursoId: e.target.value })} required>
                <option value="">Selecione um curso</option>
                {cursos.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.codigo} — {c.nome}
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label>Professor Responsável</label>
              <select
                value={form.professorId}
                onChange={(e) => setForm({ ...form, professorId: e.target.value })}
                required
              >
                <option value="">Selecione um professor</option>
                {professores.map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.nome}
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label>Semestre</label>
              <input
                value={form.semestre}
                onChange={(e) => setForm({ ...form, semestre: e.target.value })}
                placeholder="ex: 2026/2"
                required
              />
            </div>
            <div className="field">
              <label>Tipo</label>
              <select value={form.tipo} onChange={(e) => setForm({ ...form, tipo: e.target.value })}>
                <option value="OBRIGATORIA">Obrigatória</option>
                <option value="OPTATIVA">Optativa</option>
              </select>
            </div>
            <div className="field">
              <label>Status</label>
              <select value={form.status} onChange={(e) => setForm({ ...form, status: e.target.value })}>
                <option value="ABERTA">ABERTA</option>
                <option value="ATIVA">ATIVA</option>
                <option value="CANCELADA">CANCELADA</option>
                <option value="ENCERRADA">ENCERRADA</option>
              </select>
            </div>
            <div className="field">
              <label>Créditos</label>
              <input
                type="number"
                min={1}
                value={form.creditos}
                onChange={(e) => setForm({ ...form, creditos: e.target.value })}
                required
              />
            </div>
            <div className="field">
              <label>Valor (R$)</label>
              <input
                type="number"
                step="0.01"
                min={0}
                value={form.valor}
                onChange={(e) => setForm({ ...form, valor: e.target.value })}
                required
              />
            </div>
            <div className="field">
              <label>Limite de Vagas (máx. 60)</label>
              <input
                type="number"
                min={3}
                max={60}
                value={form.capacidadeMaxima}
                onChange={(e) => setForm({ ...form, capacidadeMaxima: e.target.value })}
                required
              />
            </div>
          </div>

          <div className="form-actions">
            <button type="submit" className="btn btn-primary" disabled={salvando}>
              {salvando ? 'Salvando...' : editId ? 'Atualizar Disciplina' : 'Cadastrar Disciplina'}
            </button>
            {editId && (
              <button type="button" className="btn btn-outline" onClick={cancelar}>
                Cancelar
              </button>
            )}
          </div>
        </form>
      </div>

      <div className="card">
        <div className="card-header">
          <h2>Disciplinas Cadastradas ({disciplinas.length})</h2>
        </div>
        {disciplinas.length === 0 ? (
          <div className="empty-state">Nenhuma disciplina cadastrada.</div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Código</th>
                  <th>Disciplina</th>
                  <th>Curso / Professor</th>
                  <th>Semestre</th>
                  <th>Tipo</th>
                  <th>Ocupação</th>
                  <th>Valor</th>
                  <th>Status</th>
                  <th>Ações</th>
                </tr>
              </thead>
              <tbody>
                {disciplinas.map((d) => (
                  <tr key={d.id}>
                    <td>
                      <span className="code-chip">{d.codigo}</span>
                    </td>
                    <td>
                      <strong>{d.nome}</strong>
                      <div style={{ fontSize: '0.78rem', color: '#64748b' }}>{d.creditos} créditos</div>
                    </td>
                    <td>
                      <div>{d.cursoNome}</div>
                      <small style={{ color: '#64748b' }}>{d.professorNome}</small>
                    </td>
                    <td>{d.semestre}</td>
                    <td>
                      <StatusBadge value={d.tipo} />
                    </td>
                    <td>
                      <strong>
                        {d.quantidadeInscritos} / {d.capacidadeMaxima}
                      </strong>
                    </td>
                    <td>{formatCurrency(d.valor)}</td>
                    <td>
                      <StatusBadge value={d.status} />
                    </td>
                    <td>
                      <div className="actions-cell">
                        <button type="button" className="btn btn-outline btn-sm" onClick={() => iniciarEdicao(d)}>
                          Editar
                        </button>
                        <button type="button" className="btn btn-danger btn-sm" onClick={() => excluir(d)}>
                          Excluir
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
