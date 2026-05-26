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
  equipmentPosition: string;
  sale: 'all' | 'shop' | 'not-for-sale' | 'trade-locked';
  tag: string;
};

type Option = {
  value: string;
  label: string;
};

type ItemCardVariant = 'weapon' | 'armor' | 'support' | 'consumable' | 'summon' | 'generic';

type RuleCellValue = {
  label: string;
  value: string;
};

const emptyFilters: ItemFilterState = {
  query: '',
  category: '',
  weaponType: '',
  equipmentPosition: '',
  sale: 'all',
  tag: '',
};

const lightweightWeaponFilter = '__LIGHTWEIGHT__';

const equipmentPositionOrder = [
  'ONE_HAND',
  'TWO_HANDS',
  'LIGHT_ARMOR',
  'MEDIUM_ARMOR',
  'HEAVY_ARMOR',
  'ARMS',
  'LEGS',
  'HEAD',
  'CLOAK',
  'SUPPORT',
  'BAG',
];

const weaponFilterOrder = [
  'SWORD',
  lightweightWeaponFilter,
  'MACE_AXE',
  'KATANA',
  'WHIP',
  'SPEAR',
  'MARTIAL',
  'THROWN',
  'BOW',
  'CROSSBOW',
  'STAFF',
];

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
          label="장비 위치"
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
                      {formatIndexMeta(item)}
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
  const variant = resolveItemCardVariant(item);
  const primaryCells = buildPrimaryCells(item, variant);
  const statCells = buildStatCells(item, variant);

  return (
    <article className={`talent-rule-card item-rule-card ${variant}`}>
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
        {primaryCells.map((cell) => (
          <RuleCell key={cell.label} label={cell.label} value={cell.value} />
        ))}
      </dl>

      {statCells.length > 0 && (
        <dl className="item-stat-grid">
          {statCells.map((cell) => (
            <RuleCell key={cell.label} label={cell.label} value={cell.value} />
          ))}
        </dl>
      )}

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

function resolveItemCardVariant(item: Item): ItemCardVariant {
  if (item.category === 'SUMMON' || item.tags.includes('소환')) {
    return 'summon';
  }
  if (item.weaponType !== null && !item.instrument) {
    return 'weapon';
  }
  if (item.category === 'ARMOR' || hasAnyTag(item, ['연갑', '경갑', '평갑', '중갑'])) {
    return 'armor';
  }
  if (item.category === 'SUPPORT' || item.category === 'MAGIC_TOOL' || hasAnyTag(item, ['보조장비', '방패', '악기', '마석', '마도서'])) {
    return 'support';
  }
  if (item.category === 'CONSUMABLE' || hasAnyTag(item, ['소모품', '식료', '물약', '주약', '두루마리', '영부', '보주'])) {
    return 'consumable';
  }
  return 'generic';
}

function buildPrimaryCells(item: Item, variant: ItemCardVariant): RuleCellValue[] {
  if (variant === 'weapon') {
    return [
      { label: '무기', value: formatWeapon(item) },
      { label: '공격', value: item.weaponAttackTypeName ?? '-' },
      { label: '위치', value: item.equipmentPositionName ?? '-' },
      { label: '사거리', value: item.rangeRaw ?? '-' },
      { label: '가격', value: formatPrice(item) },
      { label: '구매', value: formatAvailability(item) },
    ];
  }
  if (variant === 'armor') {
    return [
      { label: '방어구', value: item.equipmentPositionName ?? item.categoryRaw ?? item.categoryName },
      { label: '물방', value: formatNullable(item.physicalDefense) },
      { label: '마방', value: formatNullable(item.magicalDefense) },
      { label: '행동', value: formatModifier(item.actionModifier) },
      { label: '가격', value: formatPrice(item) },
      { label: '구매', value: formatAvailability(item) },
    ];
  }
  if (variant === 'support') {
    return [
      { label: '보조', value: formatSupportKind(item) },
      { label: '위치', value: item.equipmentPositionName ?? '-' },
      { label: '가격', value: formatPrice(item) },
      { label: '타이밍', value: item.timingRaw ?? '-' },
      { label: '대상', value: item.targetRaw ?? '-' },
      { label: '구매', value: formatAvailability(item) },
    ];
  }
  if (variant === 'consumable') {
    return [
      { label: '분류', value: item.categoryRaw ?? item.categoryName },
      { label: '타이밍', value: item.timingRaw ?? '-' },
      { label: '대상', value: item.targetRaw ?? '-' },
      { label: '사거리', value: item.rangeRaw ?? '-' },
      { label: '판정', value: item.checkRaw ?? '-' },
      { label: '가격', value: formatPrice(item) },
    ];
  }
  if (variant === 'summon') {
    return [
      { label: 'MG', value: item.magicGrade === null ? '-' : String(item.magicGrade) },
      { label: '타이밍', value: item.timingRaw ?? '-' },
      { label: '대상', value: item.targetRaw ?? '-' },
      { label: '사거리', value: item.rangeRaw ?? '-' },
      { label: '코스트', value: item.costRaw ?? '-' },
      { label: 'EX', value: `${item.relatedPowers.length}개` },
    ];
  }
  return [
    { label: '분류', value: item.categoryRaw ?? item.categoryName },
    { label: '위치', value: item.equipmentPositionName ?? '-' },
    { label: '무기', value: formatWeapon(item) },
    { label: '타이밍', value: item.timingRaw ?? '-' },
    { label: '대상', value: item.targetRaw ?? '-' },
    { label: '가격', value: formatPrice(item) },
  ];
}

function buildStatCells(item: Item, variant: ItemCardVariant): RuleCellValue[] {
  if (variant === 'weapon') {
    return [
      { label: '공격력', value: formatStat(item.attackPower, item.extraAttackPower) },
      { label: '마력', value: formatStat(item.magicPower, item.extraMagicPower) },
      { label: '명중', value: formatModifier(item.hitModifier) },
      { label: '행동', value: formatModifier(item.actionModifier) },
      { label: '물방', value: formatNullable(item.physicalDefense) },
      { label: '마방', value: formatNullable(item.magicalDefense) },
    ];
  }
  if (variant === 'armor') {
    return [];
  }
  if (variant === 'support') {
    return [
      { label: '공격+', value: formatNullable(item.extraAttackPower ?? item.attackPower) },
      { label: '마력+', value: formatNullable(item.extraMagicPower ?? item.magicPower) },
      { label: '명중', value: formatModifier(item.hitModifier) },
      { label: '행동', value: formatModifier(item.actionModifier) },
      { label: '물방', value: formatNullable(item.physicalDefense) },
      { label: '마방', value: formatNullable(item.magicalDefense) },
    ];
  }
  return [];
}

function filterItems(items: Item[], filters: ItemFilterState) {
  const query = filters.query.trim().toLocaleLowerCase('ko-KR');
  return items
    .filter((item) => {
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
      if (filters.weaponType && !matchesWeaponFilter(item, filters.weaponType)) {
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
    })
    .sort(compareItemsForIndex);
}

function matchesWeaponFilter(item: Item, weaponFilter: string) {
  if (weaponFilter === lightweightWeaponFilter) {
    return item.lightweight;
  }
  return item.weaponType === weaponFilter && !item.instrument;
}

function compareItemsForIndex(left: Item, right: Item) {
  return (
    left.rank - right.rank ||
    compareNullableNumber(left.magicGrade, right.magicGrade) ||
    left.displayOrder - right.displayOrder ||
    left.name.localeCompare(right.name, 'ko-KR')
  );
}

function compareNullableNumber(left: number | null, right: number | null) {
  if (left === right) {
    return 0;
  }
  if (left === null) {
    return 1;
  }
  if (right === null) {
    return -1;
  }
  return left - right;
}

function buildFilterOptions(items: Item[]) {
  const categories = buildOptions(items, (item) => item.category, (item) => item.categoryName);
  const positions = buildOrderedOptions(
    items.filter((item) => item.equipmentPosition !== null),
    (item) => item.equipmentPosition ?? '',
    (item) => item.equipmentPositionName ?? '',
    equipmentPositionOrder,
  );
  const weaponTypes = buildWeaponFilterOptions(items);
  const excludedTagLabels = buildExcludedTagLabels(categories, positions, weaponTypes);

  return {
    categories,
    positions,
    weaponTypes,
    tags: [...new Set(items.flatMap((item) => item.tags))]
      .filter((tag) => !excludedTagLabels.has(tag))
      .sort((left, right) => left.localeCompare(right, 'ko-KR'))
      .map((tag) => ({ value: tag, label: tag })),
  };
}

function buildOrderedOptions(items: Item[], valueOf: (item: Item) => string, labelOf: (item: Item) => string, order: string[]) {
  const optionMap = buildOptionMap(items, valueOf, labelOf);
  return order.filter((value) => optionMap.has(value)).map((value) => ({ value, label: optionMap.get(value) ?? value }));
}

function buildWeaponFilterOptions(items: Item[]) {
  const optionMap = buildOptionMap(
    items.filter((item) => item.weaponType !== null && !item.instrument),
    (item) => item.weaponType ?? '',
    (item) => item.weaponTypeName ?? '',
  );
  if (items.some((item) => item.lightweight)) {
    optionMap.set(lightweightWeaponFilter, '경량');
  }
  return weaponFilterOrder.filter((value) => optionMap.has(value)).map((value) => ({ value, label: optionMap.get(value) ?? value }));
}

function buildOptions(items: Item[], valueOf: (item: Item) => string, labelOf: (item: Item) => string) {
  const optionMap = buildOptionMap(items, valueOf, labelOf);
  return [...optionMap.entries()]
    .map(([value, label]) => ({ value, label }))
    .sort((left, right) => left.label.localeCompare(right.label, 'ko-KR'));
}

function buildOptionMap(items: Item[], valueOf: (item: Item) => string, labelOf: (item: Item) => string) {
  const optionMap = new Map<string, string>();
  for (const item of items) {
    const value = valueOf(item);
    const label = labelOf(item);
    if (value && label) {
      optionMap.set(value, label);
    }
  }
  return optionMap;
}

function buildExcludedTagLabels(...optionGroups: Option[][]) {
  return new Set(optionGroups.flat().map((option) => option.label));
}

function hasActiveFilters(filters: ItemFilterState) {
  return Object.entries(filters).some(([key, value]) => value !== emptyFilters[key as keyof ItemFilterState]);
}

function hasAnyTag(item: Item, tags: string[]) {
  return tags.some((tag) => item.tags.includes(tag));
}

function formatIndexMeta(item: Item) {
  const variant = resolveItemCardVariant(item);
  if (variant === 'weapon') {
    return [item.categoryName, item.weaponTypeName, item.weaponAttackTypeName, item.rangeRaw].filter(Boolean).join(' · ');
  }
  if (variant === 'armor') {
    return [item.categoryName, item.equipmentPositionName, `물방 ${item.physicalDefense ?? '-'}`, `마방 ${item.magicalDefense ?? '-'}`].join(' · ');
  }
  if (variant === 'support') {
    return [item.categoryName, formatSupportKind(item), item.equipmentPositionName].filter(Boolean).join(' · ');
  }
  if (variant === 'consumable') {
    return [item.categoryName, item.timingRaw, item.targetRaw].filter(Boolean).join(' · ');
  }
  if (variant === 'summon') {
    return [item.categoryName, `MG ${item.magicGrade ?? '-'}`, `EX ${item.relatedPowers.length}`].join(' · ');
  }
  return [item.categoryName, item.equipmentPositionName, item.weaponTypeName].filter(Boolean).join(' · ');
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

function formatSupportKind(item: Item) {
  if (item.shield) {
    return '방패';
  }
  if (item.instrument) {
    return '악기';
  }
  if (item.tags.includes('마석')) {
    return '마석';
  }
  if (item.tags.includes('마도서')) {
    return '마도서';
  }
  if (item.tags.includes('가방')) {
    return '가방';
  }
  if (item.tags.includes('외투')) {
    return '외투';
  }
  return item.categoryRaw ?? item.categoryName;
}

function formatAvailability(item: Item) {
  const labels = [];
  if (item.notForSale) {
    labels.push('비매품');
  }
  if (item.tradeLocked) {
    labels.push('거래불가');
  }
  return labels.length > 0 ? labels.join(' · ') : '상점';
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

function formatModifier(value: number | null) {
  if (value === null) {
    return '-';
  }
  return value > 0 ? `+${value}` : String(value);
}
