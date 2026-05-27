import { AlertTriangle, Check, Plus, RotateCcw, X } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { api } from '../../api';
import type { CharacterClassGroup, PrefixEffectSubmission, Race, Subclass } from '../../types';
import { errorText } from '../../utils/errors';
import { PrefixEffectForm } from './PrefixEffectForm';
import { PrefixSubmissionStatusBadge, SubmissionSummary, formatDateTime } from './prefixSubmissionShared';
import { uniqueItemNames } from './itemOptions';
import {
  buildInitialPrefixForm,
  isPrefixFormValid,
  prefixFormFromSubmission,
  toPrefixPayload,
  type PrefixFormState,
} from './prefixEffectFormModel';

type PrefixEffectReviewPanelProps = {
  token: string;
  classGroups: CharacterClassGroup[];
  subclasses: Subclass[];
  races: Race[];
};

type EditorTarget = { kind: 'new' } | { kind: 'submission'; submission: PrefixEffectSubmission } | null;

export function PrefixEffectReviewPanel({ token, classGroups, subclasses, races }: PrefixEffectReviewPanelProps) {
  const [submissions, setSubmissions] = useState<PrefixEffectSubmission[]>([]);
  const [itemOptions, setItemOptions] = useState<string[]>([]);
  const [itemsLoading, setItemsLoading] = useState(true);
  const [selectedId, setSelectedId] = useState<string | null>(null);
  const [editor, setEditor] = useState<EditorTarget>(null);
  const [editorState, setEditorState] = useState<PrefixFormState>(() => buildInitialPrefixForm());
  const [rejectReason, setRejectReason] = useState('');
  const [busy, setBusy] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  const classNames = useMemo(
    () => classGroups.flatMap((group) => group.classes.map((characterClass) => characterClass.name)),
    [classGroups],
  );
  const subclassNames = useMemo(() => subclasses.map((subclass) => subclass.name), [subclasses]);
  const raceNames = useMemo(() => races.map((race) => race.name), [races]);

  const pending = submissions.filter((submission) => submission.status === 'SUBMITTED');
  const decided = submissions.filter((submission) => submission.status !== 'SUBMITTED');
  const selected = submissions.find((submission) => submission.id === selectedId) ?? null;

  useEffect(() => {
    void loadSubmissions();
    void loadItemOptions();
  }, [token]);

  async function loadItemOptions() {
    setItemsLoading(true);
    try {
      setItemOptions(uniqueItemNames(await api.items(token)));
    } catch {
      setItemOptions([]);
    } finally {
      setItemsLoading(false);
    }
  }

  async function loadSubmissions() {
    setLoading(true);
    setError(null);
    try {
      setSubmissions(await api.adminPrefixSubmissions(token));
    } catch (caught) {
      setError(errorText(caught));
    } finally {
      setLoading(false);
    }
  }

  function openSubmission(submission: PrefixEffectSubmission) {
    setSelectedId(submission.id);
    setRejectReason('');
    setError(null);
    if (submission.status === 'SUBMITTED') {
      setEditor({ kind: 'submission', submission });
      setEditorState(prefixFormFromSubmission(submission, classNames, subclassNames, raceNames));
    } else {
      setEditor(null);
    }
  }

  function startDirectAdd() {
    setSelectedId(null);
    setEditor({ kind: 'new' });
    setEditorState(buildInitialPrefixForm());
    setRejectReason('');
    setError(null);
  }

  function closeEditor() {
    setEditor(null);
    setSelectedId(null);
  }

  async function run(task: () => Promise<void>, successText: string) {
    setBusy(true);
    setError(null);
    setNotice(null);
    try {
      await task();
      setNotice(successText);
    } catch (caught) {
      setError(errorText(caught));
    } finally {
      setBusy(false);
    }
  }

  async function approve() {
    if (!editor || editor.kind !== 'submission') {
      return;
    }
    const submissionId = editor.submission.id;
    await run(async () => {
      await api.approvePrefixSubmission(token, submissionId, toPrefixPayload(editorState));
      await loadSubmissions();
      closeEditor();
    }, '신청을 승인하고 프리픽스드를 등록했습니다.');
  }

  async function reject() {
    if (!editor || editor.kind !== 'submission') {
      return;
    }
    const submissionId = editor.submission.id;
    await run(async () => {
      await api.rejectPrefixSubmission(token, submissionId, rejectReason);
      await loadSubmissions();
      closeEditor();
    }, '신청을 반려했습니다.');
  }

  async function createDirect() {
    await run(async () => {
      await api.createPrefixEffect(token, toPrefixPayload(editorState));
      closeEditor();
    }, '프리픽스드를 직접 등록했습니다.');
  }

  return (
    <section className="panel prefix-review-panel">
      <div className="panel-heading lookup-heading">
        <div>
          <h2>프리픽스드 검토</h2>
          <p>신청된 프리픽스드를 검토하고, 수정해 승인하거나 반려합니다. 직접 등록도 가능합니다.</p>
        </div>
        <div className="topbar-actions">
          <button className="ghost-button compact" disabled={loading} type="button" onClick={loadSubmissions}>
            <RotateCcw size={15} />
            새로고침
          </button>
          <button className="primary-button compact" disabled={busy} type="button" onClick={startDirectAdd}>
            <Plus size={16} />
            직접 추가
          </button>
        </div>
      </div>

      {notice && <div className="message-bar success">{notice}</div>}
      {error && (
        <div className="message-bar error">
          <AlertTriangle size={16} />
          {error}
        </div>
      )}

      <div className="prefix-review-layout">
        <aside className="prefix-review-queue" aria-label="신청 목록">
          <div className="lookup-index-summary">
            <strong>대기 {pending.length}건</strong>
            <span>전체 {submissions.length}건</span>
          </div>

          {loading ? (
            <div className="empty-state">신청 목록을 불러오는 중입니다.</div>
          ) : submissions.length === 0 ? (
            <div className="empty-state">신청된 프리픽스드가 없습니다.</div>
          ) : (
            <div className="prefix-queue-list">
              {pending.map((submission) => (
                <QueueItem
                  active={selectedId === submission.id}
                  key={submission.id}
                  submission={submission}
                  onClick={() => openSubmission(submission)}
                />
              ))}
              {decided.length > 0 && <div className="prefix-queue-divider">처리 완료</div>}
              {decided.map((submission) => (
                <QueueItem
                  active={selectedId === submission.id}
                  key={submission.id}
                  submission={submission}
                  onClick={() => openSubmission(submission)}
                />
              ))}
            </div>
          )}
        </aside>

        <div className="prefix-review-detail">
          {editor ? (
            <div className="prefix-editor">
              {editor.kind === 'submission' ? (
                <div className="prefix-editor-origin">
                  <span className="status-badge muted">신청자 {editor.submission.submittedByDisplayName}</span>
                  <span className="prefix-editor-origin-date">{formatDateTime(editor.submission.createdAt)}</span>
                </div>
              ) : (
                <div className="prefix-editor-origin">
                  <span className="status-badge muted">관리자 직접 등록</span>
                </div>
              )}

              <PrefixEffectForm
                classGroups={classGroups}
                disabled={busy}
                itemOptions={itemOptions}
                itemsLoading={itemsLoading}
                races={races}
                subclasses={subclasses}
                value={editorState}
                onChange={setEditorState}
              />

              {editor.kind === 'submission' ? (
                <div className="prefix-decision">
                  <label>
                    <span>반려 사유 (반려 시 필수)</span>
                    <input
                      disabled={busy}
                      placeholder="반려 사유를 입력합니다."
                      value={rejectReason}
                      onChange={(event) => setRejectReason(event.target.value)}
                    />
                  </label>
                  <div className="form-actions prefix-form-actions">
                    <button className="ghost-button" disabled={busy} type="button" onClick={closeEditor}>
                      취소
                    </button>
                    <button
                      className="danger-button"
                      disabled={busy || !rejectReason.trim()}
                      type="button"
                      onClick={reject}
                    >
                      <X size={16} />
                      반려
                    </button>
                    <button
                      className="primary-button"
                      disabled={busy || !isPrefixFormValid(editorState)}
                      type="button"
                      onClick={approve}
                    >
                      <Check size={16} />
                      수정 후 승인
                    </button>
                  </div>
                </div>
              ) : (
                <div className="form-actions prefix-form-actions">
                  <button className="ghost-button" disabled={busy} type="button" onClick={closeEditor}>
                    취소
                  </button>
                  <button
                    className="primary-button"
                    disabled={busy || !isPrefixFormValid(editorState)}
                    type="button"
                    onClick={createDirect}
                  >
                    <Plus size={16} />
                    등록
                  </button>
                </div>
              )}
            </div>
          ) : selected ? (
            <DecidedDetail submission={selected} />
          ) : (
            <div className="empty-state">왼쪽에서 검토할 신청을 선택하거나 직접 추가하세요.</div>
          )}
        </div>
      </div>
    </section>
  );
}

