import { ChangeEvent, FormEvent, useRef, useState } from 'react';
import { Check, ImagePlus, Plus, X } from 'lucide-react';
import { InfoPanel } from '../../components/InfoPanel';
import { Portrait } from '../../components/Portrait';
import type { CharacterGender, ClassArchetype, ImageAsset, Masters } from '../../types';
import {
  DEFAULT_PORTRAIT_URL,
  type CharacterFormState,
} from './characterFormModel';
import {
  buildFormSystemTags,
  cleanTag,
  parseCustomTags,
  serializeCustomTags,
} from './characterTags';

const archetypeDescriptions: Record<ClassArchetype, string> = {
  WARRIOR: '전열에서 위협을 받아내고 전장을 안정시키는 방어 중심 역할군입니다.',
  HEALER: '회복, 보호, 지원으로 파티의 지속력을 책임지는 역할군입니다.',
  WEAPON_ATTACKER: '무기와 기동성을 바탕으로 전투 흐름에 직접 압박을 넣는 역할군입니다.',
  MAGIC_ATTACKER: '주문, 소환, 강화로 넓은 전술 선택지를 만드는 역할군입니다.',
};

const raceDisplayOrder = ['HUMAN', 'ELF', 'DWARF', 'HALF_ALV', 'FOX_TAIL', 'CAT_FOLK', 'WOLF_FANG', 'RITIAN'];

type CharacterFormProps = {
  busy: boolean;
  editing: boolean;
  form: CharacterFormState;
  masters: Masters;
  onCancel: () => void;
  onChange: (form: CharacterFormState) => void;
  onPortraitUpload: (file: File) => Promise<ImageAsset>;
  onSubmit: (event: FormEvent<HTMLFormElement>) => void;
};

