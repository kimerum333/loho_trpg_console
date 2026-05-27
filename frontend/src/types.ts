export type MemberRole = 'ADMIN' | 'GM' | 'PLAYER';
export type MemberStatus = 'ACTIVE' | 'SUSPENDED' | 'WITHDRAWN';

export interface Member {
  id: string;
  email: string;
  displayName: string;
  role: MemberRole;
  status: MemberStatus;
  characterSlotLimit: number;
  createdAt: string;
  updatedAt: string;
}

export interface AuthResponse {
  accessToken: string;
  tokenType: 'Bearer';
  expiresInSeconds: number;
  member: Member;
}

export interface TalentImportPreview {
  csvRecords: number;
  emptyRows: number;
  sectionRows: number;
  talentRows: number;
  exPowerRows: number;
  propRows: number;
  issueCount: number;
  propRelationRows: number;
  exPowerRelationRows: number;
  reportMarkdown: string;
}

export interface TalentImportResult {
  csvRecords: number;
  talentRows: number;
  exPowerRows: number;
  propRows: number;
  issueCount: number;
  createdTalents: number;
  updatedTalents: number;
  createdProps: number;
  updatedProps: number;
  propRelationRows: number;
  grantedExPowerLinks: number;
  reportMarkdown: string;
}

export interface ItemImportPreview {
  sourceFiles: number;
  csvRecords: number;
  emptyRows: number;
  sectionRows: number;
  skippedRows: number;
  itemRows: number;
  prefixRows: number;
  relatedPowerRows: number;
  shiftedRows: number;
  issueCount: number;
  reportMarkdown: string;
}

export interface ItemImportResult {
  sourceFiles: number;
  csvRecords: number;
  itemRows: number;
  prefixRows: number;
  relatedPowerRows: number;
  shiftedRows: number;
  issueCount: number;
  createdItems: number;
  updatedItems: number;
  createdPrefixEffects: number;
  updatedPrefixEffects: number;
  reportMarkdown: string;
}

export type TalentEntryType = 'STANDARD' | 'EX_POWER';
export type TalentTiming =
  | 'ALWAYS'
  | 'TEXT'
  | 'ACTION'
  | 'BRIEFING'
  | 'PRE_PLAY'
  | 'INITIATIVE'
  | 'SETUP'
  | 'MOVE'
  | 'MINOR'
  | 'MAJOR'
  | 'CLEANUP'
  | 'BEFORE_CHECK'
  | 'AFTER_CHECK'
  | 'DAMAGE_ROLL'
  | 'BEFORE_DAMAGE_APPLY'
  | 'AFTER_DAMAGE_APPLY'
  | 'INSTANT'
  | 'REST_TIME';
export type TalentCheckType = 'TEXT' | 'AUTOMATIC_SUCCESS' | 'CONTEST' | 'BASIC' | 'NONE';
export type TalentCheckStat =
  | 'HIT'
  | 'DODGE'
  | 'RESISTANCE'
  | 'ATHLETICS'
  | 'ENDURANCE'
  | 'DISPEL'
  | 'OPERATE'
  | 'PERCEPTION'
  | 'NEGOTIATION'
  | 'ANALYSIS'
  | 'KNOWLEDGE'
  | 'IDENTIFICATION_DIFFICULTY'
  | 'TEXT';
export type TalentRangeType = 'WEAPON' | 'CLOSE' | 'SQUARES' | 'TEXT';
export type TalentTargetType = 'SELF' | 'UNITS' | 'AREA' | 'WIDE_AREA' | 'LINE' | 'TEXT';
export type TalentTargetSelection = 'SELECTIVE' | 'INDISCRIMINATE';
export type TalentKind = 'COMBAT' | 'GENERAL';
export type TalentAttackType =
  | 'MELEE_ATTACK'
  | 'WEAPON_ATTACK'
  | 'SHOOTING_ATTACK'
  | 'MAGIC_ATTACK'
  | 'SPECIAL_ATTACK'
  | 'NOT_ATTACK';
export type TalentUsageLimitType = 'SCENARIO' | 'SCENE' | 'ROUND' | 'UNLIMITED';
export type TalentUsageLimitFormula = 'FIXED' | 'SR_PLUS_FIXED' | 'SR' | 'SR_TIMES_FIXED';
export type TalentPropType = 'TERRAIN' | 'SPACE' | 'OBJECT' | 'WALL' | 'SCENE_EFFECT';
export type TalentPropAttribute = 'MAGIC' | 'MACHINE' | 'NATURAL';
export type TalentAcquisitionRestrictionType = 'COMMON' | 'ARCHETYPE' | 'MAIN_CLASS' | 'RACE' | 'SUBCLASS' | 'TEXT';

