import { AlertTriangle, RotateCcw, Search, X } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { api } from '../../api';
import type { Item, ItemRelatedPower } from '../../types';
import { errorText } from '../../utils/errors';

type ItemLookupPanelProps = {
  token: string;
};

type ItemFilterState = {
  query: string;
  category: string;
  weaponType: string;
  weaponAttackType: string;
  equipmentPosition: string;
  sale: 'all' | 'shop' | 'not-for-sale' | 'trade-locked';
  tag: string;
};

type Option = {
  value: string;
  label: string;
};

const emptyFilters: ItemFilterState = {
  query: '',
  category: '',
  weaponType: '',
  weaponAttackType: '',
  equipmentPosition: '',
  sale: 'all',
  tag: '',
};

export function ItemLookupPanel({ token }: ItemLookupPanelProps) {
  const [items, setItems] = useState<Item[]>([]);
  const [filters, setFilters] = useState<ItemFilterState>(emptyFilters);
  const [selectedItemId, setSelectedItemId] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const filteredItems = useMemo(() => filterItems(items, filters), [items, filters]);
  const selectedItem = filteredItems.find((item) => item.id === selectedItemId) ?? filteredItems[0] ?? null;
  const options = useMemo(() => buildFilterOptions(items), [items]);
  const activeFilters = hasActiveFilters(filters);

  useEffect(() => {
    void loadItems();
  }, [token]);

  useEffect(() => {
    if (filteredItems.length === 0) {
      setSelectedItemId(null);
      return;
    }
    if (!selectedItemId || !filteredItems.some((item) => item.id === selectedItemId)) {
      setSelectedItemId(filteredItems[0].id);
    }
  }, [filteredItems, selectedItemId]);

  async function loadItems() {
    setLoading(true);
    setError(null);
    try {
      const nextItems = await api.items(token);
      setItems(nextItems);
      setSelectedItemId((current) => current ?? nextItems[0]?.id ?? null);
    } catch (caught) {
      setError(errorText(caught));
    } finally {
      setLoading(false);
    }
  }

  function updateFilter<K extends keyof ItemFilterState>(key: K, value: ItemFilterState[K]) {
    setFilters((current) => ({ ...current, [key]: value }));
  }

  return (
    <section className="panel lookup-panel item-lookup-panel">
      <div className="panel-heading lookup-heading">
        <div>
          <h2>아이템 자료실</h2>
          <p>장비와 소비품을 비교하고, 선택한 아이템은 카드 형태로 확인합니다.</p>
        </div>
        <button className="ghost-button" disabled={loading} type="button" onClick={loadItems}>
          <RotateCcw size={16} />
          새로고침
        </button>
      </div>

      <div className="lookup-toolbar">
        <label className="lookup-search">
          <span className="visually-hidden">아이템 검색</span>
          <Search size={17} />
          <input
            placeholder="아이템명, 태그, 효과 검색"
            value={filters.query}
            onChange={(event) => updateFilter('query', event.target.value)}
          />
        </label>
        <FilterSelect
          label="분류"
          options={options.categories}
          value={filters.category}
          onChange={(value) => updateFilter('category', value)}
        />
        <FilterSelect
          label="위치"
          options={options.positions}
          value={filters.equipmentPosition}
          onChange={(value) => updateFilter('equipmentPosition', value)}
        />
        <FilterSelect
          label="무기"
          options={options.weaponTypes}
          value={filters.weaponType}
          onChange={(value) => updateFilter('weaponType', value)}
        />
        <FilterSelect
          label="공격"
          options={options.weaponAttackTypes}
          value={filters.weaponAttackType}
          onChange={(value) => updateFilter('weaponAttackType', value)}
        />
        <FilterSelect label="태그" options={options.tags} value={filters.tag} onChange={(value) => updateFilter('tag', value)} />
        <label className="compact-label">
          <span>구매</span>
          <select value={filters.sale} onChange={(event) => updateFilter('sale', event.target.value as ItemFilterState['sale'])}>
            <option value="all">전체</option>
            <option value="shop">상점</option>
            <option value="not-for-sale">비매품</option>
            <option value="trade-locked">거래불가</option>
          </select>
        </label>
        <button className="ghost-button compact reset-filters" disabled={!activeFilters} type="button" onClick={() => setFilters(emptyFilters)}>
          <X size={16} />
          초기화
        </button>
      </div>

      {error && (
        <div className="lookup-message message-bar error">
          <AlertTriangle size={16} />
          {error}
        </div>
      )}

      {loading ? (
        <div className="empty-state">아이템 목록을 불러오는 중입니다.</div>
      ) : items.length === 0 ? (
        <div className="empty-state">등록된 아이템이 없습니다.</div>
      ) : (
        <div className="lookup-layout">
          <aside className="lookup-index" aria-label="아이템 목록">
            <div className="lookup-index-summary">
              <strong>{filteredItems.length}건</strong>
              <span>전체 {items.length}건</span>
            </div>

            {filteredItems.length === 0 ? (
              <div className="lookup-no-results">조건에 맞는 아이템이 없습니다.</div>
            ) : (
              <div className="talent-index-list">
                {filteredItems.map((item) => (
                  <button
                    className={`talent-index-item ${selectedItem?.id === item.id ? 'active' : ''}`}
                    key={item.id}
                    type="button"
                    onClick={() => setSelectedItemId(item.id)}
                  >
                    <span className="talent-index-title">
                      <strong>{item.name}</strong>
                      <span>IR {item.rank}</span>
                    </span>
                    <span className="talent-index-meta">
                      {item.categoryName}
                      {item.equipmentPositionName ? ` · ${item.equipmentPositionName}` : ''}
                      {item.weaponTypeName ? ` · ${item.weaponTypeName}` : ''}
                    </span>
                    <span className="talent-index-tags">
                      {item.tags.slice(0, 3).map((tag) => (
                        <span key={tag}>[{tag}]</span>
                      ))}
                      {item.relatedPowers.length > 0 && <span>EX {item.relatedPowers.length}</span>}
                    </span>
                  </button>
                ))}
              </div>
            )}
          </aside>

          <div className="lookup-detail-pane">
            {selectedItem ? <ItemDetail item={selectedItem} /> : <div className="empty-state">아이템을 선택하세요.</div>}
          </div>
        </div>
      )}
    </section>
  );
}

