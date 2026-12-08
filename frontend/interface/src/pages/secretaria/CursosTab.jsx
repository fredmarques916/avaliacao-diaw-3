import { useState } from 'react';
import { StatusBadge } from '../../components/StatusBadge';
import { secretariaApi } from '../../services/api';

const EMPTY = { codigo: '', nome: '', numeroCreditos: 200 };

export function CursosTab({ cursos, onReload, onNotify }) {
  const [form, setForm] = useState(EMPTY);
  const [editId, setEditId] = useState(null);
  const [salvando, setSalvando] = useState(false);

  function iniciarEdicao(curso) {
    setEditId(curso.id);
    setForm({
      codigo: curso.codigo,
      nome: curso.nome,
      numeroCreditos: curso.numeroCreditos,
    });
  }

  function cancelar() {
    setEditId(null);
    setForm(EMPTY);
  }

  async function salvar(e) {
    e.preventDefault();
    setSalvando(true);
    try {
      const payload = {
        codigo: form.codigo,
        nome: form.nome,
        numeroCreditos: Number(form.numeroCreditos),
      };
      if (editId) {
        await secretariaApi.atualizarCurso(editId, payload);
        onNotify('success', 'Curso atualizado com sucesso.');
      } else {
        await secretariaApi.criarCurso(payload);
        onNotify('success', 'Curso cadastrado com sucesso.');
      }
      cancelar();
      await onReload();
    } catch (err) {
      onNotify('error', err.message);
    } finally {
      setSalvando(false);
    }
  }

  async function excluir(curso) {
    if (!window.confirm(`Deseja excluir o curso "${curso.nome}"?`)) return;
    try {
      await secretariaApi.excluirCurso(curso.id);
      onNotify('info', 'Curso removido.');
      await onReload();
    } catch (err) {
      onNotify('error', err.message);
    }
  }

  return (
    <>
      <div className="card">
        <div className="card-header">
          <h2>{editId ? 'Editar Curso' : 'Novo Curso'}</h2>
        </div>
        <form onSubmit={salvar}>
          <div className="form-grid">
            <div className="field">
              <label>Código</label>
              <input
                value={form.codigo}
                onChange={(e) => setForm({ ...form, codigo: e.target.value })}
                placeholder="ex: ESW"
                required
              />
            </div>
            <div className="field">
              <label>Nome do Curso</label>
              <input
                value={form.nome}
                onChange={(e) => setForm({ ...form, nome: e.target.value })}
                placeholder="ex: Engenharia de Software"
                required
              />
            </div>
            <div className="field">
              <label>Número de Créditos</label>
              <input
                type="number"
                min={1}
                value={form.numeroCreditos}
                onChange={(e) => setForm({ ...form, numeroCreditos: e.target.value })}
                required
              />
            </div>
          </div>
          <div className="form-actions">
            <button type="submit" className="btn btn-primary" disabled={salvando}>
              {salvando ? 'Salvando...' : editId ? 'Atualizar Curso' : 'Cadastrar Curso'}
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
          <h2>Cursos Cadastrados ({cursos.length})</h2>
        </div>
        {cursos.length === 0 ? (
          <div className="empty-state">Nenhum curso cadastrado.</div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Código</th>
                  <th>Nome</th>
                  <th>Créditos</th>
                  <th>Disciplinas Vinculadas</th>
                  <th>Ações</th>
                </tr>
              </thead>
              <tbody>
                {cursos.map((c) => (
                  <tr key={c.id}>
                    <td>
                      <span className="code-chip">{c.codigo}</span>
                    </td>
                    <td>
                      <strong>{c.nome}</strong>
                    </td>
                    <td>{c.numeroCreditos}</td>
                    <td>
                      {c.disciplinas?.length ? (
                        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 6 }}>
                          {c.disciplinas.map((d) => (
                            <span key={d.id} className="code-chip" title={`${d.nome} (${d.semestre})`}>
                              {d.codigo} <StatusBadge value={d.status} />
                            </span>
                          ))}
                        </div>
                      ) : (
                        <span style={{ color: '#64748b' }}>Nenhuma disciplina vinculada</span>
                      )}
                    </td>
                    <td>
                      <div className="actions-cell">
                        <button type="button" className="btn btn-outline btn-sm" onClick={() => iniciarEdicao(c)}>
                          Editar
                        </button>
                        <button type="button" className="btn btn-danger btn-sm" onClick={() => excluir(c)}>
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
