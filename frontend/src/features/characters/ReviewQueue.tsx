import { Check, X } from 'lucide-react';
import { Portrait } from '../../components/Portrait';
import type { CharacterProfile } from '../../types';
import { StatusBadge } from './StatusBadge';

type ReviewQueueProps = {
  busy: boolean;
  pendingCharacters: CharacterProfile[];
  reviewReasons: Record<string, string>;
  onApprove: (characterId: string) => void;
  onReject: (characterId: string) => void;
  onReasonChange: (characterId: string, reason: string) => void;
};

export function ReviewQueue({
  busy,
  pendingCharacters,
  reviewReasons,
  onApprove,
  onReject,
  onReasonChange,
}: ReviewQueueProps) {
  return (
    <section className="panel">
      <div className="panel-heading">
        <div>
          <h2>검토 대상</h2>
          <p>{pendingCharacters.length}건</p>
        </div>
      </div>

      {pendingCharacters.length === 0 ? (
        <div className="empty-state">승인 대기중인 프로필이 없습니다.</div>
      ) : (
        <div className="review-list">
          {pendingCharacters.map((character) => (
            <article className="review-item" key={character.id}>
              <Portrait src={character.thumbnailPortraitUrl} name={character.nickname} />
              <div className="review-body">
                <div className="character-title">
                  <h3>{character.nickname}</h3>
                  <StatusBadge status={character.status} />
                </div>
                <p className="review-summary">
                  {character.ownerDisplayName} · {character.race.name} · {character.characterClass.name} /{' '}
                  {character.subclass.name}
                </p>
                <p className="story-preview">{character.backstory}</p>
                <textarea
                  rows={3}
                  value={reviewReasons[character.id] ?? ''}
                  onChange={(event) => onReasonChange(character.id, event.target.value)}
                  placeholder="반려 사유"
                />
              </div>
              <div className="row-actions">
                <button
                  className="primary-button compact"
                  disabled={busy}
                  type="button"
                  onClick={() => onApprove(character.id)}
                >
                  <Check size={16} />
                  승인
                </button>
                <button
                  className="danger-button"
                  disabled={busy || !(reviewReasons[character.id] ?? '').trim()}
                  type="button"
                  onClick={() => onReject(character.id)}
                >
                  <X size={16} />
                  반려
                </button>
              </div>
            </article>
          ))}
        </div>
      )}
    </section>
  );
}
