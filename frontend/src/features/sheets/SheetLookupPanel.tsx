import { BookOpen, PackageSearch, ScrollText, Sparkles } from 'lucide-react';
import { Portrait } from '../../components/Portrait';
import type { CharacterProfile } from '../../types';
import { buildCharacterTags } from '../characters/characterTags';
import { StatusBadge } from '../characters/StatusBadge';

type SheetLookupPanelProps = {
  characters: CharacterProfile[];
  onOpenItems: () => void;
  onOpenPrefixes: () => void;
  onOpenTalents: () => void;
};

export function SheetLookupPanel({ characters, onOpenItems, onOpenPrefixes, onOpenTalents }: SheetLookupPanelProps) {
  const sheetCandidates = characters.filter((character) => character.status === 'SHEET_DRAFT');

  return (
    <section className="panel sheet-lookup-panel">
      <div className="panel-heading">
        <div>
          <h2>시트 자료실</h2>
          <p>승인된 프로필을 기준으로 시트 작성에 필요한 자료를 모아봅니다.</p>
        </div>
      </div>

      <div className="sheet-lookup-body">
        <div className="sheet-candidate-list">
          <div className="lookup-index-summary">
            <strong>{sheetCandidates.length}명</strong>
            <span>시트 작성 후보</span>
          </div>

          {sheetCandidates.length === 0 ? (
            <div className="empty-state">시트 작성 단계에 도달한 캐릭터가 없습니다.</div>
          ) : (
            sheetCandidates.map((character) => (
              <article className="sheet-candidate" key={character.id}>
                <Portrait src={character.thumbnailPortraitUrl} name={character.nickname} />
                <div>
                  <div className="character-title">
                    <h3>{character.nickname}</h3>
                    <StatusBadge status={character.status} />
                  </div>
                  <p>
                    {character.characterClass.name} / {character.subclass.name} · {character.race.name} · Lv.
                    {character.level} · CR {character.cr}
                  </p>
                  <div className="tag-line">
                    {buildCharacterTags(character).map((tag) => (
                      <span className="tag-chip" key={tag}>
                        [{tag}]
                      </span>
                    ))}
                  </div>
                </div>
              </article>
            ))
          )}
        </div>

        <aside className="sheet-reference-panel">
          <div className="reference-card">
            <BookOpen size={20} />
            <div>
              <strong>시트 본문</strong>
              <p>상세 시트 저장과 리비전은 다음 단계에서 연결합니다.</p>
            </div>
          </div>
          <button className="reference-card action" type="button" onClick={onOpenTalents}>
            <ScrollText size={20} />
            <div>
              <strong>특기 자료</strong>
              <p>특기 카드와 연관 프롭, EX 파워를 조회합니다.</p>
            </div>
          </button>
          <button className="reference-card action" type="button" onClick={onOpenItems}>
            <PackageSearch size={20} />
            <div>
              <strong>아이템 자료</strong>
              <p>시작 장비와 소비품 후보를 비교합니다.</p>
            </div>
          </button>
          <button className="reference-card action" type="button" onClick={onOpenPrefixes}>
            <Sparkles size={20} />
            <div>
              <strong>프리픽스드 자료</strong>
              <p>마법부여 효과와 적용 대상을 조회합니다.</p>
            </div>
          </button>
        </aside>
      </div>
    </section>
  );
}
