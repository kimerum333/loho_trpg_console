import { Search, X } from 'lucide-react';
import { useMemo, useState } from 'react';

type ItemPickerProps = {
  options: string[];
  selected: string[];
  onChange: (next: string[]) => void;
  disabled?: boolean;
  loading?: boolean;
  placeholder?: string;
  maxResults?: number;
};

/**
 * Search-and-select widget over item master names. Names are unique in the item
 * table, so the picked string is itself the definitive reference. Built to be
 * reused later by shop and character-make flows, not just prefix applicability.
 */
export function ItemPicker({
  options,
  selected,
  onChange,
  disabled,
  loading,
  placeholder = '아이템명 검색',
  maxResults = 30,
}: ItemPickerProps) {
  const [query, setQuery] = useState('');

  const matches = useMemo(() => {
    const normalized = query.trim().toLocaleLowerCase('ko-KR');
    if (!normalized) {
      return [];
    }
    return options
      .filter((option) => !selected.includes(option) && option.toLocaleLowerCase('ko-KR').includes(normalized))
      .slice(0, maxResults);
  }, [options, selected, query, maxResults]);

  function add(name: string) {
    if (!selected.includes(name)) {
      onChange([...selected, name]);
    }
    setQuery('');
  }

  function remove(name: string) {
    onChange(selected.filter((entry) => entry !== name));
  }

  return (
    <div className="item-picker">
      {selected.length > 0 && (
        <div className="item-picker-chips">
          {selected.map((name) => (
            <span className="item-picker-chip" key={name}>
              {name}
              <button disabled={disabled} type="button" aria-label={`${name} 제거`} onClick={() => remove(name)}>
                <X size={13} />
              </button>
            </span>
          ))}
        </div>
      )}

      <label className="item-picker-search">
        <span className="visually-hidden">{placeholder}</span>
        <Search size={16} />
        <input
          disabled={disabled || loading}
          placeholder={loading ? '아이템 목록을 불러오는 중…' : placeholder}
          value={query}
          onChange={(event) => setQuery(event.target.value)}
          onKeyDown={(event) => {
            if (event.key === 'Enter' && matches.length > 0) {
              event.preventDefault();
              add(matches[0]);
            }
          }}
        />
      </label>

      {query.trim() && (
        <div className="item-picker-results">
          {matches.length === 0 ? (
            <div className="item-picker-empty">일치하는 아이템이 없습니다.</div>
          ) : (
            matches.map((name) => (
              <button className="item-picker-result" disabled={disabled} key={name} type="button" onClick={() => add(name)}>
                {name}
              </button>
            ))
          )}
        </div>
      )}
    </div>
  );
}