function QueueItem({
  submission,
  active,
  onClick,
}: {
  submission: PrefixEffectSubmission;
  active: boolean;
  onClick: () => void;
}) {
  return (
    <button className={`prefix-queue-item ${active ? 'active' : ''}`} type="button" onClick={onClick}>
      <span className="prefix-queue-title">
        <strong>{submission.name}</strong>
        <PrefixSubmissionStatusBadge status={submission.status} statusName={submission.statusName} />
      </span>
      <span className="prefix-queue-meta">
        MG {submission.magicGrade} · {submission.submittedByDisplayName}
      </span>
    </button>
  );
}

function DecidedDetail({ submission }: { submission: PrefixEffectSubmission }) {
  return (
    <div className="prefix-decided-detail">
      <div className="character-title">
        <h3>{submission.name}</h3>
        <span className="status-badge muted">MG {submission.magicGrade}</span>
        <PrefixSubmissionStatusBadge status={submission.status} statusName={submission.statusName} />
      </div>
      <SubmissionSummary submission={submission} />
      <p className="prefix-decided-effect">{submission.effect}</p>
      <dl className="prefix-summary-grid">
        <div>
          <dt>검토자</dt>
          <dd>{submission.reviewedByDisplayName ?? '-'}</dd>
        </div>
        <div>
          <dt>검토일</dt>
          <dd>{formatDateTime(submission.reviewedAt)}</dd>
        </div>
        {submission.decisionNote && (
          <div className="prefix-summary-wide">
            <dt>처리 메모</dt>
            <dd>{submission.decisionNote}</dd>
          </div>
        )}
      </dl>
    </div>
  );
}
