import { Edit3, Plus, RotateCcw, Send, Trash2 } from 'lucide-react';
import { Portrait } from '../../components/Portrait';
import type { CharacterProfile } from '../../types';
import { formatDate } from '../../utils/format';
import { buildCharacterTags } from './characterTags';
import { canEdit, canSubmit } from './characterRules';
import { StatusBadge } from './StatusBadge';

type CharacterListProps = {
  characters: CharacterProfile[];
  limit: number;
  used: number;
  busy: boolean;
  onCreate: () => void;
  onEdit: (character: CharacterProfile) => void;
  onSubmit: (characterId: string) => void;
  onRequestDeletion: (characterId: string) => void;
  onRestoreDeletion: (characterId: string) => void;
};

export function CharacterList({
  characters,
  limit,
  used,
  busy,
  onCreate,
  onEdit,
  onSubmit,
  onRequestDeletion,
  onRestoreDeletion,
}: CharacterListProps) {
  return (
    <section className="panel">
      <div className="panel-heading">
        <div>
          <h2>프로필 목록</h2>
          <p>
            기본 슬롯 {used}/{limit}
          </p>
        </div>
        <button className="primary-button compact" disabled={busy || used >= limit} type="button" onClick={onCreate}>
          <Plus size={16} />
          생성
        </button>
      </div>

      {characters.length === 0 ? (
        <div className="empty-state">등록된 캐릭터가 없습니다.</div>
      ) : (
        <div className="character-grid">
          {characters.map((character) => (
            <article className="character-row" key={character.id}>
              <Portrait src={character.thumbnailPortraitUrl} name={character.nickname} />
              <div className="character-main">
                <div className="character-title">
                  <h3>{character.nickname}</h3>
                  <StatusBadge status={character.status} />
                </div>
                <dl className="character-facts">
                  <div>
                    <dt>클래스</dt>
                    <dd>
                      {character.characterClass.name} / {character.subclass.name}
                    </dd>
                  </div>
                  <div>
                    <dt>종족</dt>
                    <dd>{character.race.name}</dd>
                  </div>
                  <div>
                    <dt>레벨</dt>
                    <dd>
                      Lv.{character.level} · CR {character.cr} · Epic {character.epicLevel}
                    </dd>
                  </div>
                  <div>
                    <dt>제출</dt>
                    <dd>{formatDate(character.submittedAt)}</dd>
                  </div>
                </dl>
                {character.rejectionReason && <p className="rejection-note">{character.rejectionReason}</p>}
                {character.deletionRequestedAt && (
                  <p className="rejection-note">삭제 요청: {formatDate(character.deletionRequestedAt)}</p>
                )}
                <div className="tag-line">
                  {buildCharacterTags(character).map((tag) => (
                    <span className="tag-chip" key={tag}>
                      [{tag}]
                    </span>
                  ))}
                </div>
              </div>
              <div className="row-actions">
                {canEdit(character) && (
                  <button className="ghost-button" disabled={busy} type="button" onClick={() => onEdit(character)}>
                    <Edit3 size={16} />
                    수정
                  </button>
                )}
                {canSubmit(character) && (
                  <button className="ghost-button" disabled={busy} type="button" onClick={() => onSubmit(character.id)}>
                    <Send size={16} />
                    제출
                  </button>
                )}
                {character.status === 'DELETE_PENDING' ? (
                  <button className="ghost-button" disabled={busy} type="button" onClick={() => onRestoreDeletion(character.id)}>
                    <RotateCcw size={16} />
                    복구
                  </button>
                ) : character.status !== 'ARCHIVED' && (
                  <button className="danger-button" disabled={busy} type="button" onClick={() => onRequestDeletion(character.id)}>
                    <Trash2 size={16} />
                    삭제
                  </button>
                )}
              </div>
            </article>
          ))}
        </div>
      )}
    </section>
  );
}
