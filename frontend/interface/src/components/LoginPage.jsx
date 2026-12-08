import { useState } from 'react';
import { useAuth } from '../context/AuthContext';

const PERFIS_TESTE = [
  { label: 'Secretaria', login: 'secretaria', senha: 'secretaria123' },
  { label: 'Aluno', login: 'aluno.lucas', senha: 'aluno123' },
  { label: 'Professor', login: 'prof.claudia', senha: 'professor123' },
];

export function LoginPage() {
  const { login } = useAuth();
  const [loginInput, setLoginInput] = useState('');
  const [senha, setSenha] = useState('');
  const [erro, setErro] = useState('');
  const [enviando, setEnviando] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    setErro('');
    setEnviando(true);
    try {
      await login(loginInput, senha);
    } catch (err) {
      setErro(err.message || 'Falha ao autenticar.');
    } finally {
      setEnviando(false);
    }
  }

  function preencher(item) {
    setLoginInput(item.login);
    setSenha(item.senha);
    setErro('');
  }

  return (
    <div className="login-shell">
      <div className="login-card">
        <div className="login-brand">
          <div className="brand-mark">SM</div>
          <div>
            <h1>Sistema de Matrículas</h1>
            <p>Portal Universitário • Engenharia de Software (PUC Minas)</p>
          </div>
        </div>

        {erro && <div className="alert alert-error">{erro}</div>}

        <form onSubmit={handleSubmit}>
          <div className="field">
            <label htmlFor="login">Usuário ou E-mail</label>
            <input
              id="login"
              type="text"
              placeholder="ex: secretaria ou aluno.lucas"
              value={loginInput}
              onChange={(e) => setLoginInput(e.target.value)}
              required
              autoFocus
            />
          </div>

          <div className="field">
            <label htmlFor="senha">Senha</label>
            <input
              id="senha"
              type="password"
              placeholder="Digite sua senha"
              value={senha}
              onChange={(e) => setSenha(e.target.value)}
              required
            />
          </div>

          <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={enviando}>
            {enviando ? 'Autenticando...' : 'Entrar no Sistema'}
          </button>
        </form>

        <div className="quick-creds">
          <p className="quick-creds-title">Acesso rápido (Usuários do Seed)</p>
          <div className="quick-creds-grid">
            {PERFIS_TESTE.map((p) => (
              <button
                key={p.label}
                type="button"
                className="btn btn-outline btn-sm"
                onClick={() => preencher(p)}
              >
                {p.label}
              </button>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
