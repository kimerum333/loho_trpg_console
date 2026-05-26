import { AlertTriangle, RotateCcw, Search, X } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { api } from '../../api';
import type { CharacterClassGroup, Talent, TalentInline, TalentProp } from '../../types';
import { errorText } from '../../utils/errors';
import { emptyTalentFilters, filterTalents, hasActiveTalentFilters, type TalentFilterState } from './talentFilters';

type TalentLookupPanelProps = {
  classGroups: CharacterClassGroup[];
  token: string;
};

type Option = {
  value: string;
  label: string;
};

export function TalentLookupPanel({ classGroups, token }: TalentLookupPanelProps) {
  const [talents, setTalents] = useState<Talent[]>([]);
  const [filters, setFilters] = useState<TalentFilterState>(emptyTalentFilters);
  const [selectedTalentId, setSelectedTalentId] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const filteredTalents = useMemo(() => filterTalents(talents, filters), [talents, filters]);
  const selectedTalent = filteredTalents.find((talent) => talent.id === selectedTalentId) ?? filteredTalents[0] ?? null;
  const options = useMemo(() => buildFilterOptions(talents), [talents]);
  const acquisitionOptions = useMemo(() => buildAcquisitionOptions(classGroups), [classGroups]);
  const activeFilters = hasActiveTalentFilters(filters);

  useEffect(() => {
    void loadTalents();
  }, [token]);

  useEffect(() => {
    if (filteredTalents.length === 0) {
      setSelectedTalentId(null);
      return;
    }
    if (!selectedTalentId || !filteredTalents.some((talent) => talent.id === selectedTalentId)) {
      setSelectedTalentId(filteredTalents[0].id);
    }
  }, [filteredTalents, selectedTalentId]);

  async function loadTalents() {
    setLoading(true);
    setError(null);
    try {
      const nextTalents = await api.talents(token);
      setTalents(nextTalents);
      setSelectedTalentId((current) => current ?? nextTalents[0]?.id ?? null);
    } catch (caught) {
      setError(errorText(caught));
    } finally {
      setLoading(false);
    }
  }

  function updateFilter<K extends keyof TalentFilterState>(key: K, value: TalentFilterState[K]) {
    setFilters((current) => ({ ...current, [key]: value }));
  }

  return (
    <section className="panel lookup-panel">
      <div className="panel-heading lookup-heading">
        <div>
          <h2>특기 자료실</h2>
          <p>가벼운 인덱스로 찾고, 선택한 특기는 카드 형태로 확인합니다.</p>
        </div>
        <button className="ghost-button" disabled={loading} type="button" onClick={loadTalents}>
          <RotateCcw size={16} />
          새로고침
        </button>
      </div>

      <div className="lookup-toolbar">
        <label className="lookup-search">
          <span className="visually-hidden">특기 검색</span>
          <Search size={17} />
          <input
            placeholder="특기명, 태그, 효과 검색"
            value={filters.query}
            onChange={(event) => updateFilter('query', event.target.value)}
          />
        </label>
        <FilterSelect
          label="취득 제한"
          options={acquisitionOptions}
          value={filters.acquisitionRestriction}
          onChange={(value) => updateFilter('acquisitionRestriction', value)}
        />
        <FilterSelect label="분류" options={options.kinds} value={filters.kind} onChange={(value) => updateFilter('kind', value)} />
        <FilterSelect
          label="공격"
          options={options.attackTypes}
          value={filters.attackType}
          onChange={(value) => updateFilter('attackType', value)}
        />
        <FilterSelect label="타이밍" options={options.timings} value={filters.timing} onChange={(value) => updateFilter('timing', value)} />
        <FilterSelect label="판정" options={options.checkTypes} value={filters.checkType} onChange={(value) => updateFilter('checkType', value)} />
        <FilterSelect label="사거리" options={options.rangeTypes} value={filters.rangeType} onChange={(value) => updateFilter('rangeType', value)} />
        <FilterSelect label="대상" options={options.targetTypes} value={filters.targetType} onChange={(value) => updateFilter('targetType', value)} />
        <label className="compact-label">
          <span>훈련</span>
          <select
            value={filters.training}
            onChange={(event) => updateFilter('training', event.target.value as TalentFilterState['training'])}
          >
            <option value="all">전체</option>
            <option value="training">훈련</option>
            <option value="normal">일반</option>
          </select>
        </label>
        <label className="compact-label">
          <span>연관</span>
          <select
            value={filters.relation}
            onChange={(event) => updateFilter('relation', event.target.value as TalentFilterState['relation'])}
          >
            <option value="all">전체</option>
            <option value="props">프롭 있음</option>
            <option value="ex-powers">EX 부여</option>
          </select>
        </label>
        <button className="ghost-button compact reset-filters" disabled={!activeFilters} type="button" onClick={() => setFilters(emptyTalentFilters)}>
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
        <div className="empty-state">특기 목록을 불러오는 중입니다.</div>
      ) : talents.length === 0 ? (
        <div className="empty-state">등록된 특기가 없습니다.</div>
      ) : (
        <div className="lookup-layout">
          <aside className="lookup-index" aria-label="특기 목록">
            <div className="lookup-index-summary">
              <strong>{filteredTalents.length}건</strong>
              <span>전체 {talents.length}건</span>
            </div>

            {filteredTalents.length === 0 ? (
              <div className="lookup-no-results">조건에 맞는 특기가 없습니다.</div>
            ) : (
              <div className="talent-index-list">
                {filteredTalents.map((talent) => (
                  <button
                    className={`talent-index-item ${selectedTalent?.id === talent.id ? 'active' : ''}`}
                    key={talent.id}
                    type="button"
                    onClick={() => setSelectedTalentId(talent.id)}
                  >
                    <span className="talent-index-title">
                      <strong>{talent.name}</strong>
                      <span>SR {talent.maxSr}</span>
                    </span>
                    <span className="talent-index-meta">
                      {talent.timingName} · {talent.talentKindName} · {talent.attackTypeName}
                    </span>
                    <span className="talent-index-tags">
                      {talent.tags.slice(0, 3).map((tag) => (
                        <span key={tag}>[{tag}]</span>
                      ))}
                      {talent.props.length > 0 && <span>프롭 {talent.props.length}</span>}
                      {talent.grantedExPowers.length > 0 && <span>EX {talent.grantedExPowers.length}</span>}
                    </span>
                  </button>
                ))}
              </div>
            )}
          </aside>

          <div className="lookup-detail-pane">
            {selectedTalent ? <TalentDetail talent={selectedTalent} /> : <div className="empty-state">특기를 선택하세요.</div>}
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

function TalentDetail({ talent }: { talent: Talent }) {
  return (
    <div className="talent-detail">
      <TalentCard talent={talent} />

      <section className="talent-detail-section">
        <div className="talent-section-heading">
          <strong>습득 조건</strong>
          <span>{talent.acquisitionRestrictions.length}건</span>
        </div>
        {talent.acquisitionRestrictions.length === 0 ? (
          <p className="muted-copy">별도 습득 조건이 없습니다.</p>
        ) : (
          <div className="restriction-list">
            {talent.acquisitionRestrictions.map((restriction) => (
              <span className="tag-chip custom" key={restriction.id}>
                {restriction.displayText}
              </span>
            ))}
          </div>
        )}
      </section>

      {talent.props.length > 0 && (
        <section className="talent-detail-section">
          <div className="talent-section-heading">
            <strong>연관 프롭</strong>
            <span>{talent.props.length}건</span>
          </div>
          <div className="relation-card-grid">
            {talent.props.map((prop) => (
              <PropCard key={prop.id} prop={prop} />
            ))}
          </div>
        </section>
      )}

      {talent.grantedExPowers.length > 0 && (
        <section className="talent-detail-section">
          <div className="talent-section-heading">
            <strong>부여 EX 파워</strong>
            <span>{talent.grantedExPowers.length}건</span>
          </div>
          <div className="relation-card-grid">
            {talent.grantedExPowers.map((exPower) => (
              <ExPowerCard exPower={exPower} key={exPower.id} />
            ))}
          </div>
        </section>
      )}
    </div>
  );
}

function TalentCard({ talent }: { talent: Talent }) {
  const tags = talent.tags.length > 0 ? talent.tags : [talent.talentKindName];
  const shouldAddTrainingTag = talent.trainingTalent && !tags.some((tag) => tag.trim() === '훈련');

  return (
    <article className="talent-rule-card">
      <header className="talent-card-title">
        <div>
          <h3>{talent.name}</h3>
          <span>{talent.code}</span>
        </div>
        <strong>
          SR {talent.trainingTalent ? '훈련' : talent.maxSr} / {talent.maxSr}
        </strong>
      </header>

      <div className="talent-card-tags">
        <span>태그</span>
        <div>
          {tags.map((tag) => (
            <strong key={tag}>[{tag}]</strong>
          ))}
          {shouldAddTrainingTag && <strong>[훈련]</strong>}
        </div>
      </div>

      <dl className="talent-card-grid">
        <RuleCell label="타이밍" value={displayRaw(talent.timingName, talent.timingRaw)} />
        <RuleCell label="판정" value={formatCheck(talent)} />
        <RuleCell label="대상" value={formatTarget(talent)} />
        <RuleCell label="사거리" value={formatRange(talent)} />
        <RuleCell label="코스트" value={formatCost(talent)} />
        <RuleCell label="제한" value={formatUsageLimit(talent)} />
      </dl>

      <p className="talent-card-description">{talent.description}</p>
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

function PropCard({ prop }: { prop: TalentProp }) {
  return (
    <article className="relation-card prop-card">
      <div className="relation-card-title">
        <strong>{prop.name}</strong>
        <span>PR {prop.prFormula ?? prop.pr ?? '-'}</span>
      </div>
      <p>
        {prop.propTypeName} · {prop.attributeName}
        {prop.trap ? ' · 함정' : ''}
        {prop.destructible ? ' · 파괴 가능' : ''}
      </p>
      {(prop.disarmDifficulty || prop.analysisDifficulty) && (
        <p>
          해제 {prop.disarmDifficulty ?? '-'} · 해석 {prop.analysisDifficulty ?? '-'}
        </p>
      )}
      <p>{prop.description}</p>
    </article>
  );
}

function ExPowerCard({ exPower }: { exPower: TalentInline }) {
  return (
    <article className="relation-card ex-card">
      <div className="relation-card-title">
        <strong>{exPower.name}</strong>
        <span>SR {exPower.maxSr}/1</span>
      </div>
      <p>
        {exPower.timingName} · {exPower.attackTypeName} · {formatTarget(exPower)}
      </p>
      <p>{exPower.description}</p>
    </article>
  );
}

function buildFilterOptions(talents: Talent[]) {
  return {
    kinds: buildOptions(talents, (talent) => talent.talentKind, (talent) => talent.talentKindName),
    attackTypes: buildOptions(talents, (talent) => talent.attackType, (talent) => talent.attackTypeName),
    timings: buildOptions(talents, (talent) => talent.timing, (talent) => talent.timingName),
    checkTypes: buildOptions(talents, (talent) => talent.checkType, (talent) => talent.checkTypeName),
    rangeTypes: buildOptions(talents, (talent) => talent.rangeType, (talent) => talent.rangeTypeName),
    targetTypes: buildOptions(talents, (talent) => talent.targetType, (talent) => talent.targetTypeName),
  };
}

function buildAcquisitionOptions(classGroups: CharacterClassGroup[]) {
  const options: Option[] = [{ value: 'COMMON:', label: '공통' }];
  for (const group of classGroups) {
    options.push({ value: `ARCHETYPE:${group.archetype}`, label: group.archetypeName });
    for (const characterClass of group.classes) {
      options.push({ value: `MAIN_CLASS:${characterClass.code}`, label: characterClass.name });
    }
  }
  return options;
}

function buildOptions(talents: Talent[], valueOf: (talent: Talent) => string, labelOf: (talent: Talent) => string) {
  const optionMap = new Map<string, string>();
  for (const talent of talents) {
    optionMap.set(valueOf(talent), labelOf(talent));
  }
  return [...optionMap.entries()]
    .map(([value, label]) => ({ value, label }))
    .sort((left, right) => left.label.localeCompare(right.label, 'ko-KR'));
}

function displayRaw(displayName: string, raw: string | null) {
  return raw && raw !== displayName ? raw : displayName;
}

function formatCheck(talent: TalentInline) {
  if (talent.checkRaw) {
    return talent.checkRaw;
  }
  if (talent.checkType === 'CONTEST') {
    return `대결(${talent.myContestStatName ?? '-'}/${talent.opponentContestStatName ?? '-'})`;
  }
  if (talent.checkType === 'BASIC') {
    const opponent = [talent.opponentContestStatName, talent.opponentCheckModifier].filter(Boolean).join('');
    return `기본(${talent.myContestStatName ?? '-'}/${opponent || '-'})`;
  }
  return talent.checkTypeName;
}

function formatRange(talent: TalentInline) {
  if (talent.rangeRaw) {
    return talent.rangeRaw;
  }
  if (talent.rangeType === 'SQUARES') {
    return talent.rangeFormula ?? `${talent.rangeSquares ?? '-'}Sq`;
  }
  return talent.rangeTypeName;
}

function formatTarget(talent: TalentInline) {
  if (talent.targetRaw) {
    return talent.targetRaw;
  }
  if (talent.targetType === 'UNITS') {
    return `${talent.targetFormula ?? talent.targetNumber ?? '-'}체`;
  }
  if (talent.targetType === 'AREA' || talent.targetType === 'WIDE_AREA' || talent.targetType === 'LINE') {
    const amount = talent.targetFormula ?? talent.targetNumber;
    return [talent.targetTypeName, amount, talent.targetSelectionName ? `(${talent.targetSelectionName})` : null]
      .filter(Boolean)
      .join(' ');
  }
  return talent.targetTypeName;
}

function formatCost(talent: TalentInline) {
  if (talent.costRaw) {
    return talent.costRaw;
  }
  const costs = [];
  if (talent.hateCost > 0) {
    costs.push(`헤이트 ${talent.hateCost}`);
  }
  if (talent.fateCost > 0) {
    costs.push(`페이트 ${talent.fateCost}`);
  }
  return costs.length > 0 ? costs.join(' · ') : '-';
}

function formatUsageLimit(talent: TalentInline) {
  if (talent.usageLimitRaw) {
    return talent.usageLimitRaw;
  }
  if (talent.usageLimitType === 'UNLIMITED') {
    return '-';
  }
  return [talent.usageLimitTypeName, talent.usageLimitFormulaName, talent.usageLimitNumber].filter(Boolean).join(' ');
}
