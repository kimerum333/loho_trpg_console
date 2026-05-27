import type { CharacterClassGroup, Race, Subclass } from '../../types';
import { ItemPicker } from './ItemPicker';
import {
  PREFIX_APPLICABILITY_MODES,
  PREFIX_ARCHETYPE_NAMES,
  PREFIX_EXCLUSIVE_KINDS,
  PREFIX_TAG_GROUPS,
  PREFIX_WEAPON_RESTRICTIONS,
  computeApplicableRaw,
  computeExclusiveRaw,
  cycleTag,
  tagStateOf,
  type PrefixApplicabilityMode,
  type PrefixExclusiveKind,
  type PrefixFormState,
  type PrefixTagState,
} from './prefixEffectFormModel';

const MAGIC_GRADES = [0, 1, 2, 3, 4, 5, 6, 7, 8];

type PrefixEffectFormProps = {
  value: PrefixFormState;
  classGroups: CharacterClassGroup[];
  subclasses: Subclass[];
  races: Race[];
  itemOptions: string[];
  itemsLoading?: boolean;
  disabled?: boolean;
  onChange: (next: PrefixFormState) => void;
};

export function PrefixEffectForm({
  value,
  classGroups,
  subclasses,
  races,
  itemOptions,
  itemsLoading,
  disabled,
  onChange,
}: PrefixEffectFormProps) {
  const classNames = classGroups.flatMap((group) => group.classes.map((characterClass) => characterClass.name));
  const previewApplicable = computeApplicableRaw(value);
  const previewExclusive = computeExclusiveRaw(value);

  function update(patch: Partial<PrefixFormState>) {
    onChange({ ...value, ...patch });
  }

  function toggleWeaponExtra(tag: string) {
    const current = value.weaponExtraTags;
    const next = current.includes(tag) ? current.filter((entry) => entry !== tag) : [...current, tag];
    update({ weaponExtraTags: next });
  }

  function changeExclusiveKind(kind: PrefixExclusiveKind) {
    const defaults: Record<PrefixExclusiveKind, string> = {
      none: '',
      archetype: PREFIX_ARCHETYPE_NAMES[0],
      class: classNames[0] ?? '',
      subclass: subclasses[0]?.name ?? '',
      race: races[0]?.name ?? '',
    };
    update({ exclusiveKind: kind, exclusiveValue: defaults[kind] });
  }

  return (
    <div className="prefix-form">
      <section className="prefix-form-block">
        <h3>기본 정보</h3>
        <div className="prefix-basic-row">
          <label className="prefix-name-field">
            <span>이름</span>
            <input
              disabled={disabled}
              placeholder="예: 화염의"
              value={value.name}
              onChange={(event) => update({ name: event.target.value })}
            />
          </label>
          <label className="compact-label">
            <span>MG</span>
            <select disabled={disabled} value={value.magicGrade} onChange={(event) => update({ magicGrade: Number(event.target.value) })}>
              {MAGIC_GRADES.map((grade) => (
                <option key={grade} value={grade}>
                  {grade}
                </option>
              ))}
            </select>
          </label>
          <div className="prefix-flag-row">
            <ToggleButton
              active={value.repeatable}
              disabled={disabled}
              label="중복 가능"
              onClick={() => update({ repeatable: !value.repeatable })}
            />
            <ToggleButton
              active={value.uniquePossessionLimit}
              disabled={disabled}
              label="소지 제한"
              onClick={() => update({ uniquePossessionLimit: !value.uniquePossessionLimit })}
            />
          </div>
        </div>
      </section>

      <section className="prefix-form-block">
        <h3>적용 대상</h3>
        <div className="segmented prefix-mode-segmented">
          {PREFIX_APPLICABILITY_MODES.map((mode) => (
            <button
              className={value.mode === mode.value ? 'active' : ''}
              disabled={disabled}
              key={mode.value}
              type="button"
              onClick={() => update({ mode: mode.value as PrefixApplicabilityMode })}
            >
              {mode.label}
            </button>
          ))}
        </div>

        {value.mode === 'tags' && (
          <>
            <p className="prefix-hint">클릭: 포함 → 제외 → 해제. 제외 태그는 “없는” 조건으로 들어갑니다.</p>
            <TagToggleBoard disabled={disabled} stateOf={(tag) => tagStateOf(value, tag)} onToggle={(tag) => onChange(cycleTag(value, tag))} />
          </>
        )}

        {value.mode === 'weapon' && (
          <div className="prefix-weapon-block">
            <label className="compact-label">
              <span>무기 한정</span>
              <select
                disabled={disabled}
                value={value.weaponRestriction}
                onChange={(event) => update({ weaponRestriction: event.target.value as PrefixFormState['weaponRestriction'] })}
              >
                {PREFIX_WEAPON_RESTRICTIONS.map((restriction) => (
                  <option key={restriction.value} value={restriction.value}>
                    {restriction.label}
                  </option>
                ))}
              </select>
            </label>
            <p className="prefix-hint">필요하면 적용 태그를 추가로 선택합니다. (예: 모든 무기, [팔])</p>
            <TagToggleBoard
              disabled={disabled}
              stateOf={(tag) => (value.weaponExtraTags.includes(tag) ? 'include' : 'off')}
              onToggle={toggleWeaponExtra}
            />
          </div>
        )}

        {value.mode === 'itemNames' && (
          <ItemPicker
            disabled={disabled}
            loading={itemsLoading}
            options={itemOptions}
            selected={value.itemNames}
            onChange={(itemNames) => update({ itemNames })}
          />
        )}
      </section>

      <section className="prefix-form-block">
        <h3>전용 조건</h3>
        <div className="prefix-exclusive-row">
          <label className="compact-label">
            <span>종류</span>
            <select
              disabled={disabled}
              value={value.exclusiveKind}
              onChange={(event) => changeExclusiveKind(event.target.value as PrefixExclusiveKind)}
            >
              {PREFIX_EXCLUSIVE_KINDS.map((kind) => (
                <option key={kind.value} value={kind.value}>
                  {kind.label}
                </option>
              ))}
            </select>
          </label>

          {value.exclusiveKind === 'archetype' && (
            <ExclusiveSelect disabled={disabled} label="직업군" options={PREFIX_ARCHETYPE_NAMES} value={value.exclusiveValue} onChange={(next) => update({ exclusiveValue: next })} />
          )}
          {value.exclusiveKind === 'class' && (
            <ExclusiveSelect disabled={disabled} label="직업" options={classNames} value={value.exclusiveValue} onChange={(next) => update({ exclusiveValue: next })} />
          )}
          {value.exclusiveKind === 'subclass' && (
            <ExclusiveSelect disabled={disabled} label="서브직업" options={subclasses.map((subclass) => subclass.name)} value={value.exclusiveValue} onChange={(next) => update({ exclusiveValue: next })} />
          )}
          {value.exclusiveKind === 'race' && (
            <ExclusiveSelect disabled={disabled} label="종족" options={races.map((race) => race.name)} value={value.exclusiveValue} onChange={(next) => update({ exclusiveValue: next })} />
          )}
        </div>
      </section>

      <section className="prefix-form-block">
        <h3>효과</h3>
        <textarea
          disabled={disabled}
          placeholder="마법부여 효과 텍스트를 입력합니다."
          rows={5}
          value={value.effect}
          onChange={(event) => update({ effect: event.target.value })}
        />
      </section>

      <section className="prefix-preview">
        <h3>미리보기</h3>
        <dl>
          <div>
            <dt>적용 대상</dt>
            <dd>{previewApplicable || <span className="prefix-preview-empty">미입력</span>}</dd>
          </div>
          <div>
            <dt>전용</dt>
            <dd>{previewExclusive ?? <span className="prefix-preview-empty">없음</span>}</dd>
          </div>
        </dl>
      </section>
    </div>
  );
}

