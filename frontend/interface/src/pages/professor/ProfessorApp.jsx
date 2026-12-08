import { useEffect, useState } from 'react';
import { Layout } from '../../components/Layout';
import { StatusBadge, formatDateTime } from '../../components/StatusBadge';
import { professorApi } from '../../services/api';

export function ProfessorApp() {
  const [activeTab, setActiveTab] = useState('turmas');
  const [disciplinas, setDisciplinas] = useState([]);
  const [semestreFiltro, setSemestreFiltro] = useState('');
  const [selecionadaId, setSelecionadaId] = useState(null);
  const [turmaDetalhe, setTurmaDetalhe] = useState(null);
  const [carregando, setCarregando] = useState(true);
  const [carregandoAlunos, setCarregandoAlunos] = useState(false);
  const [erro, setErro] = useState('');

  async function carregarDisciplinas(sem = semestreFiltro) {
    setCarregando(true);
    setErro('');
    try {
      const lista = await professorApi.disciplinas(sem);
      setDisciplinas(lista);
      if (lista.length > 0 && !lista.some((d) => d.id === selecionadaId)) {
        selecionarDisciplina(lista[0].id);
      } else if (lista.length === 0) {
        setSelecionadaId(null);
        setTurmaDetalhe(null);
      }
    } catch (err) {
      setErro(err.message);
    } finally {
      setCarregando(false);
    }
  }

  async function selecionarDisciplina(disciplinaId) {
    setSelecionadaId(disciplinaId);
    setCarregandoAlunos(true);
    setErro('');
    try {
      const detalhe = await professorApi.alunosDaDisciplina(disciplinaId);
      setTurmaDetalhe(detalhe);
    } catch (err) {
      setErro(err.message);
    } finally {
      setCarregandoAlunos(false);
    }
  }

  useEffect(() => {
    carregarDisciplinas('');
  }, []);

  const navItems = [
    { id: 'turmas', label: 'Minhas Disciplinas e Alunos', count: disciplinas.length },
  ];

  const totalAlunos = disciplinas.reduce((acc, d) => acc + Number(d.quantidadeInscritos || 0), 0);

  return (
    <Layout navItems={navItems} activeTab={activeTab} onSelectTab={setActiveTab}>
      <div className="page-header">
        <div>
          <h1>Portal do Professor</h1>
          <p>Acompanhe as disciplinas que você leciona e consulte a lista de alunos matriculados.</p>
        </div>
        <button type="button" className="btn btn-outline" onClick={() => carregarDisciplinas()}>
          Atualizar Dados
        </button>
      </div>

      {erro && <div className="alert alert-error">{erro}</div>}

      <div className="kpi-grid">
        <div className="kpi-card">
          <div className="kpi-label">Disciplinas Lecionadas</div>
          <div className="kpi-value">{disciplinas.length}</div>
          <div className="kpi-sub">Vinculadas ao seu perfil</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label">Total de Alunos Inscritos</div>
          <div className="kpi-value">{totalAlunos}</div>
          <div className="kpi-sub">Somando todas as suas turmas</div>
        </div>
      </div>

      <div className="card">
        <div className="filter-bar">
          <input
            type="text"
            placeholder="Filtrar por semestre (ex: 2026/2)"
            value={semestreFiltro}
            onChange={(e) => setSemestreFiltro(e.target.value)}
          />
          <button type="button" className="btn btn-primary btn-sm" onClick={() => carregarDisciplinas(semestreFiltro)}>
            Filtrar
          </button>
          {semestreFiltro && (
            <button
              type="button"
              className="btn btn-outline btn-sm"
              onClick={() => {
                setSemestreFiltro('');
                carregarDisciplinas('');
              }}
            >
              Limpar
            </button>
          )}
        </div>

        {carregando ? (
          <div className="empty-state">Carregando suas disciplinas...</div>
        ) : disciplinas.length === 0 ? (
          <div className="empty-state">Nenhuma disciplina atribuída para o filtro selecionado.</div>
        ) : (
          <div className="split-grid">
            <div>
              <h3 style={{ marginTop: 0, marginBottom: 12 }}>Disciplinas</h3>
              <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
                {disciplinas.map((d) => {
                  const pct = Math.min(100, Math.round((d.quantidadeInscritos / d.capacidadeMaxima) * 100));
                  const active = d.id === selecionadaId;
                  return (
                    <button
                      key={d.id}
                      type="button"
                      onClick={() => selecionarDisciplina(d.id)}
                      style={{
                        textAlign: 'left',
                        padding: 14,
                        borderRadius: 10,
                        border: active ? '2px solid #2563eb' : '1px solid #e2e8f0',
                        background: active ? '#eff6ff' : '#fff',
                        cursor: 'pointer',
                      }}
                    >
                      <div style={{ display: 'flex', justifyContent: 'space-between', gap: 8, marginBottom: 4 }}>
                        <span className="code-chip">{d.codigo}</span>
                        <StatusBadge value={d.status} />
                      </div>
                      <strong style={{ display: 'block', fontSize: '0.95rem', color: '#0f172a' }}>{d.nome}</strong>
                      <div style={{ fontSize: '0.8rem', color: '#475569', marginTop: 4 }}>
                        {d.cursoNome} • Semestre {d.semestre}
                      </div>
                      <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.78rem', marginTop: 8 }}>
                        <StatusBadge value={d.tipo} />
                        <strong>
                          {d.quantidadeInscritos} / {d.capacidadeMaxima} alunos
                        </strong>
                      </div>
                      <div className="progress-track">
                        <div className={`progress-fill ${pct >= 100 ? 'full' : 'ok'}`} style={{ width: `${pct}%` }} />
                      </div>
                    </button>
                  );
                })}
              </div>
            </div>

            <div>
              {carregandoAlunos ? (
                <div className="empty-state">Carregando lista de alunos...</div>
              ) : turmaDetalhe ? (
                <>
                  <div className="card-header">
                    <div>
                      <h3>
                        {turmaDetalhe.disciplina.codigo} — {turmaDetalhe.disciplina.nome}
                      </h3>
                      <small style={{ color: '#475569' }}>
                        {turmaDetalhe.disciplina.cursoNome} • Semestre {turmaDetalhe.disciplina.semestre} •{' '}
                        {turmaDetalhe.alunos.length} aluno(s) listado(s)
                      </small>
                    </div>
                    <StatusBadge value={turmaDetalhe.disciplina.status} />
                  </div>

                  {turmaDetalhe.disciplina.status === 'CANCELADA' && (
                    <div className="alert alert-warning">
                      Esta disciplina foi cancelada por possuir menos de 3 alunos no encerramento do período.
                    </div>
                  )}

                  {turmaDetalhe.alunos.length === 0 ? (
                    <div className="empty-state">Ainda não há alunos matriculados nesta disciplina.</div>
                  ) : (
                    <div className="table-wrap">
                      <table>
                        <thead>
                          <tr>
                            <th>RA</th>
                            <th>Nome do Aluno</th>
                            <th>E-mail</th>
                            <th>Curso</th>
                            <th>Status</th>
                            <th>Data da Matrícula</th>
                          </tr>
                        </thead>
                        <tbody>
                          {turmaDetalhe.alunos.map((a) => (
                            <tr key={a.matriculaId}>
                              <td>
                                <span className="code-chip">{a.registroAcademico || '—'}</span>
                              </td>
                              <td>
                                <strong>{a.nome}</strong>
                              </td>
                              <td>{a.email}</td>
                              <td>{a.cursoNome}</td>
                              <td>
                                <StatusBadge value={a.statusMatricula} />
                              </td>
                              <td>{formatDateTime(a.dataMatricula)}</td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </>
              ) : (
                <div className="empty-state">Selecione uma disciplina à esquerda para ver os alunos matriculados.</div>
              )}
            </div>
          </div>
        )}
      </div>
    </Layout>
  );
}
