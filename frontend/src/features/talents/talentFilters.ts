import type { Talent } from '../../types';

export type TalentRelationFilter = 'all' | 'props' | 'ex-powers';
export type TalentTrainingFilter = 'all' | 'training' | 'normal';

export type TalentFilterState = {
  query: string;
  acquisitionRestriction: string;
  kind: string;
  attackType: string;
  timing: string;
  checkType: string;
  rangeType: string;
  targetType: string;
  training: TalentTrainingFilter;
  relation: TalentRelationFilter;
};

export const emptyTalentFilters: TalentFilterState = {
  query: '',
  acquisitionRestriction: '',
  kind: '',
  attackType: '',
  timing: '',
  checkType: '',
  rangeType: '',
  targetType: '',
  training: 'all',
  relation: 'all',
};

export function filterTalents(talents: Talent[], filters: TalentFilterState) {
  const query = filters.query.trim().toLowerCase();

  return talents.filter((talent) => {
    if (filters.kind && talent.talentKind !== filters.kind) {
      return false;
    }
    if (filters.attackType && talent.attackType !== filters.attackType) {
      return false;
    }
    if (filters.timing && talent.timing !== filters.timing) {
      return false;
    }
    if (filters.checkType && talent.checkType !== filters.checkType) {
      return false;
    }
    if (filters.rangeType && talent.rangeType !== filters.rangeType) {
      return false;
    }
    if (filters.targetType && talent.targetType !== filters.targetType) {
      return false;
    }
    if (filters.training === 'training' && !talent.trainingTalent) {
      return false;
    }
    if (filters.training === 'normal' && talent.trainingTalent) {
      return false;
    }
    if (filters.relation === 'props' && talent.props.length === 0) {
      return false;
    }
    if (filters.relation === 'ex-powers' && talent.grantedExPowers.length === 0) {
      return false;
    }
    if (filters.acquisitionRestriction && !matchesAcquisitionRestriction(talent, filters.acquisitionRestriction)) {
      return false;
    }
    if (!query) {
      return true;
    }

    return searchableText(talent).includes(query);
  });
}

export function hasActiveTalentFilters(filters: TalentFilterState) {
  return (
    filters.query.trim() !== '' ||
    filters.acquisitionRestriction !== '' ||
    filters.kind !== '' ||
    filters.attackType !== '' ||
    filters.timing !== '' ||
    filters.checkType !== '' ||
    filters.rangeType !== '' ||
    filters.targetType !== '' ||
    filters.training !== 'all' ||
    filters.relation !== 'all'
  );
}

function matchesAcquisitionRestriction(talent: Talent, filterValue: string) {
  const [restrictionType, referenceCode = ''] = filterValue.split(':');
  return talent.acquisitionRestrictions.some((restriction) => {
    if (restriction.restrictionType !== restrictionType) {
      return false;
    }
    if (!referenceCode) {
      return true;
    }
    return restriction.referenceCode === referenceCode;
  });
}

function searchableText(talent: Talent) {
  return [
    talent.code,
    talent.name,
    talent.description,
    talent.entryTypeName,
    talent.timingName,
    talent.timingRaw,
    talent.checkTypeName,
    talent.checkRaw,
    talent.myContestStatName,
    talent.opponentContestStatName,
    talent.rangeTypeName,
    talent.rangeRaw,
    talent.targetTypeName,
    talent.targetRaw,
    talent.targetSelectionName,
    talent.costRaw,
    talent.talentKindName,
    talent.attackTypeName,
    talent.usageLimitTypeName,
    talent.usageLimitRaw,
    ...talent.tags,
    ...talent.acquisitionRestrictions.flatMap((restriction) => [
      restriction.restrictionTypeName,
      restriction.referenceCode,
      restriction.displayText,
      restriction.rawText,
    ]),
    ...talent.props.flatMap((prop) => [
      prop.propMasterCode,
      prop.name,
      prop.propTypeName,
      prop.attributeName,
      prop.description,
      prop.rawText,
    ]),
    ...talent.grantedExPowers.flatMap((exPower) => [exPower.code, exPower.name, exPower.description]),
  ]
    .filter(Boolean)
    .join(' ')
    .toLowerCase();
}
