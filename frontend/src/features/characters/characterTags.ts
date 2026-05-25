import type { CharacterProfile, Masters } from '../../types';
import type { CharacterFormState } from './characterFormModel';

export function cleanTag(tag: string) {
  return tag.trim().replace(/^\[+|\]+$/g, '').trim();
}

export function uniqueTags(tags: Array<string | null | undefined>) {
  const seen = new Set<string>();

  return tags
    .map((tag) => cleanTag(tag ?? ''))
    .filter((tag) => {
      if (!tag || seen.has(tag)) {
        return false;
      }
      seen.add(tag);
      return true;
    });
}

export function parseCustomTags(text: string) {
  return uniqueTags(text.split(/[,;\n]/));
}

export function serializeCustomTags(tags: string[]) {
  return uniqueTags(tags).join(', ');
}

export function buildFormSystemTags(form: CharacterFormState, masters: Masters) {
  const allClasses = masters.classGroups.flatMap((group) => group.classes);
  const selectedClass = allClasses.find((characterClass) => characterClass.code === form.characterClassCode);
  const selectedSubclass = masters.subclasses.find((subclass) => subclass.code === form.subclassCode);
  const selectedCreed = masters.creeds.find((creed) => creed.code === form.creedCode);
  const creedName = form.creedCode === 'CUSTOM' ? form.customCreedName || selectedCreed?.name : selectedCreed?.name;
  const creedTag = form.creedCode === 'CUSTOM' ? form.customCreedTag || selectedCreed?.tag.name : selectedCreed?.tag.name;

  return uniqueTags([
    '모험가',
    selectedClass?.archetypeName,
    selectedClass?.name,
    selectedSubclass?.name,
    creedName,
    creedTag,
    '무소속',
  ]);
}

export function buildCharacterTags(character: CharacterProfile) {
  return uniqueTags([
    '모험가',
    character.characterClass.archetypeName,
    character.characterClass.name,
    character.subclass.name,
    character.customCreed?.name ?? character.creed.name,
    character.customCreed?.tag ?? character.creed.tag.name,
    '무소속',
    ...character.customTags,
  ]);
}
