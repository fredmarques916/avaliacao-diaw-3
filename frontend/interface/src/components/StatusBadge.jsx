export function formatCurrency(value) {
  const num = Number(value || 0);
  return num.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
}

export function formatDateTime(iso) {
  if (!iso) return '—';
  const date = new Date(iso);
  if (Number.isNaN(date.getTime())) return iso;
  return date.toLocaleString('pt-BR', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

const BADGE_STYLES = {
  ABERTA: 'badge-info',
  ABERTO: 'badge-success',
  ATIVA: 'badge-success',
  ENVIADA: 'badge-info',
  ATUALIZADA: 'badge-warning',
  FECHADO: 'badge-warning',
  ENCERRADA: 'badge-warning',
  ENCERRADO: 'badge-neutral',
  CANCELADA: 'badge-danger',
  CANCELADA_TURMA: 'badge-danger',
  OBRIGATORIA: 'badge-primary',
  OPTATIVA: 'badge-accent',
  SECRETARIA: 'badge-primary',
  PROFESSOR: 'badge-accent',
  ALUNO: 'badge-info',
};

const LABELS = {
  ABERTA: 'Aberta',
  ABERTO: 'Aberto',
  ATIVA: 'Ativa',
  FECHADO: 'Fechado',
  ENCERRADA: 'Encerrada (Lotada)',
  ENCERRADO: 'Encerrado',
  CANCELADA: 'Cancelada',
  CANCELADA_TURMA: 'Cancelada (Turma)',
  OBRIGATORIA: 'Obrigatória',
  OPTATIVA: 'Optativa',
  ENVIADA: 'Enviada',
  ATUALIZADA: 'Atualizada',
  SECRETARIA: 'Secretaria',
  PROFESSOR: 'Professor',
  ALUNO: 'Aluno',
};

export function StatusBadge({ value }) {
  const key = String(value || '').toUpperCase();
  return <span className={`badge ${BADGE_STYLES[key] || 'badge-neutral'}`}>{LABELS[key] || value || '—'}</span>;
}
