import type { CharacterProfile } from '../../types';

export function canEdit(character: CharacterProfile) {
  return character.status === 'PROFILE_DRAFT' || character.status === 'PROFILE_REJECTED';
}

export function canSubmit(character: CharacterProfile) {
  return character.status === 'PROFILE_DRAFT' || character.status === 'PROFILE_REJECTED';
}