export function CharacterForm({
  busy,
  editing,
  form,
  masters,
  onCancel,
  onChange,
  onPortraitUpload,
  onSubmit,
}: CharacterFormProps) {
  const [addingCustomTag, setAddingCustomTag] = useState(false);
  const [customTagDraft, setCustomTagDraft] = useState('');
  const [uploadingPortrait, setUploadingPortrait] = useState(false);
  const portraitInputRef = useRef<HTMLInputElement | null>(null);
  const allClasses = masters.classGroups.flatMap((group) => group.classes);
  const selectedRace = masters.races.find((race) => race.code === form.raceCode);
  const selectedClass = allClasses.find((characterClass) => characterClass.code === form.characterClassCode);
  const selectedArchetype = selectedClass?.archetype ?? masters.classGroups[0]?.archetype;
  const selectedGroup =
    masters.classGroups.find((group) => group.archetype === selectedArchetype) ?? masters.classGroups[0];
  const selectedSubclass = masters.subclasses.find((subclass) => subclass.code === form.subclassCode);
  const selectedCreed = masters.creeds.find((creed) => creed.code === form.creedCode);
  const customCreed = form.creedCode === 'CUSTOM';
  const systemTags = buildFormSystemTags(form, masters);
  const customTags = parseCustomTags(form.customTagsText);
  const portraitPreviewUrl = form.thumbnailPortraitUrl === DEFAULT_PORTRAIT_URL ? '' : form.thumbnailPortraitUrl;
  const orderedRaces = [
    ...raceDisplayOrder
      .map((code) => masters.races.find((race) => race.code === code))
      .filter((race) => race !== undefined),
    ...masters.races.filter((race) => !raceDisplayOrder.includes(race.code)),
  ];

  function patch(next: Partial<CharacterFormState>) {
    onChange({ ...form, ...next });
  }

  function patchCustomTags(nextTags: string[]) {
    patch({ customTagsText: serializeCustomTags(nextTags) });
  }

  function addCustomTag() {
    const tag = cleanTag(customTagDraft);
    if (!tag) {
      return;
    }
    patchCustomTags([...customTags, tag]);
    setCustomTagDraft('');
    setAddingCustomTag(false);
  }

  function removeCustomTag(tag: string) {
    patchCustomTags(customTags.filter((current) => current !== tag));
  }

  async function uploadPortrait(event: ChangeEvent<HTMLInputElement>) {
    const file = event.target.files?.[0];
    event.target.value = '';
    if (!file) {
      return;
    }

    setUploadingPortrait(true);
    try {
      const image = await onPortraitUpload(file);
      patch({
        portraitImageId: image.id,
        fullPortraitUrl: image.url,
        thumbnailPortraitUrl: image.url,
      });
    } catch {
      // The parent form owns the global error message.
    } finally {
      setUploadingPortrait(false);
    }
  }

  return (
    <form className="profile-form" onSubmit={onSubmit}>
      <section className="panel maker-form-header">
        <div>
          <h2>캐릭터 프로필</h2>
          <p>{editing ? '수정 모드' : '신규 생성'}</p>
        </div>
        <div className="form-actions">
          <button className="ghost-button" disabled={busy} type="button" onClick={onCancel}>
            취소
          </button>
          <button className="primary-button compact" disabled={busy} type="submit">
            <Check size={16} />
            저장
          </button>
        </div>
      </section>

      <div className="character-maker-document">
        <section className="panel form-section maker-section">
          <div className="panel-heading">
            <div>
              <h2>기본 정보</h2>
              <p>프로필 구성 정보</p>
            </div>
          </div>

          <div className="maker-layout">
            <aside className="maker-aside">
              <button
                className={`portrait-attachment ${uploadingPortrait ? 'is-uploading' : ''}`}
                disabled={uploadingPortrait}
                type="button"
                onClick={() => portraitInputRef.current?.click()}
              >
                <Portrait src={portraitPreviewUrl} name={form.nickname || 'Portrait'} large />
                <span className="portrait-action">
                  <ImagePlus size={16} />
                  {uploadingPortrait ? '업로드 중' : '포트레이트'}
                </span>
              </button>
              <input
                ref={portraitInputRef}
                accept="image/gif,image/jpeg,image/png,image/webp"
                className="visually-hidden"
                type="file"
                onChange={uploadPortrait}
              />
              <input type="hidden" value={form.portraitImageId ?? ''} readOnly />

              <div className="tag-board">
                <div className="tag-board-heading">
                  <strong>태그 표시</strong>
                  <span>{systemTags.length + customTags.length}개</span>
                </div>
                <div className="tag-line editable">
                  {systemTags.map((tag) => (
                    <span className="tag-chip system" key={tag}>
                      [{tag}]
                    </span>
                  ))}
                  {customTags.map((tag) => (
                    <button className="tag-chip custom" key={tag} type="button" onClick={() => removeCustomTag(tag)}>
                      [{tag}]
                      <X size={12} />
                    </button>
                  ))}
                  <button className="tag-add-button" type="button" onClick={() => setAddingCustomTag(true)}>
                    <Plus size={15} />
                  </button>
                </div>
                {addingCustomTag && (
                  <div className="tag-entry">
                    <input
                      autoFocus
                      placeholder="커스텀 태그"
                      value={customTagDraft}
                      onChange={(event) => setCustomTagDraft(event.target.value)}
                      onKeyDown={(event) => {
                        if (event.key === 'Enter') {
                          event.preventDefault();
                          addCustomTag();
                        }
                      }}
                    />
                    <button className="ghost-button" type="button" onClick={addCustomTag}>
                      추가
                    </button>
                  </div>
                )}
              </div>
            </aside>

            <div className="maker-fields">
              <div className="form-grid compact-grid horizontal-labels">
                <label>
                  닉네임
                  <input value={form.nickname} onChange={(event) => patch({ nickname: event.target.value })} required />
                </label>
                <label>
                  현실 이름
                  <input value={form.realName} onChange={(event) => patch({ realName: event.target.value })} required />
                </label>
                <label>
                  성별
                  <select value={form.gender} onChange={(event) => patch({ gender: event.target.value as CharacterGender })}>
                    <option value="MALE">남성</option>
                    <option value="FEMALE">여성</option>
                  </select>
                </label>
                <label>
                  나이
                  <input value={form.age} onChange={(event) => patch({ age: event.target.value })} required />
                </label>
                <label>
                  레벨
                  <input
                    max={100}
                    min={1}
                    type="number"
                    value={form.level}
                    onChange={(event) => patch({ level: Number(event.target.value) })}
                    required
                  />
                </label>
                <label>
                  CR
                  <input
                    max={30}
                    min={1}
                    type="number"
                    value={form.cr}
                    onChange={(event) => patch({ cr: Number(event.target.value) })}
                    required
                  />
                </label>
                <label>
                  에픽 레벨
                  <input
                    max={2}
                    min={0}
                    type="number"
                    value={form.epicLevel}
                    onChange={(event) => patch({ epicLevel: Number(event.target.value) })}
                    required
                  />
                </label>
              </div>

              <div className="choice-block">
                <div className="choice-label">종족</div>
                <div className="race-options">
                  {orderedRaces.map((race) => (
                    <button
                      className={race.code === form.raceCode ? 'active' : ''}
                      key={race.code}
                      type="button"
                      onClick={() => patch({ raceCode: race.code })}
                    >
                      {race.name}
                    </button>
                  ))}
                </div>
              </div>

              <div className="selection-help">
                <InfoPanel title={selectedRace?.name ?? '종족'} subtitle="종족" text={selectedRace?.description} />
              </div>

              <div className="class-picker">
                <div className="archetype-tabs">
                  {masters.classGroups.map((group) => (
                    <button
                      className={group.archetype === selectedArchetype ? 'active' : ''}
                      key={group.archetype}
                      type="button"
                      onClick={() => patch({ characterClassCode: group.classes[0]?.code ?? form.characterClassCode })}
                    >
                      {group.archetypeName}
                    </button>
                  ))}
                </div>
                <div className="class-options">
                  {selectedGroup?.classes.map((characterClass) => (
                    <button
                      className={characterClass.code === form.characterClassCode ? 'active' : ''}
                      key={characterClass.code}
                      type="button"
                      onClick={() => patch({ characterClassCode: characterClass.code })}
                    >
                      {characterClass.name}
                    </button>
                  ))}
                </div>
              </div>

              <div className="selection-help two-columns">
                <InfoPanel
                  title={selectedGroup?.archetypeName ?? '아키타입'}
                  subtitle="아키타입"
                  text={selectedGroup ? archetypeDescriptions[selectedGroup.archetype] : undefined}
                />
                <InfoPanel
                  title={selectedClass?.name ?? '클래스'}
                  subtitle="메인 클래스"
                  text={selectedClass?.description}
                />
              </div>

              <div className="form-grid compact-grid horizontal-labels">
                <label>
                  서브직업
                  <select
                    value={form.subclassCode}
                    onChange={(event) => patch({ subclassCode: event.target.value })}
                    required
                  >
                    {masters.subclasses.map((subclass) => (
                      <option key={subclass.code} value={subclass.code}>
                        {subclass.name}
                      </option>
                    ))}
                  </select>
                </label>
                <label>
                  크리드
                  <select value={form.creedCode} onChange={(event) => patch({ creedCode: event.target.value })} required>
                    {masters.creeds.map((creed) => (
                      <option key={creed.code} value={creed.code}>
                        {creed.name}
                      </option>
                    ))}
                  </select>
                </label>
              </div>

              <div className="selection-help two-columns">
                <InfoPanel
                  title={selectedSubclass?.name ?? '서브직업'}
                  subtitle="서브직업"
                  text={selectedSubclass?.description}
                />
                <InfoPanel
                  title={selectedCreed?.name ?? '크리드'}
                  subtitle={selectedCreed ? `[${selectedCreed.tag.name}] ${selectedCreed.summary}` : '크리드'}
                  text={selectedCreed?.description}
                />
              </div>

              {customCreed && (
                <div className="form-grid custom-creed-fields compact-grid horizontal-labels">
                  <label>
                    커스텀 크리드
                    <input
                      value={form.customCreedName}
                      onChange={(event) => patch({ customCreedName: event.target.value })}
                      required
                    />
                  </label>
                  <label>
                    커스텀 태그
                    <input
                      value={form.customCreedTag}
                      onChange={(event) => patch({ customCreedTag: event.target.value })}
                      required
                    />
                  </label>
                  <label className="wide-field">
                    커스텀 신념
                    <input
                      value={form.customCreedSummary}
                      onChange={(event) => patch({ customCreedSummary: event.target.value })}
                      required
                    />
                  </label>
                  <label className="wide-field">
                    커스텀 비고
                    <textarea
                      rows={3}
                      value={form.customCreedDescription}
                      onChange={(event) => patch({ customCreedDescription: event.target.value })}
                    />
                  </label>
                </div>
              )}
            </div>
          </div>
        </section>

        <section className="panel form-section story-panel">
          <div className="panel-heading">
            <div>
              <h2>백스토리</h2>
              <p>프로필 승인 검토 대상</p>
            </div>
          </div>
          <textarea
            className="story-field"
            rows={18}
            value={form.backstory}
            onChange={(event) => patch({ backstory: event.target.value })}
            required
          />
        </section>
      </div>
    </form>
  );
}
