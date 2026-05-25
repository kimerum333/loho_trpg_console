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
