import { useState } from 'react';
import { StatusBadge } from '../../components/StatusBadge';
import { secretariaApi } from '../../services/api';

const EMPTY = {
  nome: '',
  username: '',
  email: '',
  senha: '',
  registroAcademico: '',
  cursoId: '',
  departamento: '',
  titulacao: '',
  ativo: true,
};

export function PessoasTab({ tipo, pessoas, cursos, onReload, onNotify }) {
  const isAluno = tipo === 'ALUNO';
  const titulo = isAluno ? 'Aluno' : 'Professor';
  const tituloPlural = isAluno ? 'Alunos' : 'Professores';

  const [form, setForm] = useState(EMPTY);
  const [editId, setEditId] = useState(null);
  const [salvando, setSalvando] = useState(false);

  function iniciarEdicao(p) {
    setEditId(p.id);
    setForm({
      nome: p.nome || '',
      username: p.username || '',
      email: p.email || '',
      senha: '',
      registroAcademico: p.registroAcademico || '',
      cursoId: p.cursoId || '',
      departamento: p.departamento || '',
      titulacao: p.titulacao || '',
      ativo: p.ativo !== false,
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
        nome: form.nome,
        username: form.username,
        email: form.email,
        senha: form.senha || undefined,
        registroAcademico: form.registroAcademico,
        cursoId: isAluno ? form.cursoId : undefined,
        departamento: !isAluno ? form.departamento : undefined,
        titulacao: !isAluno ? form.titulacao : undefined,
        ativo: form.ativo,
      };
      if (editId) {
        if (isAluno) await secretariaApi.atualizarAluno(editId, payload);
        else await secretariaApi.atualizarProfessor(editId, payload);
        onNotify('success', `${titulo} atualizado com sucesso.`);
      } else {
        if (isAluno) await secretariaApi.criarAluno(payload);
        else await secretariaApi.criarProfessor(payload);
        onNotify('success', `${titulo} cadastrado com sucesso.`);
      }
      cancelar();
      await onReload();
    } catch (err) {
      onNotify('error', err.message);
    } finally {
      setSalvando(false);
    }
  }

  async function excluir(p) {
    if (!window.confirm(`Deseja excluir ${titulo.toLowerCase()} "${p.nome}"?`)) return;
    try {
      if (isAluno) await secretariaApi.excluirAluno(p.id);
      else await secretariaApi.excluirProfessor(p.id);
      onNotify('info', `${titulo} removido.`);
      await onReload();
    } catch (err) {
      onNotify('error', err.message);
    }
  }

  return (
    <>
      <div className="card">
        <div className="card-header">
          <h2>{editId ? `Editar ${titulo}` : `Novo ${titulo}`}</h2>
        </div>
        <form onSubmit={salvar}>
          <div className="form-grid">
            <div className="field">
              <label>Nome Completo</label>
              <input
                value={form.nome}
                onChange={(e) => setForm({ ...form, nome: e.target.value })}
                placeholder={`Nome do ${titulo.toLowerCase()}`}
                required
              />
            </div>
            <div className="field">
              <label>Username (Login)</label>
              <input
                value={form.username}
                onChange={(e) => setForm({ ...form, username: e.target.value })}
                placeholder={isAluno ? 'ex: aluno.joao' : 'ex: prof.ana'}
                required
              />
            </div>
            <div className="field">
              <label>E-mail</label>
              <input
                type="email"
                value={form.email}
                onChange={(e) => setForm({ ...form, email: e.target.value })}
                placeholder="email@pucminas.edu.br"
                required
              />
            </div>
            <div className="field">
              <label>{editId ? 'Nova Senha (opcional)' : 'Senha Inicial'}</label>
              <input
                type="password"
                value={form.senha}
                onChange={(e) => setForm({ ...form, senha: e.target.value })}
                placeholder={editId ? 'Deixe em branco para manter' : 'Mínimo 6 caracteres'}
                required={!editId}
              />
            </div>
            <div className="field">
              <label>{isAluno ? 'Registro Acadêmico (RA)' : 'Matrícula Funcional'}</label>
              <input
                value={form.registroAcademico}
                onChange={(e) => setForm({ ...form, registroAcademico: e.target.value })}
                placeholder={isAluno ? 'ex: RA-2026010' : 'ex: PROF-105'}
              />
            </div>

            {isAluno ? (
              <div className="field">
                <label>Curso</label>
                <select value={form.cursoId} onChange={(e) => setForm({ ...form, cursoId: e.target.value })}>
                  <option value="">Sem curso vinculado</option>
                  {cursos.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.codigo} — {c.nome}
                    </option>
                  ))}
                </select>
              </div>
            ) : (
              <>
                <div className="field">
                  <label>Departamento</label>
                  <input
                    value={form.departamento}
                    onChange={(e) => setForm({ ...form, departamento: e.target.value })}
                    placeholder="ex: Ciência da Computação"
                  />
                </div>
                <div className="field">
                  <label>Titulação</label>
                  <input
                    value={form.titulacao}
                    onChange={(e) => setForm({ ...form, titulacao: e.target.value })}
                    placeholder="ex: Doutor(a) / Mestre"
                  />
                </div>
              </>
            )}
          </div>

          <div className="form-actions">
            <button type="submit" className="btn btn-primary" disabled={salvando}>
              {salvando ? 'Salvando...' : editId ? `Atualizar ${titulo}` : `Cadastrar ${titulo}`}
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
          <h2>
            {tituloPlural} Cadastrados ({pessoas.length})
          </h2>
        </div>
        {pessoas.length === 0 ? (
          <div className="empty-state">Nenhum registro encontrado.</div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Registro</th>
                  <th>Nome</th>
                  <th>Login / E-mail</th>
                  <th>{isAluno ? 'Curso' : 'Departamento / Titulação'}</th>
                  <th>Status</th>
                  <th>Ações</th>
                </tr>
              </thead>
              <tbody>
                {pessoas.map((p) => (
                  <tr key={p.id}>
                    <td>
                      <span className="code-chip">{p.registroAcademico || '—'}</span>
                    </td>
                    <td>
                      <strong>{p.nome}</strong>
                    </td>
                    <td>
                      <div>{p.username}</div>
                      <small style={{ color: '#64748b' }}>{p.email}</small>
                    </td>
                    <td>
                      {isAluno ? (
                        p.cursoNome || '—'
                      ) : (
                        <>
                          <div>{p.departamento || '—'}</div>
                          <small style={{ color: '#64748b' }}>{p.titulacao || ''}</small>
                        </>
                      )}
                    </td>
                    <td>
                      <StatusBadge value={p.ativo ? 'ATIVA' : 'CANCELADA'} />
                    </td>
                    <td>
                      <div className="actions-cell">
                        <button type="button" className="btn btn-outline btn-sm" onClick={() => iniciarEdicao(p)}>
                          Editar
                        </button>
                        <button type="button" className="btn btn-danger btn-sm" onClick={() => excluir(p)}>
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
