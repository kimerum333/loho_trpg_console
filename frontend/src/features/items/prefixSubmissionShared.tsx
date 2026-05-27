import type { PrefixEffectSubmission, PrefixSubmissionStatus } from '../../types';

const STATUS_TONE: Record<PrefixSubmissionStatus, string> = {
  SUBMITTED: 'pending',
  APPROVED: 'good',
  REJECTED: 'danger',
};

export function PrefixSubmissionStatusBadge({ status, statusName }: { status: PrefixSubmissionStatus; statusName: string }) {
  return <span className={`status-badge ${STATUS_TONE[status] ?? 'neutral'}`}>{statusName}</span>;
}

export function formatDateTime(value: string | null): string {
  if (!value) {
    return '-';
  }
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) {
    return value;
  }
  return date.toLocaleString('ko-KR', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  });
}

export function SubmissionSummary({ submission }: { submission: PrefixEffectSubmission }) {
  return (
    <dl className="prefix-summary-grid">
      <div>
        <dt>적용 대상</dt>
        <dd>{submission.applicableRaw || '-'}</dd>
      </div>
      <div>
        <dt>전용</dt>
        <dd>{submission.exclusiveRequirementRaw ?? '-'}</dd>
      </div>
      <div>
        <dt>중복</dt>
        <dd>{submission.repeatable ? '중복 가능' : '단일'}</dd>
      </div>
      <div>
        <dt>소지 제한</dt>
        <dd>{submission.uniquePossessionLimit ? '있음' : '-'}</dd>
      </div>
      {submission.applicableItemNames.length > 0 && (
        <div className="prefix-summary-wide">
          <dt>아이템명</dt>
          <dd>{submission.applicableItemNames.join(', ')}</dd>
        </div>
      )}
      <div className="prefix-summary-wide">
        <dt>신청자 · 신청일</dt>
        <dd>
          {submission.submittedByDisplayName} · {formatDateTime(submission.createdAt)}
        </dd>
      </div>
    </dl>
  );
}
