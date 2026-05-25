import type { CharacterGender, CharacterProfile, Masters, SaveCharacterProfileRequest } from '../../types';
import { parseCustomTags } from './characterTags';

export const DEFAULT_PORTRAIT_URL = 'https://placehold.co/320x320/png?text=Portrait';

export const emptyMasters: Masters = {
  races: [],
  classGroups: [],
  subclasses: [],
  creeds: [],
};

export type CharacterFormState = {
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
  customCreedName: string;
  customCreedTag: string;
  customCreedSummary: string;
  customCreedDescription: string;
  portraitImageId: string | null;
  fullPortraitUrl: string;
  thumbnailPortraitUrl: string;
  customTagsText: string;
  backstory: string;
};

export function buildInitialForm(masters: Masters = emptyMasters): CharacterFormState {
  const firstClass = masters.classGroups.flatMap((group) => group.classes)[0];
  const protection = masters.creeds.find((creed) => creed.code === 'PROTECTION');

  return {
    nickname: '',
    realName: '',
    level: 90,
    epicLevel: 0,
    cr: 1,
    gender: 'MALE',
    age: '20대',
    raceCode: masters.races[0]?.code ?? '',
    characterClassCode: firstClass?.code ?? '',
    subclassCode: masters.subclasses[0]?.code ?? '',
    creedCode: protection?.code ?? masters.creeds[0]?.code ?? '',
    customCreedName: '',
    customCreedTag: '',
    customCreedSummary: '',
    customCreedDescription: '',
    portraitImageId: null,
    fullPortraitUrl: DEFAULT_PORTRAIT_URL,
    thumbnailPortraitUrl: DEFAULT_PORTRAIT_URL,
    customTagsText: '',
    backstory: '',
  };
}

export function formFromCharacter(character: CharacterProfile): CharacterFormState {
  return {
    nickname: character.nickname,
    realName: character.realName,
    level: character.level,
    epicLevel: character.epicLevel,
    cr: character.cr,
    gender: character.gender,
    age: character.age,
    raceCode: character.race.code,
    characterClassCode: character.characterClass.code,
    subclassCode: character.subclass.code,
    creedCode: character.creed.code,
    customCreedName: character.customCreed?.name ?? '',
    customCreedTag: character.customCreed?.tag ?? '',
    customCreedSummary: character.customCreed?.summary ?? '',
    customCreedDescription: character.customCreed?.description ?? '',
    portraitImageId: character.portraitImageId,
    fullPortraitUrl: character.fullPortraitUrl,
    thumbnailPortraitUrl: character.thumbnailPortraitUrl,
    customTagsText: character.customTags.join(', '),
    backstory: character.backstory,
  };
}

export function formToRequest(form: CharacterFormState): SaveCharacterProfileRequest {
  const custom = form.creedCode === 'CUSTOM';
  const portraitUrl = form.thumbnailPortraitUrl.trim();

  return {
    nickname: form.nickname,
    realName: form.realName,
    level: form.level,
    epicLevel: form.epicLevel,
    cr: form.cr,
    gender: form.gender,
    age: form.age,
    raceCode: form.raceCode,
    characterClassCode: form.characterClassCode,
    subclassCode: form.subclassCode,
    creedCode: form.creedCode,
    customCreedName: custom ? form.customCreedName : null,
    customCreedTag: custom ? form.customCreedTag : null,
    customCreedSummary: custom ? form.customCreedSummary : null,
    customCreedDescription: custom ? form.customCreedDescription : null,
    portraitImageId: form.portraitImageId,
    fullPortraitUrl: portraitUrl,
    thumbnailPortraitUrl: portraitUrl,
    customTags: parseCustomTags(form.customTagsText),
    backstory: form.backstory,
  };
}