function FilterSelect({
  label,
  options,
  value,
  onChange,
}: {
  label: string;
  options: Option[];
  value: string;
  onChange: (value: string) => void;
}) {
  return (
    <label className="compact-label">
      <span>{label}</span>
      <select value={value} onChange={(event) => onChange(event.target.value)}>
        <option value="">전체</option>
        {options.map((option) => (
          <option key={option.value} value={option.value}>
            {option.label}
          </option>
        ))}
      </select>
    </label>
  );
}

function ItemDetail({ item }: { item: Item }) {
  return (
    <div className="talent-detail">
      <ItemCard item={item} />

      {item.relatedPowers.length > 0 && (
        <section className="talent-detail-section">
          <div className="talent-section-heading">
            <strong>연관 EX 파워</strong>
            <span>{item.relatedPowers.length}건</span>
          </div>
          <div className="relation-card-grid">
            {item.relatedPowers.map((power) => (
              <RelatedPowerCard key={power.id} power={power} />
            ))}
          </div>
        </section>
      )}
    </div>
  );
}

function ItemCard({ item }: { item: Item }) {
  return (
    <article className="talent-rule-card item-rule-card">
      <header className="talent-card-title">
        <div>
          <h3>{item.name}</h3>
          <span>{item.code}</span>
        </div>
        <strong>
          IR {item.rank}
          {item.magicGrade !== null ? ` / MG ${item.magicGrade}` : ''}
        </strong>
      </header>

      <div className="talent-card-tags">
        <span>태그</span>
        <div>
          {(item.tags.length > 0 ? item.tags : [item.categoryName]).map((tag) => (
            <strong key={tag}>[{tag}]</strong>
          ))}
        </div>
      </div>

      <dl className="talent-card-grid">
        <RuleCell label="분류" value={item.categoryRaw ?? item.categoryName} />
        <RuleCell label="위치" value={item.equipmentPositionName ?? '-'} />
        <RuleCell label="무기" value={formatWeapon(item)} />
        <RuleCell label="사거리" value={item.rangeRaw ?? '-'} />
        <RuleCell label="가격" value={formatPrice(item)} />
        <RuleCell label="판정" value={item.checkRaw ?? '-'} />
        <RuleCell label="타이밍" value={item.timingRaw ?? '-'} />
        <RuleCell label="대상" value={item.targetRaw ?? '-'} />
        <RuleCell label="코스트" value={item.costRaw ?? '-'} />
      </dl>

      <dl className="item-stat-grid">
        <RuleCell label="공격력" value={formatStat(item.attackPower, item.extraAttackPower)} />
        <RuleCell label="마력" value={formatStat(item.magicPower, item.extraMagicPower)} />
        <RuleCell label="명중" value={formatNullable(item.hitModifier)} />
        <RuleCell label="행동" value={formatNullable(item.actionModifier)} />
        <RuleCell label="물방" value={formatNullable(item.physicalDefense)} />
        <RuleCell label="마방" value={formatNullable(item.magicalDefense)} />
      </dl>

      {item.effect && <p className="talent-card-description">{item.effect}</p>}
      {item.flavorText && <p className="item-flavor">{item.flavorText}</p>}
      {item.eventName && <p className="item-source-note">{item.eventName}</p>}
    </article>
  );
}

