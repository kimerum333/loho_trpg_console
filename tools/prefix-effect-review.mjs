import { mkdir, readFile, writeFile } from 'node:fs/promises';
import { dirname, join } from 'node:path';

const knownItemTags = new Set([
  '한손',
  '양손',
  '보조장비',
  '연갑',
  '경갑',
  '중갑',
  '머리',
  '다리',
  '팔',
  '외투',
  '가방',
  '검',
  '둔기/도끼',
  '지팡이',
  '카타나',
  '채찍',
  '투척',
  '활',
  '창',
  '쇠뇌',
  '격투',
  '경량',
  '방패',
  '악기',
  '마석',
  '마도서',
  '깍지',
]);

const tagPattern = /\[([^\]]+)]/g;
const freeTextMarkers = ['모든 무기', '무기', '가능한', '인 ', '인[', '인 ['];
const attackMarkers = ['백병공격', '사격공격', '무기공격', '마법공격', '특수공격'];
const choiceMarkers = ['이 효과를 선택할 때', '중 하나로 바꾸어도 좋다'];

const csvDir = valueAfter('--csv-dir') ?? 'item-csv';
const output = valueAfter('--output') ?? 'docs/retrospective/prefix-effect-review.md';

const csvPath = join(csvDir, '[아키바테일 2.0] 시즌 3 아이템 리스트 - 프리픽스드 리스트.csv');
const csvText = await readFile(csvPath, 'utf8');
const rows = readPrefixRows(csvText);

await mkdir(dirname(output), { recursive: true });
await writeFile(output, renderReport(csvPath, rows), 'utf8');
console.log(`Wrote ${output} (${rows.length} prefix effects)`);

function valueAfter(flag) {
  const index = process.argv.indexOf(flag);
  return index >= 0 ? process.argv[index + 1] : null;
}

function readPrefixRows(csvText) {
  const records = parseCsv(csvText.replace(/^\uFEFF/, ''));
  const headerIndex = records.findIndex((record) => {
    const values = new Set(record.map((cell) => cell.trim()));
    return ['MG', '접두어', '대응 태그', '아이템 효과'].every((header) => values.has(header));
  });
  if (headerIndex < 0) {
    throw new Error('Could not find prefix CSV header row.');
  }

  const header = records[headerIndex].map((cell) => cell.trim());
  const mgIndex = header.indexOf('MG');
  const nameIndex = header.indexOf('접두어');
  const applicableIndex = header.indexOf('대응 태그');
  const effectIndex = header.indexOf('아이템 효과');

  return records.slice(headerIndex + 1).flatMap((record, offset) => {
    const sourceRow = headerIndex + offset + 2;
    const magicGrade = (record[mgIndex] ?? '').trim();
    const name = (record[nameIndex] ?? '').trim();
    if (!magicGrade || !name) {
      return [];
    }
    return [
      {
        sourceRow,
        magicGrade,
        name,
        applicableRaw: (record[applicableIndex] ?? '').trim(),
        effect: (record[effectIndex] ?? '').trim(),
      },
    ];
  });
}

function parseCsv(value) {
  const records = [];
  let record = [];
  let cell = '';
  let quoted = false;

  for (let index = 0; index < value.length; index += 1) {
    const char = value[index];
    const next = value[index + 1];
    if (quoted) {
      if (char === '"' && next === '"') {
        cell += '"';
        index += 1;
      } else if (char === '"') {
        quoted = false;
      } else {
        cell += char;
      }
      continue;
    }

    if (char === '"') {
      quoted = true;
    } else if (char === ',') {
      record.push(cell);
      cell = '';
    } else if (char === '\n') {
      record.push(cell.replace(/\r$/, ''));
      records.push(record);
      record = [];
      cell = '';
    } else {
      cell += char;
    }
  }

  if (cell.length > 0 || record.length > 0) {
    record.push(cell.replace(/\r$/, ''));
    records.push(record);
  }
  return records;
}

function renderReport(csvPath, rows) {
  const applicabilityRows = rows
    .map((row) => [row, applicabilityReviewReasons(row)])
    .filter(([, reasons]) => reasons.length > 0);
  const choiceRows = rows.filter((row) => hasAny(row.effect, choiceMarkers));
  const ruleRows = rows
    .map((row) => [row, ruleReviewReasons(row)])
    .filter(([, reasons]) => reasons.length > 0);

  return [
    '# Prefix Effect Review',
    '',
    `Source: \`${csvPath}\``,
    `Total prefix effects: ${rows.length}`,
    '',
    '## Applicability Review Needed',
    '',
    '적용 대상이 현재 아이템 정규화 필드와 태그 조건으로 자동 식별하기 어려운 항목이다.',
    '',
    '다음 패턴은 자동 식별 가능하다고 보고 제외한다: `모든 무기`, `[한손] 무기`, `[양손] 무기`, `[백병공격] 가능한 무기`, `[사격공격] 가능한 무기`, `모든 무기, [태그]`, `[한손/양손]인 [태그]`, `[태그], [태그]`, `[보조장비] 태그가 없는 [가방]`, `〈...〉 전용인 [태그]`.',
    '',
    '`〈...〉 전용` 문구는 임포트 시 `exclusiveRequirementRaw` 같은 보존 칼럼으로 파싱한다고 잠정 결정한다.',
    '특정 아이템명 나열은 `applicableItemNames`에 저장한다고 잠정 결정한다.',
    '',
    ...renderTable(applicabilityRows),
    '',
    '## Selectable Variant Review',
    '',
    '효과문 안에서 속성, 종족, 판정 종류 등을 선택하게 되어 있어 임포트 시 별도 프리픽스드로 확장할 항목이다.',
    '',
    ...renderTable(choiceRows.map((row) => [row, ['별도 프리픽스드로 확장']])),
    '',
    '## Extra Rule Flags',
    '',
    '적용 태그는 비교적 명확하지만, 이후 시트 검증이나 아이템 생성기에서 별도 flag가 필요할 수 있는 항목이다.',
    '',
    ...renderTable(ruleRows),
    '',
    '## Summary',
    '',
    `- Applicability review: ${applicabilityRows.length}`,
    `- Selectable variants: ${choiceRows.length}`,
    `- Extra rule flags: ${ruleRows.length}`,
    '',
  ].join('\n');
}

