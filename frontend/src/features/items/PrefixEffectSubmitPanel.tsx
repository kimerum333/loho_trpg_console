import { AlertTriangle, Eraser, RotateCcw, Send } from 'lucide-react';
import { useEffect, useState } from 'react';
import { api } from '../../api';
import type { CharacterClassGroup, PrefixEffectSubmission, Race, Subclass } from '../../types';
import { errorText } from '../../utils/errors';
import { PrefixEffectForm } from './PrefixEffectForm';
import { PrefixSubmissionStatusBadge, SubmissionSummary } from './prefixSubmissionShared';
import { buildInitialPrefixForm, isPrefixFormValid, toPrefixPayload, type PrefixFormState } from './prefixEffectFormModel';
import { uniqueItemNames } from './itemOptions';

type PrefixEffectSubmitPanelProps = {
  token: string;
  classGroups: CharacterClassGroup[];
  subclasses: Subclass[];
  races: Race[];
};

export function PrefixEffectSubmitPanel({ token, classGroups, subclasses, races }: PrefixEffectSubmitPanelProps) {
  const [form, setForm] = useState<PrefixFormState>(() => buildInitialPrefixForm());
  const [submissions, setSubmissions] = useState<PrefixEffectSubmission[]>([]);
  const [itemOptions, setItemOptions] = useState<string[]>([]);
  const [itemsLoading, setItemsLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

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
      setSubmissions(await api.myPrefixSubmissions(token));
    } catch (caught) {
      setError(errorText(caught));
    } finally {
      setLoading(false);
    }
  }

  async function submit() {
    setBusy(true);
    setError(null);
    setNotice(null);
    try {
      await api.submitPrefixEffect(token, toPrefixPayload(form));
      setForm(buildInitialPrefixForm());
      setNotice('프리픽스드 신청을 접수했습니다. 관리자 검토 후 등록됩니다.');
      await loadSubmissions();
    } catch (caught) {
      setError(errorText(caught));
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className="panel prefix-submit-panel">
      <div className="panel-heading lookup-heading">
        <div>
          <h2>프리픽스드 신청</h2>
          <p>새 마법부여 효과를 제안합니다. 관리자가 검토·수정 후 등록합니다.</p>
        </div>
        <button className="ghost-button compact" disabled={busy} type="button" onClick={() => setForm(buildInitialPrefixForm())}>
          <Eraser size={15} />
          초기화
        </button>
      </div>

      {notice && <div className="message-bar success">{notice}</div>}
      {error && (
        <div className="message-bar error">
          <AlertTriangle size={16} />
          {error}
        </div>
      )}

      <PrefixEffectForm
        classGroups={classGroups}
        disabled={busy}
        itemOptions={itemOptions}
        itemsLoading={itemsLoading}
        races={races}
        subclasses={subclasses}
        value={form}
        onChange={setForm}
      />

      <div className="form-actions prefix-form-actions">
        <button className="primary-button" disabled={busy || !isPrefixFormValid(form)} type="button" onClick={submit}>
          <Send size={16} />
          신청하기
        </button>
      </div>

      <div className="prefix-history">
        <div className="panel-heading lookup-heading">
          <h2>내 신청 내역</h2>
          <button className="ghost-button compact" disabled={loading} type="button" onClick={loadSubmissions}>
            <RotateCcw size={15} />
            새로고침
          </button>
        </div>

        {loading ? (
          <div className="empty-state">신청 내역을 불러오는 중입니다.</div>
        ) : submissions.length === 0 ? (
          <div className="empty-state">아직 신청한 프리픽스드가 없습니다.</div>
        ) : (
          <div className="review-list">
            {submissions.map((submission) => (
              <div className="review-item prefix-review-item" key={submission.id}>
                <div className="review-body">
                  <div className="character-title">
                    <strong>{submission.name}</strong>
                    <span className="status-badge muted">MG {submission.magicGrade}</span>
                    <PrefixSubmissionStatusBadge status={submission.status} statusName={submission.statusName} />
                  </div>
                  <SubmissionSummary submission={submission} />
                  {submission.status === 'REJECTED' && submission.decisionNote && (
                    <p className="prefix-decision-note">반려 사유: {submission.decisionNote}</p>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </section>
  );
}
