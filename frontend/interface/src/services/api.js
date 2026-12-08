const API_BASE = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

function getToken() {
  return localStorage.getItem('sm_token');
}

async function request(path, options = {}) {
  const token = getToken();
  const headers = {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...(options.headers || {}),
  };

  let response;
  try {
    response = await fetch(`${API_BASE}${path}`, {
      ...options,
      headers,
    });
  } catch {
    throw new Error('Não foi possível conectar ao servidor da API. Verifique se o Back-end está em execução.');
  }

  const text = await response.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = { message: text };
    }
  }

  if (!response.ok) {
    if (response.status === 401 && path !== '/auth/login') {
      localStorage.removeItem('sm_token');
      localStorage.removeItem('sm_user');
    }
    const err = new Error(data?.message || data?.error || `Erro HTTP ${response.status}`);
    err.status = response.status;
    err.fieldErrors = data?.fieldErrors || null;
    throw err;
  }

  return data;
}

export const authApi = {
  login: (login, senha) => request('/auth/login', { method: 'POST', body: JSON.stringify({ login, senha }) }),
  me: () => request('/auth/me'),
};

export const secretariaApi = {
  dashboard: () => request('/secretaria/dashboard'),

  listarCursos: () => request('/secretaria/cursos'),
  criarCurso: (payload) => request('/secretaria/cursos', { method: 'POST', body: JSON.stringify(payload) }),
  atualizarCurso: (id, payload) => request(`/secretaria/cursos/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  excluirCurso: (id) => request(`/secretaria/cursos/${id}`, { method: 'DELETE' }),

  listarDisciplinas: (semestre) =>
    request(`/secretaria/disciplinas${semestre ? `?semestre=${encodeURIComponent(semestre)}` : ''}`),
  criarDisciplina: (payload) => request('/secretaria/disciplinas', { method: 'POST', body: JSON.stringify(payload) }),
  atualizarDisciplina: (id, payload) =>
    request(`/secretaria/disciplinas/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  excluirDisciplina: (id) => request(`/secretaria/disciplinas/${id}`, { method: 'DELETE' }),

  listarProfessores: () => request('/secretaria/professores'),
  criarProfessor: (payload) => request('/secretaria/professores', { method: 'POST', body: JSON.stringify(payload) }),
  atualizarProfessor: (id, payload) =>
    request(`/secretaria/professores/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  excluirProfessor: (id) => request(`/secretaria/professores/${id}`, { method: 'DELETE' }),

  listarAlunos: () => request('/secretaria/alunos'),
  criarAluno: (payload) => request('/secretaria/alunos', { method: 'POST', body: JSON.stringify(payload) }),
  atualizarAluno: (id, payload) => request(`/secretaria/alunos/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  excluirAluno: (id) => request(`/secretaria/alunos/${id}`, { method: 'DELETE' }),

  listarCurriculos: () => request('/secretaria/curriculos'),
  criarCurriculo: (payload) => request('/secretaria/curriculos', { method: 'POST', body: JSON.stringify(payload) }),
  atualizarCurriculo: (id, payload) =>
    request(`/secretaria/curriculos/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  excluirCurriculo: (id) => request(`/secretaria/curriculos/${id}`, { method: 'DELETE' }),
  abrirPeriodo: (id) => request(`/secretaria/curriculos/${id}/abrir-periodo`, { method: 'POST' }),
  fecharPeriodo: (id) => request(`/secretaria/curriculos/${id}/fechar-periodo`, { method: 'POST' }),
  encerrarPeriodo: (id) => request(`/secretaria/curriculos/${id}/encerrar-periodo`, { method: 'POST' }),

  listarCobrancas: () => request('/secretaria/cobrancas'),
};

export const alunoApi = {
  resumo: () => request('/aluno/resumo'),
  disciplinas: () => request('/aluno/disciplinas'),
  matricular: (disciplinaId) =>
    request('/aluno/matriculas', { method: 'POST', body: JSON.stringify({ disciplinaId }) }),
  cancelarMatricula: (matriculaId) => request(`/aluno/matriculas/${matriculaId}`, { method: 'DELETE' }),
  cobrancas: () => request('/aluno/cobrancas'),
};

export const professorApi = {
  disciplinas: (semestre) =>
    request(`/professor/disciplinas${semestre ? `?semestre=${encodeURIComponent(semestre)}` : ''}`),
  alunosDaDisciplina: (disciplinaId) => request(`/professor/disciplinas/${disciplinaId}/alunos`),
};