function RuleCell({ label, value }: { label: string; value: string }) {
  return (
    <div>
      <dt>{label}</dt>
      <dd>{value}</dd>
    </div>
  );
}

function RelatedPowerCard({ power }: { power: ItemRelatedPower }) {
  return (
    <article className="relation-card ex-card">
      <div className="relation-card-title">
        <strong>{power.name}</strong>
        <span>{power.timingRaw ?? '-'}</span>
      </div>
      <p>
        대상 {power.targetRaw ?? '-'} · 사거리 {power.rangeRaw ?? '-'} · 판정 {power.checkRaw ?? '-'}
      </p>
      <p>{power.effect}</p>
    </article>
  );
}

function filterItems(items: Item[], filters: ItemFilterState) {
  const query = filters.query.trim().toLocaleLowerCase('ko-KR');
  return items.filter((item) => {
    if (query) {
      const haystack = [
        item.name,
        item.code,
        item.categoryName,
        item.categoryRaw,
        item.effect,
        item.flavorText,
        item.eventName,
        ...item.tags,
      ]
        .filter(Boolean)
        .join(' ')
        .toLocaleLowerCase('ko-KR');
      if (!haystack.includes(query)) {
        return false;
      }
    }
    if (filters.category && item.category !== filters.category) {
      return false;
    }
    if (filters.weaponType && item.weaponType !== filters.weaponType) {
      return false;
    }
    if (filters.weaponAttackType && item.weaponAttackType !== filters.weaponAttackType) {
      return false;
    }
    if (filters.equipmentPosition && item.equipmentPosition !== filters.equipmentPosition) {
      return false;
    }
    if (filters.tag && !item.tags.includes(filters.tag)) {
      return false;
    }
    if (filters.sale === 'shop' && (item.notForSale || item.tradeLocked)) {
      return false;
    }
    if (filters.sale === 'not-for-sale' && !item.notForSale) {
      return false;
    }
    if (filters.sale === 'trade-locked' && !item.tradeLocked) {
      return false;
    }
    return true;
  });
}

function buildFilterOptions(items: Item[]) {
  return {
    categories: buildOptions(items, (item) => item.category, (item) => item.categoryName),
    positions: buildOptions(
      items.filter((item) => item.equipmentPosition !== null),
      (item) => item.equipmentPosition ?? '',
      (item) => item.equipmentPositionName ?? '',
    ),
    weaponTypes: buildOptions(
      items.filter((item) => item.weaponType !== null),
      (item) => item.weaponType ?? '',
      (item) => item.weaponTypeName ?? '',
    ),
    weaponAttackTypes: buildOptions(
      items.filter((item) => item.weaponAttackType !== null),
      (item) => item.weaponAttackType ?? '',
      (item) => item.weaponAttackTypeName ?? '',
    ),
    tags: [...new Set(items.flatMap((item) => item.tags))]
      .sort((left, right) => left.localeCompare(right, 'ko-KR'))
      .map((tag) => ({ value: tag, label: tag })),
  };
}

function buildOptions(items: Item[], valueOf: (item: Item) => string, labelOf: (item: Item) => string) {
  const optionMap = new Map<string, string>();
  for (const item of items) {
    const value = valueOf(item);
    const label = labelOf(item);
    if (value && label) {
      optionMap.set(value, label);
    }
  }
  return [...optionMap.entries()]
    .map(([value, label]) => ({ value, label }))
    .sort((left, right) => left.label.localeCompare(right.label, 'ko-KR'));
}

function hasActiveFilters(filters: ItemFilterState) {
  return Object.entries(filters).some(([key, value]) => value !== emptyFilters[key as keyof ItemFilterState]);
}

function formatWeapon(item: Item) {
  if (item.instrument) {
    return item.weaponTypeName ? `악기 · ${item.weaponTypeName}` : '악기';
  }
  if (item.shield) {
    return '방패';
  }
  return [item.weaponTypeName, item.weaponAttackTypeName].filter(Boolean).join(' · ') || '-';
}

function formatPrice(item: Item) {
  if (item.priceRaw) {
    return item.priceRaw;
  }
  return item.price === null ? '-' : String(item.price);
}

function formatStat(base: number | null, extra: number | null) {
  if (base === null && extra === null) {
    return '-';
  }
  if (base !== null && extra !== null) {
    return `${base} (+${extra})`;
  }
  if (extra !== null) {
    return `+${extra}`;
  }
  return String(base);
}

function formatNullable(value: number | null) {
  return value === null ? '-' : String(value);
}