function renderTable(rowsWithReasons) {
  if (rowsWithReasons.length === 0) {
    return ['검토 대상 없음.'];
  }

  return [
    '| Row | MG | Prefix | Applicable Raw | Tags | Reasons |',
    '| --- | --- | --- | --- | --- | --- |',
    ...rowsWithReasons.map(([row, reasons]) =>
      [
        row.sourceRow,
        escapeCell(row.magicGrade),
        escapeCell(row.name),
        escapeCell(row.applicableRaw),
        escapeCell(extractApplicableTags(row.applicableRaw).join(', ') || '-'),
        escapeCell(reasons.join('; ')),
      ].join(' | '),
    ).map((line) => `| ${line} |`),
  ];
}

function applicabilityReviewReasons(row) {
  if (isCoveredByNormalizedItemRules(row.applicableRaw)) {
    return [];
  }

  const reasons = [];
  const tags = extractApplicableTags(row.applicableRaw);
  const residual = compact(row.applicableRaw.replace(tagPattern, '').replaceAll(',', ' '));

  if (tags.length === 0) {
    reasons.push('bracket tag 없음');
  }
  if (residual) {
    reasons.push(`태그 외 조건 포함: ${residual}`);
  }
  if (hasAny(row.applicableRaw, [...freeTextMarkers, ...attackMarkers])) {
    reasons.push('아이템 분류/공격 타입 조건');
  }
  if (tags.some((tag) => tag.includes(':') || tag.includes('PC명'))) {
    reasons.push('동적 태그/placeholder');
  }
  const unknownTags = tags.filter((tag) => !knownItemTags.has(tag) && !tag.includes(':'));
  if (unknownTags.length > 0) {
    reasons.push(`미등록 태그: ${unknownTags.join(', ')}`);
  }
  return unique(reasons);
}

function isCoveredByNormalizedItemRules(applicableRaw) {
  const raw = compact(applicableRaw);

  if (raw === '모든 무기') {
    return true;
  }
  if (/^모든 무기,\s*\[[^\]]+]$/.test(raw)) {
    return true;
  }
  if (/^\[(한손|양손)] 무기$/.test(raw)) {
    return true;
  }
  if (/^\[(백병공격|사격공격)] 가능한 무기$/.test(raw)) {
    return true;
  }
  if (/^\[(한손|양손)]인 \[[^\]]+]$/.test(raw)) {
    return true;
  }
  if (raw === '[보조장비] 태그가 없는 [가방]') {
    return true;
  }
  if (/^\[[^\]]+],\s*\[[^\]]+]$/.test(raw)) {
    return extractApplicableTags(raw).every((tag) => knownItemTags.has(tag));
  }
  if (/^〈[^〉]+〉 전용인 \[[^\]]+]$/.test(raw)) {
    return extractApplicableTags(raw).every((tag) => knownItemTags.has(tag));
  }
  if (isSpecificItemNameApplicability(raw)) {
    return true;
  }
  return false;
}

function isSpecificItemNameApplicability(raw) {
  if (!raw || raw.includes('[') || raw.includes(']') || raw.includes('〈') || raw.includes('〉')) {
    return false;
  }
  if (raw.includes('무기') && !raw.includes('무기집')) {
    return false;
  }
  return raw
    .split(',')
    .map((name) => name.trim())
    .every((name) => name.length > 0);
}

function ruleReviewReasons(row) {
  const reasons = [];
  if (row.effect.includes('전용')) {
    reasons.push('직업/종족 전용 조건');
  }
  if (row.effect.includes('2개 이상 소지할 수 없다')) {
    reasons.push('동일 프리픽스드 소지 제한');
  }
  if (row.effect.includes('다중 사용으로 누적되지 않는다')) {
    reasons.push('다중 사용 누적 불가');
  }
  if (row.effect.includes('동시에 기동하지 않는다')) {
    reasons.push('상호 배타 기동');
  }
  if (row.effect.includes('추가로 부여할 수') || row.effect.includes('추가로 부여 가능')) {
    reasons.push('추가 부여 규칙');
  }
  if (row.effect.includes('겸한다')) {
    reasons.push('다른 프리픽스드 겸함');
  }
  return unique(reasons);
}

function extractApplicableTags(value) {
  return unique([...value.matchAll(tagPattern)].map((match) => match[1].trim()).filter(Boolean));
}

function hasAny(value, markers) {
  return markers.some((marker) => value.includes(marker));
}

function unique(values) {
  return [...new Set(values.filter(Boolean))];
}

function compact(value) {
  return value.split(/\s+/).filter(Boolean).join(' ');
}

function escapeCell(value) {
  return String(value).replaceAll('|', '\\|').replaceAll('\n', '<br>');
}
