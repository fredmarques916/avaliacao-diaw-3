import { useEffect, useState } from 'react';
import { Layout } from '../../components/Layout';
import { StatusBadge, formatCurrency, formatDateTime } from '../../components/StatusBadge';
import { secretariaApi } from '../../services/api';
import { CurriculosTab } from './CurriculosTab';
import { CursosTab } from './CursosTab';
import { DisciplinasTab } from './DisciplinasTab';
import { PessoasTab } from './PessoasTab';

export function SecretariaApp() {
  const [activeTab, setActiveTab] = useState('dashboard');
  const [dashboard, setDashboard] = useState(null);
  const [cursos, setCursos] = useState([]);
  const [disciplinas, setDisciplinas] = useState([]);
  const [professores, setProfessores] = useState([]);
  const [alunos, setAlunos] = useState([]);
  const [curriculos, setCurriculos] = useState([]);
  const [cobrancas, setCobrancas] = useState([]);
  const [encerramentoResultado, setEncerramentoResultado] = useState(null);
  const [carregando, setCarregando] = useState(true);
  const [feedback, setFeedback] = useState(null);

  function notify(type, text) {
    setFeedback({ type, text });
  }

  async function carregarTudo() {
    setCarregando(true);
    try {
      const [dash, cs, ds, ps, al, currs, cobs] = await Promise.all([
        secretariaApi.dashboard(),
        secretariaApi.listarCursos(),
        secretariaApi.listarDisciplinas(),
        secretariaApi.listarProfessores(),
        secretariaApi.listarAlunos(),
        secretariaApi.listarCurriculos(),
        secretariaApi.listarCobrancas(),
      ]);
      setDashboard(dash);
      setCursos(cs);
      setDisciplinas(ds);
      setProfessores(ps);
      setAlunos(al);
      setCurriculos(currs);
      setCobrancas(cobs);
    } catch (err) {
      notify('error', err.message);
    } finally {
      setCarregando(false);
    }
  }

  useEffect(() => {
    carregarTudo();
  }, []);

  async function acaoRapidaPeriodo(tipo) {
    const ativo = dashboard?.curriculoAtivo;
    if (!ativo) return;
    if (tipo === 'encerrar') {
      const ok = window.confirm(
        `Confirma o ENCERRAMENTO do período de matrículas ${ativo.semestre}?\n` +
          `Disciplinas com menos de 3 alunos serão CANCELADAS e com 3+ permanecerão ATIVAS.`
      );
      if (!ok) return;
    }
    try {
      if (tipo === 'abrir') {
        await secretariaApi.abrirPeriodo(ativo.id);
        notify('success', `Período de matrículas ${ativo.semestre} aberto!`);
      } else if (tipo === 'fechar') {
        await secretariaApi.fecharPeriodo(ativo.id);
        notify('warning', `Período de matrículas ${ativo.semestre} fechado.`);
      } else {
        const res = await secretariaApi.encerrarPeriodo(ativo.id);
        setEncerramentoResultado(res);
        notify(
          'info',
          `Período ${res.semestre} encerrado: ${res.totalAtivas} disciplina(s) ATIVA(s) e ${res.totalCanceladas} CANCELADA(s).`
        );
      }
      await carregarTudo();
    } catch (err) {
      notify('error', err.message);
    }
  }

  const navItems = [
    { id: 'dashboard', label: 'Painel Geral' },
    { id: 'curriculos', label: 'Currículo & Período', count: curriculos.length },
    { id: 'cursos', label: 'Cursos', count: cursos.length },
    { id: 'disciplinas', label: 'Disciplinas', count: disciplinas.length },
    { id: 'professores', label: 'Professores', count: professores.length },
    { id: 'alunos', label: 'Alunos', count: alunos.length },
    { id: 'cobrancas', label: 'Auditoria Cobranças', count: cobrancas.length },
  ];

  const ativo = dashboard?.curriculoAtivo;

  return (
    <Layout navItems={navItems} activeTab={activeTab} onSelectTab={setActiveTab}>
      <div className="page-header">
        <div>
          <h1>Secretaria Acadêmica</h1>
          <p>Gerencie cursos, disciplinas, professores, alunos, currículo semestral e o período de matrículas.</p>
        </div>
        <button type="button" className="btn btn-outline" onClick={carregarTudo}>
          Atualizar Dados
        </button>
      </div>

      {feedback && (
        <div className={`alert alert-${feedback.type}`}>
          <span>{feedback.text}</span>
          <button type="button" className="btn btn-outline btn-sm" onClick={() => setFeedback(null)}>
            Fechar
          </button>
        </div>
      )}

      {encerramentoResultado && (
        <div className="card" style={{ borderColor: '#2563eb' }}>
          <div className="card-header">
            <div>
              <h2>Relatório de Encerramento — Semestre {encerramentoResultado.semestre}</h2>
              <small style={{ color: '#475569' }}>
                Avaliadas: {encerramentoResultado.totalDisciplinasAvaliadas} • Ativas (&ge; 3):{' '}
                <strong>{encerramentoResultado.totalAtivas}</strong> • Canceladas (&lt; 3):{' '}
                <strong>{encerramentoResultado.totalCanceladas}</strong>
              </small>
            </div>
            <button
              type="button"
              className="btn btn-outline btn-sm"
              onClick={() => setEncerramentoResultado(null)}
            >
              Ocultar Relatório
            </button>
          </div>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Código</th>
                  <th>Disciplina</th>
                  <th>Inscritos</th>
                  <th>Status Anterior</th>
                  <th>Status Final</th>
                </tr>
              </thead>
              <tbody>
                {encerramentoResultado.resultados.map((r) => (
                  <tr key={r.disciplinaId}>
                    <td>
                      <span className="code-chip">{r.codigo}</span>
                    </td>
                    <td>
                      <strong>{r.nome}</strong>
                    </td>
                    <td>{r.totalInscritos} aluno(s)</td>
                    <td>
                      <StatusBadge value={r.statusAnterior} />
                    </td>
                    <td>
                      <StatusBadge value={r.statusFinal} />
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {carregando && !dashboard ? (
        <div className="card empty-state">Carregando módulo da Secretaria...</div>
      ) : activeTab === 'dashboard' ? (
        <>
          <div className="kpi-grid">
            <div className="kpi-card">
              <div className="kpi-label">Cursos</div>
              <div className="kpi-value">{dashboard?.totalCursos ?? 0}</div>
            </div>
            <div className="kpi-card">
              <div className="kpi-label">Disciplinas</div>
              <div className="kpi-value">{dashboard?.totalDisciplinas ?? 0}</div>
            </div>
            <div className="kpi-card">
              <div className="kpi-label">Professores</div>
              <div className="kpi-value">{dashboard?.totalProfessores ?? 0}</div>
            </div>
            <div className="kpi-card">
              <div className="kpi-label">Alunos</div>
              <div className="kpi-value">{dashboard?.totalAlunos ?? 0}</div>
            </div>
            <div className="kpi-card">
              <div className="kpi-label">Matrículas Ativas</div>
              <div className="kpi-value">{dashboard?.totalMatriculasAtivas ?? 0}</div>
            </div>
            <div className="kpi-card">
              <div className="kpi-label">Notificações Cobrança</div>
              <div className="kpi-value">{dashboard?.totalNotificacoesCobranca ?? 0}</div>
            </div>
          </div>

          {ativo && (
            <div className="card">
              <div className="card-header">
                <div>
                  <h2>Período de Matrículas Atual — {ativo.semestre}</h2>
                  <small style={{ color: '#475569' }}>{ativo.descricao}</small>
                </div>
                <StatusBadge value={ativo.statusPeriodo} />
              </div>

              <div className="form-actions" style={{ marginBottom: 18 }}>
                <button
                  type="button"
                  className="btn btn-success"
                  disabled={ativo.periodoMatriculasAberto}
                  onClick={() => acaoRapidaPeriodo('abrir')}
                >
                  Abrir Período de Matrículas
                </button>
                <button
                  type="button"
                  className="btn btn-warning"
                  disabled={!ativo.periodoMatriculasAberto}
                  onClick={() => acaoRapidaPeriodo('fechar')}
                >
                  Fechar Período Temporariamente
                </button>
                <button
                  type="button"
                  className="btn btn-danger"
                  onClick={() => acaoRapidaPeriodo('encerrar')}
                >
                  Encerrar Período (Processar Turmas &lt; 3 / &ge; 3)
                </button>
              </div>

              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>Código</th>
                      <th>Disciplina</th>
                      <th>Tipo</th>
                      <th>Professor</th>
                      <th>Inscritos / Capacidade</th>
                      <th>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {(ativo.disciplinas || []).map((d) => (
                      <tr key={d.id}>
                        <td>
                          <span className="code-chip">{d.codigo}</span>
                        </td>
                        <td>
                          <strong>{d.nome}</strong>
                        </td>
                        <td>
                          <StatusBadge value={d.tipo} />
                        </td>
                        <td>{d.professorNome}</td>
                        <td>
                          <strong>
                            {d.quantidadeInscritos} / {d.capacidadeMaxima}
                          </strong>
                          {d.quantidadeInscritos < 3 && (
                            <span style={{ color: '#b91c1c', fontSize: '0.76rem', marginLeft: 8 }}>
                              (abaixo do mínimo de 3)
                            </span>
                          )}
                        </td>
                        <td>
                          <StatusBadge value={d.status} />
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          )}
        </>
      ) : activeTab === 'cursos' ? (
        <CursosTab cursos={cursos} onReload={carregarTudo} onNotify={notify} />
      ) : activeTab === 'disciplinas' ? (
        <DisciplinasTab
          disciplinas={disciplinas}
          cursos={cursos}
          professores={professores}
          semestrePadrao={ativo?.semestre}
          onReload={carregarTudo}
          onNotify={notify}
        />
      ) : activeTab === 'professores' ? (
        <PessoasTab
          key="PROFESSOR"
          tipo="PROFESSOR"
          pessoas={professores}
          cursos={cursos}
          onReload={carregarTudo}
          onNotify={notify}
        />
      ) : activeTab === 'alunos' ? (
        <PessoasTab
          key="ALUNO"
          tipo="ALUNO"
          pessoas={alunos}
          cursos={cursos}
          onReload={carregarTudo}
          onNotify={notify}
        />
      ) : activeTab === 'curriculos' ? (
        <CurriculosTab
          curriculos={curriculos}
          onReload={carregarTudo}
          onNotify={notify}
          onEncerramentoResultado={setEncerramentoResultado}
        />
      ) : (
        <div className="card">
          <div className="card-header">
            <h2>Auditoria — Notificações Enviadas ao Sistema de Cobranças ({cobrancas.length})</h2>
          </div>
          {cobrancas.length === 0 ? (
            <div className="empty-state">Nenhuma notificação de cobrança registrada.</div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Data/Hora</th>
                    <th>Aluno</th>
                    <th>Semestre</th>
                    <th>Evento</th>
                    <th>Disciplinas</th>
                    <th>Valor Total</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {cobrancas.map((c) => (
                    <tr key={c.id}>
                      <td>{formatDateTime(c.dataHora)}</td>
                      <td>
                        <strong>{c.alunoNome}</strong>
                        <div style={{ fontSize: '0.78rem', color: '#64748b' }}>{c.alunoEmail}</div>
                      </td>
                      <td>{c.semestre}</td>
                      <td>
                        <strong>{c.tipoEvento}</strong>
                        <div style={{ fontSize: '0.78rem', color: '#64748b' }}>{c.mensagem}</div>
                      </td>
                      <td>
                        {c.disciplinas?.length ? (
                          c.disciplinas.map((item) => (
                            <div key={item.disciplinaId} style={{ fontSize: '0.8rem' }}>
                              <span className="code-chip">{item.codigoDisciplina}</span> {item.nomeDisciplina}
                            </div>
                          ))
                        ) : (
                          <span style={{ color: '#64748b' }}>Sem disciplinas ativas</span>
                        )}
                      </td>
                      <td>
                        <strong>{formatCurrency(c.valorTotal)}</strong>
                      </td>
                      <td>
                        <StatusBadge value={c.statusCobranca} />
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}
    </Layout>
  );
}