export interface TalentInline {
  id: string;
  code: string;
  name: string;
  entryType: TalentEntryType;
  entryTypeName: string;
  maxSr: number;
  timing: TalentTiming;
  timingName: string;
  timingRaw: string | null;
  checkType: TalentCheckType;
  checkTypeName: string;
  checkRaw: string | null;
  myContestStat: TalentCheckStat | null;
  myContestStatName: string | null;
  myCheckModifier: string | null;
  opponentContestStat: TalentCheckStat | null;
  opponentContestStatName: string | null;
  opponentCheckModifier: string | null;
  rangeType: TalentRangeType;
  rangeTypeName: string;
  rangeRaw: string | null;
  rangeSquares: number | null;
  rangeFormula: string | null;
  targetType: TalentTargetType;
  targetTypeName: string;
  targetRaw: string | null;
  targetNumber: number | null;
  targetFormula: string | null;
  targetSelection: TalentTargetSelection | null;
  targetSelectionName: string | null;
  hateCost: number;
  fateCost: number;
  costRaw: string | null;
  trainingTalent: boolean;
  talentKind: TalentKind;
  talentKindName: string;
  attackType: TalentAttackType;
  attackTypeName: string;
  usageLimitType: TalentUsageLimitType;
  usageLimitTypeName: string;
  usageLimitFormula: TalentUsageLimitFormula | null;
  usageLimitFormulaName: string | null;
  usageLimitNumber: number | null;
  usageLimitRaw: string | null;
  description: string;
  displayOrder: number;
  active: boolean;
}

export interface TalentAcquisitionRestriction {
  id: string;
  restrictionType: TalentAcquisitionRestrictionType;
  restrictionTypeName: string;
  referenceCode: string | null;
  displayText: string;
  rawText: string;
  displayOrder: number;
}

export interface TalentProp {
  id: string;
  propMasterId: string | null;
  propMasterCode: string | null;
  name: string;
  pr: number | null;
  prFormula: string | null;
  propType: TalentPropType;
  propTypeName: string;
  attribute: TalentPropAttribute;
  attributeName: string;
  destructible: boolean;
  trap: boolean;
  disarmDifficulty: number | null;
  analysisDifficulty: number | null;
  description: string;
  rawText: string | null;
  displayOrder: number;
}

export interface Talent extends TalentInline {
  tags: string[];
  acquisitionRestrictions: TalentAcquisitionRestriction[];
  props: TalentProp[];
  grantedExPowers: TalentInline[];
}

export type ItemCategory =
  | 'WEAPON'
  | 'ARMOR'
  | 'SUPPORT'
  | 'MAGIC_TOOL'
  | 'SUMMON'
  | 'CONSUMABLE'
  | 'STORAGE'
  | 'SERVICE'
  | 'OTHER';
export type ItemEquipmentPosition =
  | 'ONE_HAND'
  | 'TWO_HANDS'
  | 'SUPPORT'
  | 'LIGHT_ARMOR'
  | 'MEDIUM_ARMOR'
  | 'HEAVY_ARMOR'
  | 'HEAD'
  | 'LEGS'
  | 'ARMS'
  | 'CLOAK'
  | 'BAG';
export type ItemWeaponType =
  | 'SWORD'
  | 'MACE_AXE'
  | 'STAFF'
  | 'KATANA'
  | 'WHIP'
  | 'THROWN'
  | 'BOW'
  | 'SPEAR'
  | 'CROSSBOW'
  | 'MARTIAL';
export type ItemWeaponAttackType = 'MELEE' | 'RANGED';
export type ItemSourceRowKind = 'STANDARD' | 'SHIFTED_SUMMON';

export interface ItemRelatedPower {
  id: string;
  name: string;
  timingRaw: string | null;
  targetRaw: string | null;
  rangeRaw: string | null;
  checkRaw: string | null;
  costRaw: string | null;
  tagsRaw: string | null;
  effect: string;
  displayOrder: number;
}

export interface Item {
  id: string;
  code: string;
  name: string;
  category: ItemCategory;
  categoryName: string;
  categoryRaw: string | null;
  rank: number;
  magicGrade: number | null;
  timingRaw: string | null;
  targetRaw: string | null;
  rangeRaw: string | null;
  checkRaw: string | null;
  costRaw: string | null;
  price: number | null;
  priceRaw: string | null;
  effect: string;
  flavorText: string | null;
  eventName: string | null;
  equipmentPosition: ItemEquipmentPosition | null;
  equipmentPositionName: string | null;
  weaponType: ItemWeaponType | null;
  weaponTypeName: string | null;
  weaponAttackType: ItemWeaponAttackType | null;
  weaponAttackTypeName: string | null;
  lightweight: boolean;
  shield: boolean;
  instrument: boolean;
  notForSale: boolean;
  tradeLocked: boolean;
  attackPower: number | null;
  extraAttackPower: number | null;
  hitModifier: number | null;
  physicalDefense: number | null;
  magicalDefense: number | null;
  magicPower: number | null;
  extraMagicPower: number | null;
  actionModifier: number | null;
  sourceFile: string;
  sourceRecordNumber: number;
  sourceRowKind: ItemSourceRowKind;
  sourceRowKindName: string;
  displayOrder: number;
  active: boolean;
  tags: string[];
  relatedPowers: ItemRelatedPower[];
}

