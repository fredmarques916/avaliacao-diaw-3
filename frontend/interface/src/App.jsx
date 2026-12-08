import { LoginPage } from './components/LoginPage';
import { AuthProvider, useAuth } from './context/AuthContext';
import { AlunoApp } from './pages/aluno/AlunoApp';
import { ProfessorApp } from './pages/professor/ProfessorApp';
import { SecretariaApp } from './pages/secretaria/SecretariaApp';

function AuthenticatedRouter() {
  const { usuario, loading } = useAuth();

  if (loading) {
    return (
      <div className="login-shell">
        <div className="login-card" style={{ textAlign: 'center' }}>
          <p style={{ margin: 0 }}>Verificando sessão...</p>
        </div>
      </div>
    );
  }

  if (!usuario) {
    return <LoginPage />;
  }

  if (usuario.perfil === 'SECRETARIA') {
    return <SecretariaApp />;
  }
  if (usuario.perfil === 'PROFESSOR') {
    return <ProfessorApp />;
  }
  return <AlunoApp />;
}

export default function App() {
  return (
    <AuthProvider>
      <AuthenticatedRouter />
    </AuthProvider>
  );
}
