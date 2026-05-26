import { AlertTriangle, RotateCcw, Search, X } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { api } from '../../api';
import type { PrefixEffect } from '../../types';
import { errorText } from '../../utils/errors';

type PrefixEffectLookupPanelProps = {
  token: string;
};

type PrefixFilterState = {
  query: string;
  magicGrade: string;
  repeatability: 'all' | 'repeatable' | 'single';
  applicableTag: string;
};

type Option = {
  value: string;
  label: string;
};

const emptyFilters: PrefixFilterState = {
  query: '',
  magicGrade: '',
  repeatability: 'all',
  applicableTag: '',
};

export function PrefixEffectLookupPanel({ token }: PrefixEffectLookupPanelProps) {
  const [prefixEffects, setPrefixEffects] = useState<PrefixEffect[]>([]);
  const [filters, setFilters] = useState<PrefixFilterState>(emptyFilters);
  const [selectedPrefixId, setSelectedPrefixId] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const filteredPrefixEffects = useMemo(() => filterPrefixEffects(prefixEffects, filters), [prefixEffects, filters]);
  const selectedPrefix =
    filteredPrefixEffects.find((prefixEffect) => prefixEffect.id === selectedPrefixId) ?? filteredPrefixEffects[0] ?? null;
  const options = useMemo(() => buildFilterOptions(prefixEffects), [prefixEffects]);
  const activeFilters = hasActiveFilters(filters);

  useEffect(() => {
    void loadPrefixEffects();
  }, [token]);

  useEffect(() => {
    if (filteredPrefixEffects.length === 0) {
      setSelectedPrefixId(null);
      return;
    }
    if (!selectedPrefixId || !filteredPrefixEffects.some((prefixEffect) => prefixEffect.id === selectedPrefixId)) {
      setSelectedPrefixId(filteredPrefixEffects[0].id);
    }
  }, [filteredPrefixEffects, selectedPrefixId]);

  async function loadPrefixEffects() {
    setLoading(true);
    setError(null);
    try {
      const nextPrefixEffects = await api.prefixEffects(token);
      setPrefixEffects(nextPrefixEffects);
      setSelectedPrefixId((current) => current ?? nextPrefixEffects[0]?.id ?? null);
    } catch (caught) {
      setError(errorText(caught));
    } finally {
      setLoading(false);
    }
  }

  function updateFilter<K extends keyof PrefixFilterState>(key: K, value: PrefixFilterState[K]) {
    setFilters((current) => ({ ...current, [key]: value }));
  }

  return (
    <section className="panel lookup-panel prefix-lookup-panel">
      <div className="panel-heading lookup-heading">
        <div>
          <h2>프리픽스드 자료실</h2>
          <p>마법부여 효과의 MG, 중복 여부, 적용 대상을 확인합니다.</p>
        </div>
        <button className="ghost-button" disabled={loading} type="button" onClick={loadPrefixEffects}>
          <RotateCcw size={16} />
          새로고침
        </button>
      </div>

      <div className="lookup-toolbar">
        <label className="lookup-search">
          <span className="visually-hidden">프리픽스드 검색</span>
          <Search size={17} />
          <input
            placeholder="이름, 적용 대상, 효과 검색"
            value={filters.query}
            onChange={(event) => updateFilter('query', event.target.value)}
          />
        </label>
        <FilterSelect
          label="MG"
          options={options.magicGrades}
          value={filters.magicGrade}
          onChange={(value) => updateFilter('magicGrade', value)}
        />
        <label className="compact-label">
          <span>중복</span>
          <select
            value={filters.repeatability}
            onChange={(event) => updateFilter('repeatability', event.target.value as PrefixFilterState['repeatability'])}
          >
            <option value="all">전체</option>
            <option value="repeatable">중복 가능</option>
            <option value="single">단일</option>
          </select>
        </label>
        <FilterSelect
          label="적용 태그"
          options={options.applicableTags}
          value={filters.applicableTag}
          onChange={(value) => updateFilter('applicableTag', value)}
        />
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
        <div className="empty-state">프리픽스드 목록을 불러오는 중입니다.</div>
      ) : prefixEffects.length === 0 ? (
        <div className="empty-state">등록된 프리픽스드가 없습니다.</div>
      ) : (
        <div className="lookup-layout">
          <aside className="lookup-index" aria-label="프리픽스드 목록">
            <div className="lookup-index-summary">
              <strong>{filteredPrefixEffects.length}건</strong>
              <span>전체 {prefixEffects.length}건</span>
            </div>

            {filteredPrefixEffects.length === 0 ? (
              <div className="lookup-no-results">조건에 맞는 프리픽스드가 없습니다.</div>
            ) : (
              <div className="talent-index-list">
                {filteredPrefixEffects.map((prefixEffect) => (
                  <button
                    className={`talent-index-item ${selectedPrefix?.id === prefixEffect.id ? 'active' : ''}`}
                    key={prefixEffect.id}
                    type="button"
                    onClick={() => setSelectedPrefixId(prefixEffect.id)}
                  >
                    <span className="talent-index-title">
                      <strong>{prefixEffect.name}</strong>
                      <span>MG {prefixEffect.magicGrade}</span>
                    </span>
                    <span className="talent-index-meta">{prefixEffect.applicableRaw}</span>
                    <span className="talent-index-tags">
                      <span>{prefixEffect.repeatable ? '중복 가능' : '단일'}</span>
                      {extractApplicableTags(prefixEffect.applicableRaw)
                        .slice(0, 3)
                        .map((tag) => (
                          <span key={tag}>[{tag}]</span>
                        ))}
                      {prefixEffect.uniquePossessionLimit && <span>소지 제한</span>}
                    </span>
                  </button>
                ))}
              </div>
            )}
          </aside>

          <div className="lookup-detail-pane">
            {selectedPrefix ? <PrefixEffectDetail prefixEffect={selectedPrefix} /> : <div className="empty-state">프리픽스드를 선택하세요.</div>}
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

function PrefixEffectDetail({ prefixEffect }: { prefixEffect: PrefixEffect }) {
  return (
    <div className="talent-detail">
      <PrefixEffectCard prefixEffect={prefixEffect} />
    </div>
  );
}

function PrefixEffectCard({ prefixEffect }: { prefixEffect: PrefixEffect }) {
  const applicableTags = extractApplicableTags(prefixEffect.applicableRaw);
  const applicableItemNames = prefixEffect.applicableItemNames;

  return (
    <article className="talent-rule-card prefix-rule-card">
      <header className="talent-card-title">
        <div>
          <h3>{prefixEffect.name}</h3>
          <span>{prefixEffect.code}</span>
        </div>
        <strong>MG {prefixEffect.magicGrade}</strong>
      </header>

      <div className="talent-card-tags">
        <span>적용</span>
        <div>
          {applicableTags.length === 0 ? (
            applicableItemNames.length === 0 ? (
              <strong>자유문</strong>
            ) : (
              applicableItemNames.map((name) => <strong key={name}>{name}</strong>)
            )
          ) : (
            applicableTags.map((tag) => <strong key={tag}>[{tag}]</strong>)
          )}
        </div>
      </div>

      <dl className="talent-card-grid">
        <RuleCell label="MG" value={String(prefixEffect.magicGrade)} />
        <RuleCell label="중복" value={prefixEffect.repeatable ? '중복 가능' : '단일'} />
        <RuleCell label="소지 제한" value={prefixEffect.uniquePossessionLimit ? '있음' : '-'} />
        <RuleCell label="전용" value={prefixEffect.exclusiveRequirementRaw ?? '-'} />
        <RuleCell label="적용 대상" value={prefixEffect.applicableRaw} />
        <RuleCell label="아이템명" value={applicableItemNames.length > 0 ? applicableItemNames.join(', ') : '-'} />
      </dl>

      <p className="talent-card-description">{prefixEffect.effect}</p>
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

function filterPrefixEffects(prefixEffects: PrefixEffect[], filters: PrefixFilterState) {
  const query = filters.query.trim().toLocaleLowerCase('ko-KR');
  return prefixEffects
    .filter((prefixEffect) => {
      if (query) {
        const haystack = [
          prefixEffect.name,
          prefixEffect.code,
          prefixEffect.applicableRaw,
          prefixEffect.exclusiveRequirementRaw ?? '',
          ...prefixEffect.applicableItemNames,
          prefixEffect.effect,
          prefixEffect.sourceFile,
          ...extractApplicableTags(prefixEffect.applicableRaw),
        ]
          .join(' ')
          .toLocaleLowerCase('ko-KR');
        if (!haystack.includes(query)) {
          return false;
        }
      }
      if (filters.magicGrade && String(prefixEffect.magicGrade) !== filters.magicGrade) {
        return false;
      }
      if (filters.repeatability === 'repeatable' && !prefixEffect.repeatable) {
        return false;
      }
      if (filters.repeatability === 'single' && prefixEffect.repeatable) {
        return false;
      }
      if (filters.applicableTag && !extractApplicableTags(prefixEffect.applicableRaw).includes(filters.applicableTag)) {
        return false;
      }
      return true;
    })
    .sort(comparePrefixEffectsForIndex);
}

function comparePrefixEffectsForIndex(left: PrefixEffect, right: PrefixEffect) {
  return left.magicGrade - right.magicGrade || left.displayOrder - right.displayOrder || left.name.localeCompare(right.name, 'ko-KR');
}

function buildFilterOptions(prefixEffects: PrefixEffect[]) {
  return {
    magicGrades: [...new Set(prefixEffects.map((prefixEffect) => prefixEffect.magicGrade))]
      .sort((left, right) => left - right)
      .map((magicGrade) => ({ value: String(magicGrade), label: String(magicGrade) })),
    applicableTags: [...new Set(prefixEffects.flatMap((prefixEffect) => extractApplicableTags(prefixEffect.applicableRaw)))]
      .sort((left, right) => left.localeCompare(right, 'ko-KR'))
      .map((tag) => ({ value: tag, label: tag })),
  };
}

function hasActiveFilters(filters: PrefixFilterState) {
  return Object.entries(filters).some(([key, value]) => value !== emptyFilters[key as keyof PrefixFilterState]);
}

function extractApplicableTags(applicableRaw: string) {
  return [...new Set([...applicableRaw.matchAll(/\[([^\]]+)]/g)].map((match) => match[1].trim()).filter(Boolean))];
}
