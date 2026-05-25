import type { CharacterStatus } from '../../types';

const statusMeta: Record<CharacterStatus, { label: string; tone: string }> = {
  PROFILE_DRAFT: { label: '작성중', tone: 'neutral' },
  PROFILE_SUBMITTED: { label: '승인 대기', tone: 'pending' },
  PROFILE_REJECTED: { label: '반려', tone: 'danger' },
  SHEET_DRAFT: { label: '시트 작성중', tone: 'good' },
  DELETE_PENDING: { label: '삭제 대기', tone: 'danger' },
  ARCHIVED: { label: '아카이브', tone: 'muted' },
};

export function StatusBadge({ status }: { status: CharacterStatus }) {
  const meta = statusMeta[status];
  return <span className={`status-badge ${meta.tone}`}>{meta.label}</span>;
}
