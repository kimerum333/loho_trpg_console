import type { Item } from '../../types';

/** Item names are unique in the master table, so they serve as picker values. */
export function uniqueItemNames(items: Item[]): string[] {
  return [...new Set(items.map((item) => item.name))].sort((left, right) => left.localeCompare(right, 'ko-KR'));
}
