import type { Member } from '../../types';

export function isStaff(member: Member | null) {
  return member?.role === 'ADMIN' || member?.role === 'GM';
}

export function isAdmin(member: Member | null) {
  return member?.role === 'ADMIN';
}