function ExclusiveSelect({
  label,
  options,
  value,
  disabled,
  onChange,
}: {
  label: string;
  options: string[];
  value: string;
  disabled?: boolean;
  onChange: (value: string) => void;
}) {
  return (
    <label className="compact-label">
      <span>{label}</span>
      <select disabled={disabled} value={value} onChange={(event) => onChange(event.target.value)}>
        {options.map((option) => (
          <option key={option} value={option}>
            {option}
          </option>
        ))}
      </select>
    </label>
  );
}

function ToggleButton({
  active,
  disabled,
  label,
  onClick,
}: {
  active: boolean;
  disabled?: boolean;
  label: string;
  onClick: () => void;
}) {
  return (
    <button className={`prefix-toggle ${active ? 'active' : ''}`} disabled={disabled} type="button" onClick={onClick}>
      {label}
    </button>
  );
}

function TagToggleBoard({
  stateOf,
  disabled,
  onToggle,
}: {
  stateOf: (tag: string) => PrefixTagState;
  disabled?: boolean;
  onToggle: (tag: string) => void;
}) {
  return (
    <div className="prefix-tag-board">
      {PREFIX_TAG_GROUPS.map((group) => (
        <div className="prefix-tag-group" key={group.label}>
          <span className="prefix-tag-group-label">{group.label}</span>
          <div className="prefix-tag-toggles">
            {group.tags.map((tag) => {
              const state = stateOf(tag);
              return (
                <button
                  className={`prefix-tag-toggle ${state}`}
                  disabled={disabled}
                  key={tag}
                  type="button"
                  onClick={() => onToggle(tag)}
                >
                  {tag}
                </button>
              );
            })}
          </div>
        </div>
      ))}
    </div>
  );
}
