import type { PrefixEffectFormPayload, PrefixEffectSubmission } from '../../types';

export type PrefixApplicabilityMode = 'tags' | 'weapon' | 'itemNames';
export type PrefixWeaponRestriction = 'none' | 'ONE_HAND' | 'TWO_HANDS' | 'MELEE' | 'RANGED';
export type PrefixExclusiveKind = 'none' | 'archetype' | 'class' | 'subclass' | 'race';
export type PrefixTagState = 'off' | 'include' | 'exclude';

export interface PrefixFormState {
  name: string;
  magicGrade: number;
  repeatable: boolean;
  uniquePossessionLimit: boolean;
  mode: PrefixApplicabilityMode;
  tags: string[];
  excludeTags: string[];
  weaponRestriction: PrefixWeaponRestriction;
  weaponExtraTags: string[];
  itemNames: string[];
  exclusiveKind: PrefixExclusiveKind;
  exclusiveValue: string;
  effect: string;
}

export type PrefixTagGroup = { label: string; tags: string[] };

// Curated toggle vocabulary. Mirrors the lookup filter ordering: rule-facing
// equipment positions, armor, then weapons, then non-weapon markers.
export const PREFIX_TAG_GROUPS: PrefixTagGroup[] = [
  { label: '장비 위치', tags: ['한손', '양손', '보조장비', '머리', '팔', '다리', '외투', '가방'] },
  { label: '방어구', tags: ['중갑', '경갑', '연갑'] },
  { label: '무기', tags: ['검', '둔기/도끼', '지팡이', '카타나', '채찍', '투척', '활', '창', '쇠뇌', '격투', '경량'] },
  { label: '기타', tags: ['방패', '악기', '마석', '마도서'] },
];

export const PREFIX_APPLICABILITY_MODES: { value: PrefixApplicabilityMode; label: string }[] = [
  { value: 'tags', label: '태그 선택' },
  { value: 'weapon', label: '무기 한정' },
  { value: 'itemNames', label: '아이템명 지정' },
];

export const PREFIX_WEAPON_RESTRICTIONS: { value: PrefixWeaponRestriction; label: string }[] = [
  { value: 'none', label: '모든 무기' },
  { value: 'ONE_HAND', label: '[한손] 무기' },
  { value: 'TWO_HANDS', label: '[양손] 무기' },
  { value: 'MELEE', label: '[백병공격] 가능한 무기' },
  { value: 'RANGED', label: '[사격공격] 가능한 무기' },
];

export const PREFIX_EXCLUSIVE_KINDS: { value: PrefixExclusiveKind; label: string }[] = [
  { value: 'none', label: '없음' },
  { value: 'archetype', label: '직업군 전용' },
  { value: 'class', label: '직업 전용' },
  { value: 'subclass', label: '서브직업 전용' },
  { value: 'race', label: '종족 전용' },
];

export const PREFIX_ARCHETYPE_NAMES = ['전사직', '회복직', '무기공격직', '마법공격직'];

export function buildInitialPrefixForm(): PrefixFormState {
  return {
    name: '',
    magicGrade: 1,
    repeatable: false,
    uniquePossessionLimit: false,
    mode: 'tags',
    tags: [],
    excludeTags: [],
    weaponRestriction: 'none',
    weaponExtraTags: [],
    itemNames: [],
    exclusiveKind: 'none',
    exclusiveValue: '',
    effect: '',
  };
}

function weaponRestrictionRaw(restriction: PrefixWeaponRestriction): string {
  switch (restriction) {
    case 'ONE_HAND':
      return '[한손] 무기';
    case 'TWO_HANDS':
      return '[양손] 무기';
    case 'MELEE':
      return '[백병공격] 가능한 무기';
    case 'RANGED':
      return '[사격공격] 가능한 무기';
    default:
      return '모든 무기';
  }
}

function bracketJoin(tags: string[]): string {
  return tags.map((tag) => `[${tag}]`).join('');
}

export function computeApplicableRaw(state: PrefixFormState): string {
  switch (state.mode) {
    case 'tags': {
      const include = bracketJoin(state.tags);
      const exclude = bracketJoin(state.excludeTags);
      if (exclude && include) {
        return `${exclude} 태그가 없는 ${include}`;
      }
      return include;
    }
    case 'weapon': {
      const base = weaponRestrictionRaw(state.weaponRestriction);
      const extra = bracketJoin(state.weaponExtraTags);
      return extra ? `${base}, ${extra}` : base;
    }
    case 'itemNames':
      return cleanList(state.itemNames).join(', ');
    default:
      return '';
  }
}

export function computeExclusiveRaw(state: PrefixFormState): string | null {
  const value = state.exclusiveValue.trim();
  switch (state.exclusiveKind) {
    case 'archetype':
    case 'class':
    case 'subclass':
    case 'race':
      return value ? `〈${value}〉 전용` : null;
    default:
      return null;
  }
}

export function tagStateOf(state: PrefixFormState, tag: string): PrefixTagState {
  if (state.tags.includes(tag)) {
    return 'include';
  }
  if (state.excludeTags.includes(tag)) {
    return 'exclude';
  }
  return 'off';
}

