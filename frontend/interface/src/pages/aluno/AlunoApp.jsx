import { useEffect, useState } from 'react';
import { Layout } from '../../components/Layout';
import { StatusBadge, formatCurrency, formatDateTime } from '../../components/StatusBadge';
import { alunoApi } from '../../services/api';

export function AlunoApp() {
  const [activeTab, setActiveTab] = useState('oferta');
  const [resumo, setResumo] = useState(null);
  const [disciplinas, setDisciplinas] = useState([]);
  const [cobrancas, setCobrancas] = useState([]);
  const [busca, setBusca] = useState('');
  const [filtroTipo, setFiltroTipo] = useState('');
  const [carregando, setCarregando] = useState(true);
  const [processandoId, setProcessandoId] = useState(null);
  const [feedback, setFeedback] = useState(null);

  async function carregarTudo() {
    setCarregando(true);
    try {
      const [r, d, c] = await Promise.all([
        alunoApi.resumo(),
        alunoApi.disciplinas(),
        alunoApi.cobrancas(),
      ]);
      setResumo(r);
      setDisciplinas(d);
      setCobrancas(c);
    } catch (err) {
      setFeedback({ type: 'error', text: err.message });
    } finally {
      setCarregando(false);
    }
  }

  useEffect(() => {
    carregarTudo();
  }, []);

  async function handleMatricular(disciplina) {
    setFeedback(null);
    setProcessandoId(disciplina.id);
    try {
      await alunoApi.matricular(disciplina.id);
      setFeedback({
        type: 'success',
        text: `Matrícula efetivada em ${disciplina.codigo} - ${disciplina.nome}. O Sistema de Cobranças foi notificado automaticamente.`,
      });
      await carregarTudo();
    } catch (err) {
      setFeedback({ type: 'error', text: err.message });
    } finally {
      setProcessandoId(null);
    }
  }

  async function handleCancelar(matricula) {
    setFeedback(null);
    setProcessandoId(matricula.id);
    try {
      await alunoApi.cancelarMatricula(matricula.id);
      setFeedback({
        type: 'info',
        text: `Matrícula em ${matricula.codigoDisciplina} cancelada. A cobrança semestral foi recalculada e notificada.`,
      });
      await carregarTudo();
    } catch (err) {
      setFeedback({ type: 'error', text: err.message });
    } finally {
      setProcessandoId(null);
    }
  }

  const periodoAberto = Boolean(resumo?.periodoMatriculasAberto);
  const obrigCount = Number(resumo?.obrigatoriasMatriculadas || 0);
  const obrigMax = Number(resumo?.limiteObrigatorias || 4);
  const optCount = Number(resumo?.optativasMatriculadas || 0);
  const optMax = Number(resumo?.limiteOptativas || 2);

  const disciplinasFiltradas = disciplinas.filter((d) => {
    const termo = busca.trim().toLowerCase();
    const matchTexto =
      !termo ||
      d.nome.toLowerCase().includes(termo) ||
      d.codigo.toLowerCase().includes(termo) ||
      d.professorNome.toLowerCase().includes(termo) ||
      d.cursoNome.toLowerCase().includes(termo);
    const matchTipo = !filtroTipo || d.tipo === filtroTipo;
    return matchTexto && matchTipo;
  });

  const navItems = [
    { id: 'oferta', label: 'Disciplinas Disponíveis', count: disciplinas.length },
    { id: 'minhas', label: 'Minhas Matrículas', count: resumo?.matriculasAtivas?.length ?? 0 },
    { id: 'cobrancas', label: 'Notificações de Cobrança', count: cobrancas.length },
  ];

  function motivoBloqueio(d) {
    if (d.matriculado) return 'Já matriculado';
    if (!periodoAberto) return 'Período fechado';
    if (d.status === 'CANCELADA') return 'Turma cancelada';
    if (d.status === 'ENCERRADA' || d.quantidadeInscritos >= d.capacidadeMaxima) return 'Turma lotada (60/60)';
    if (d.tipo === 'OBRIGATORIA' && obrigCount >= obrigMax) return `Limite de ${obrigMax} obrigatórias atingido`;
    if (d.tipo === 'OPTATIVA' && optCount >= optMax) return `Limite de ${optMax} optativas atingido`;
    return null;
  }

  return (
    <Layout navItems={navItems} activeTab={activeTab} onSelectTab={setActiveTab}>
      <div className="page-header">
        <div>
          <h1>Portal do Aluno</h1>
          <p>
            Semestre letivo ativo: <strong>{resumo?.semestreAtual || '—'}</strong> • Realize ou cancele suas
            matrículas respeitando os limites acadêmicos.
          </p>
        </div>
        <button type="button" className="btn btn-outline" onClick={carregarTudo}>
          Atualizar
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

      {resumo && (
        <>
          <div className={`alert ${periodoAberto ? 'alert-success' : 'alert-warning'}`}>
            <div>
              <strong>Período de Matrículas ({resumo.semestreAtual}):</strong>{' '}
              {periodoAberto
                ? 'ABERTO — Você pode incluir ou cancelar disciplinas.'
                : 'FECHADO/ENCERRADO — Alterações de matrícula não são permitidas no momento.'}
            </div>
            <StatusBadge value={resumo.statusPeriodo} />
          </div>

          <div className="kpi-grid">
            <div className="kpi-card">
              <div className="kpi-label">Obrigatórias (1ª Opção)</div>
              <div className="kpi-value">
                {obrigCount} / {obrigMax}
              </div>
              <div className="progress-track">
                <div
                  className={`progress-fill ${obrigCount >= obrigMax ? 'full' : 'ok'}`}
                  style={{ width: `${Math.min(100, (obrigCount / obrigMax) * 100)}%` }}
                />
              </div>
            </div>

            <div className="kpi-card">
              <div className="kpi-label">Optativas (Alternativas)</div>
              <div className="kpi-value">
                {optCount} / {optMax}
              </div>
              <div className="progress-track">
                <div
                  className={`progress-fill ${optCount >= optMax ? 'full' : 'ok'}`}
                  style={{ width: `${Math.min(100, (optCount / optMax) * 100)}%` }}
                />
              </div>
            </div>

            <div className="kpi-card">
              <div className="kpi-label">Total Semestral Estimado</div>
              <div className="kpi-value">{formatCurrency(resumo.valorTotalSemestre)}</div>
              <div className="kpi-sub">Enviado ao Sistema de Cobranças</div>
            </div>
          </div>
        </>
      )}

      {carregando ? (
        <div className="card empty-state">Carregando dados acadêmicos...</div>
      ) : activeTab === 'oferta' ? (
        <div className="card">
          <div className="card-header">
            <h2>Disciplinas Ofertadas no Semestre {resumo?.semestreAtual}</h2>
          </div>

          <div className="filter-bar">
            <input
              type="text"
              placeholder="Buscar por código, disciplina, curso ou professor..."
              value={busca}
              onChange={(e) => setBusca(e.target.value)}
              style={{ flex: 1, minWidth: 240 }}
            />
            <select value={filtroTipo} onChange={(e) => setFiltroTipo(e.target.value)}>
              <option value="">Todos os tipos</option>
              <option value="OBRIGATORIA">Obrigatórias (máx. 4)</option>
              <option value="OPTATIVA">Optativas (máx. 2)</option>
            </select>
          </div>

          {disciplinasFiltradas.length === 0 ? (
            <div className="empty-state">Nenhuma disciplina encontrada para o filtro aplicado.</div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Código</th>
                    <th>Disciplina</th>
                    <th>Curso / Professor</th>
                    <th>Tipo</th>
                    <th>Vagas</th>
                    <th>Valor</th>
                    <th>Status</th>
                    <th>Ação</th>
                  </tr>
                </thead>
                <tbody>
                  {disciplinasFiltradas.map((d) => {
                    const bloqueio = motivoBloqueio(d);
                    return (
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
                        <td>
                          <StatusBadge value={d.tipo} />
                        </td>
                        <td>
                          <strong>
                            {d.quantidadeInscritos} / {d.capacidadeMaxima}
                          </strong>
                          <div style={{ fontSize: '0.75rem', color: '#64748b' }}>{d.vagasRestantes} livre(s)</div>
                        </td>
                        <td>{formatCurrency(d.valor)}</td>
                        <td>
                          <StatusBadge value={d.status} />
                        </td>
                        <td>
                          {d.matriculado ? (
                            <span className="badge badge-success">Matriculado</span>
                          ) : (
                            <button
                              type="button"
                              className="btn btn-primary btn-sm"
                              disabled={Boolean(bloqueio) || processandoId === d.id}
                              title={bloqueio || 'Confirmar matrícula'}
                              onClick={() => handleMatricular(d)}
                            >
                              {processandoId === d.id ? 'Salvando...' : bloqueio || 'Matricular'}
                            </button>
                          )}
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}
        </div>
      ) : activeTab === 'minhas' ? (
        <div className="card">
          <div className="card-header">
            <h2>Minhas Matrículas ({resumo?.semestreAtual})</h2>
          </div>

          {!resumo?.historicoMatriculas?.length ? (
            <div className="empty-state">Você ainda não realizou nenhuma matrícula neste semestre.</div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Disciplina</th>
                    <th>Professor</th>
                    <th>Tipo</th>
                    <th>Valor</th>
                    <th>Status Turma</th>
                    <th>Status Matrícula</th>
                    <th>Data</th>
                    <th>Ação</th>
                  </tr>
                </thead>
                <tbody>
                  {resumo.historicoMatriculas.map((m) => (
                    <tr key={m.id}>
                      <td>
                        <span className="code-chip">{m.codigoDisciplina}</span> <strong>{m.nomeDisciplina}</strong>
                        <div style={{ fontSize: '0.78rem', color: '#64748b' }}>{m.cursoNome}</div>
                      </td>
                      <td>{m.professorNome}</td>
                      <td>
                        <StatusBadge value={m.tipoDisciplina} />
                      </td>
                      <td>{formatCurrency(m.valor)}</td>
                      <td>
                        <StatusBadge value={m.statusDisciplina} />
                      </td>
                      <td>
                        <StatusBadge value={m.statusMatricula} />
                      </td>
                      <td>{formatDateTime(m.dataMatricula)}</td>
                      <td>
                        {m.statusMatricula === 'ATIVA' ? (
                          <button
                            type="button"
                            className="btn btn-danger btn-sm"
                            disabled={!periodoAberto || processandoId === m.id}
                            title={!periodoAberto ? 'Período de matrículas fechado' : 'Cancelar matrícula'}
                            onClick={() => handleCancelar(m)}
                          >
                            {processandoId === m.id ? 'Cancelando...' : 'Cancelar'}
                          </button>
                        ) : (
                          <span style={{ color: '#64748b', fontSize: '0.8rem' }}>—</span>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      ) : (
        <div className="card">
          <div className="card-header">
            <h2>Histórico de Notificações ao Sistema de Cobranças</h2>
          </div>

          {cobrancas.length === 0 ? (
            <div className="empty-state">Nenhuma notificação de cobrança registrada até o momento.</div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Data/Hora</th>
                    <th>Semestre</th>
                    <th>Evento</th>
                    <th>Disciplinas Cobradas</th>
                    <th>Valor Total</th>
                    <th>Status</th>
                  </tr>
                </thead>
                <tbody>
                  {cobrancas.map((c) => (
                    <tr key={c.id}>
                      <td>{formatDateTime(c.dataHora)}</td>
                      <td>{c.semestre}</td>
                      <td>
                        <strong>{c.tipoEvento}</strong>
                        <div style={{ fontSize: '0.78rem', color: '#64748b' }}>{c.mensagem}</div>
                      </td>
                      <td>
                        {c.disciplinas?.length ? (
                          c.disciplinas.map((item) => (
                            <div key={item.disciplinaId} style={{ fontSize: '0.82rem' }}>
                              <span className="code-chip">{item.codigoDisciplina}</span> {item.nomeDisciplina} (
                              {formatCurrency(item.valor)})
                            </div>
                          ))
                        ) : (
                          <span style={{ color: '#64748b' }}>Nenhuma disciplina ativa</span>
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