export interface PrefixEffect {
  id: string;
  code: string;
  name: string;
  magicGrade: number;
  repeatable: boolean;
  applicableRaw: string;
  exclusiveRequirementRaw: string | null;
  applicableItemNames: string[];
  uniquePossessionLimit: boolean;
  effect: string;
  sourceFile: string | null;
  sourceRecordNumber: number | null;
  submittedByDisplayName: string | null;
  approvedByDisplayName: string | null;
  displayOrder: number;
  active: boolean;
}

export type PrefixSubmissionStatus = 'SUBMITTED' | 'APPROVED' | 'REJECTED';

export interface PrefixEffectFormPayload {
  name: string;
  magicGrade: number;
  repeatable: boolean;
  applicableRaw: string;
  exclusiveRequirementRaw: string | null;
  applicableItemNames: string[];
  uniquePossessionLimit: boolean;
  effect: string;
}

export interface PrefixEffectSubmission {
  id: string;
  submittedByMemberId: string;
  submittedByDisplayName: string;
  status: PrefixSubmissionStatus;
  statusName: string;
  name: string;
  magicGrade: number;
  repeatable: boolean;
  applicableRaw: string;
  exclusiveRequirementRaw: string | null;
  applicableItemNames: string[];
  uniquePossessionLimit: boolean;
  effect: string;
  reviewedByMemberId: string | null;
  reviewedByDisplayName: string | null;
  reviewedAt: string | null;
  decisionNote: string | null;
  resultingPrefixEffectId: string | null;
  createdAt: string;
  updatedAt: string;
}

export type ImageAssetStatus = 'ORPHAN' | 'CONNECTED';

export interface ImageAsset {
  id: string;
  url: string;
  originalFilename: string;
  contentType: string;
  sizeBytes: number;
  status: ImageAssetStatus;
  createdAt: string;
}

export interface Race {
  id: string;
  code: string;
  name: string;
  description: string;
  displayOrder: number;
}

export type ClassArchetype = 'WARRIOR' | 'HEALER' | 'WEAPON_ATTACKER' | 'MAGIC_ATTACKER';

export interface CharacterClass {
  id: string;
  code: string;
  name: string;
  description: string;
  archetype: ClassArchetype;
  archetypeName: string;
  displayOrder: number;
}

export interface CharacterClassGroup {
  archetype: ClassArchetype;
  archetypeName: string;
  classes: CharacterClass[];
}

export interface Subclass {
  id: string;
  code: string;
  name: string;
  description: string;
  displayOrder: number;
}

export interface CreedTag {
  id: string;
  code: string;
  name: string;
  displayOrder: number;
}

export interface Creed {
  id: string;
  code: string;
  name: string;
  tag: CreedTag;
  summary: string;
  description: string;
  displayOrder: number;
}

export type CharacterGender = 'MALE' | 'FEMALE';
export type CharacterSlotType = 'BASE' | 'TEMPORARY' | 'HALL_OF_FAME';
export type CharacterStatus =
  | 'PROFILE_DRAFT'
  | 'PROFILE_SUBMITTED'
  | 'PROFILE_REJECTED'
  | 'SHEET_DRAFT'
  | 'DELETE_PENDING'
  | 'ARCHIVED';

export interface CustomCreed {
  name: string;
  tag: string;
  summary: string;
  description: string | null;
}

export interface CharacterProfile {
  id: string;
  ownerId: string;
  ownerDisplayName: string;
  nickname: string;
  realName: string;
  level: number;
  epicLevel: number;
  cr: number;
  gender: CharacterGender;
  genderName: string;
  age: string;
  race: Race;
  characterClass: CharacterClass;
  subclass: Subclass;
  creed: Creed;
  customCreed: CustomCreed | null;
  portraitImageId: string | null;
  fullPortraitUrl: string;
  thumbnailPortraitUrl: string;
  customTags: string[];
  backstory: string;
  slotType: CharacterSlotType;
  status: CharacterStatus;
  statusName: string;
  submittedAt: string | null;
  approvedAt: string | null;
  approvedByMemberId: string | null;
  approvedByDisplayName: string | null;
  rejectedAt: string | null;
  rejectedByMemberId: string | null;
  rejectedByDisplayName: string | null;
  rejectionReason: string | null;
  deletionRequestedAt: string | null;
  archivedAt: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface SaveCharacterProfileRequest {
  nickname: string;
  realName: string;
  level: number;
  epicLevel: number;
  cr: number;
  gender: CharacterGender;
  age: string;
  raceCode: string;
  characterClassCode: string;
  subclassCode: string;
  creedCode: string;
  customCreedName: string | null;
  customCreedTag: string | null;
  customCreedSummary: string | null;
  customCreedDescription: string | null;
  portraitImageId: string | null;
  fullPortraitUrl: string;
  thumbnailPortraitUrl: string;
  customTags: string[];
  backstory: string;
}

export interface Masters {
  races: Race[];
  classGroups: CharacterClassGroup[];
  subclasses: Subclass[];
  creeds: Creed[];
}