/** Cycle a tag through include → exclude → off in the tags applicability mode. */
export function cycleTag(state: PrefixFormState, tag: string): PrefixFormState {
  const current = tagStateOf(state, tag);
  const tags = state.tags.filter((entry) => entry !== tag);
  const excludeTags = state.excludeTags.filter((entry) => entry !== tag);
  if (current === 'off') {
    tags.push(tag);
  } else if (current === 'include') {
    excludeTags.push(tag);
  }
  return { ...state, tags, excludeTags };
}

export function toPrefixPayload(state: PrefixFormState): PrefixEffectFormPayload {
  return {
    name: state.name.trim(),
    magicGrade: state.magicGrade,
    repeatable: state.repeatable,
    applicableRaw: computeApplicableRaw(state),
    exclusiveRequirementRaw: computeExclusiveRaw(state),
    applicableItemNames: state.mode === 'itemNames' ? cleanList(state.itemNames) : [],
    uniquePossessionLimit: state.uniquePossessionLimit,
    effect: state.effect.trim(),
  };
}

export function isPrefixFormValid(state: PrefixFormState): boolean {
  if (!state.name.trim() || !state.effect.trim()) {
    return false;
  }
  if (state.mode === 'tags') {
    return state.tags.length > 0;
  }
  if (state.mode === 'itemNames') {
    return cleanList(state.itemNames).length > 0;
  }
  return Boolean(computeApplicableRaw(state).trim());
}

function cleanList(values: string[]): string[] {
  return values.map((value) => value.trim()).filter(Boolean);
}

function extractBracketTags(raw: string): string[] {
  return [...raw.matchAll(/\[([^\]]+)]/g)].map((match) => match[1].trim()).filter(Boolean);
}

/**
 * Best-effort reconstruction of the editor state from stored values so an admin
 * can review and adjust a submission. Submissions are always created through
 * this structured form, so the shapes here cover everything it can produce.
 */
export function prefixFormFromSubmission(
  submission: PrefixEffectSubmission,
  classNames: string[],
  subclassNames: string[],
  raceNames: string[],
): PrefixFormState {
  const base = buildInitialPrefixForm();
  base.name = submission.name;
  base.magicGrade = submission.magicGrade;
  base.repeatable = submission.repeatable;
  base.uniquePossessionLimit = submission.uniquePossessionLimit;
  base.effect = submission.effect;

  const applicableRaw = submission.applicableRaw ?? '';
  const negation = applicableRaw.match(/^(.*?)\s*태그가 없는\s*(.+)$/);
  if (submission.applicableItemNames.length > 0) {
    base.mode = 'itemNames';
    base.itemNames = [...submission.applicableItemNames];
  } else if (isWeaponShape(applicableRaw)) {
    base.mode = 'weapon';
    const [restriction, extras] = parseWeaponShape(applicableRaw);
    base.weaponRestriction = restriction;
    base.weaponExtraTags = extras;
  } else if (negation) {
    base.mode = 'tags';
    base.excludeTags = extractBracketTags(negation[1]);
    base.tags = extractBracketTags(negation[2]);
  } else {
    base.mode = 'tags';
    base.tags = extractBracketTags(applicableRaw);
  }

  const [kind, value] = parseExclusive(submission.exclusiveRequirementRaw, classNames, subclassNames, raceNames);
  base.exclusiveKind = kind;
  base.exclusiveValue = value;
  return base;
}

function isWeaponShape(raw: string): boolean {
  const head = raw.split(',')[0]?.trim() ?? '';
  return (
    head === '모든 무기' ||
    head === '[한손] 무기' ||
    head === '[양손] 무기' ||
    head === '[백병공격] 가능한 무기' ||
    head === '[사격공격] 가능한 무기'
  );
}

function parseWeaponShape(raw: string): [PrefixWeaponRestriction, string[]] {
  const segments = raw.split(',');
  const head = segments[0]?.trim() ?? '';
  const restriction: PrefixWeaponRestriction =
    head === '[한손] 무기'
      ? 'ONE_HAND'
      : head === '[양손] 무기'
        ? 'TWO_HANDS'
        : head === '[백병공격] 가능한 무기'
          ? 'MELEE'
          : head === '[사격공격] 가능한 무기'
            ? 'RANGED'
            : 'none';
  const extras = extractBracketTags(segments.slice(1).join(','));
  return [restriction, extras];
}

function parseExclusive(
  raw: string | null,
  classNames: string[],
  subclassNames: string[],
  raceNames: string[],
): [PrefixExclusiveKind, string] {
  if (!raw || !raw.trim()) {
    return ['none', ''];
  }
  const match = raw.trim().match(/^〈(.+)〉\s*전용$/);
  if (match) {
    const name = match[1].trim();
    if (PREFIX_ARCHETYPE_NAMES.includes(name)) {
      return ['archetype', name];
    }
    if (classNames.includes(name)) {
      return ['class', name];
    }
    if (subclassNames.includes(name)) {
      return ['subclass', name];
    }
    if (raceNames.includes(name)) {
      return ['race', name];
    }
  }
  return ['none', ''];
}
