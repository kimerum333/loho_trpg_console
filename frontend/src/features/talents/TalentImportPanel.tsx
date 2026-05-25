import { AlertTriangle, CheckCircle2, FileText, Upload } from 'lucide-react';
import { ChangeEvent, useState } from 'react';
import { api } from '../../api';
import type { TalentImportPreview, TalentImportResult } from '../../types';
import { errorText } from '../../utils/errors';

type TalentImportPanelProps = {
  token: string;
};

export function TalentImportPanel({ token }: TalentImportPanelProps) {
  const [file, setFile] = useState<File | null>(null);
  const [working, setWorking] = useState(false);
  const [preview, setPreview] = useState<TalentImportPreview | null>(null);
  const [result, setResult] = useState<TalentImportResult | null>(null);
  const [error, setError] = useState<string | null>(null);

  const canImport = preview !== null && preview.issueCount === 0 && file !== null;
  const sectionRows = preview?.sectionRows ?? 0;
  const exRelationRows = result?.grantedExPowerLinks ?? preview?.exPowerRelationRows ?? 0;

  function selectFile(event: ChangeEvent<HTMLInputElement>) {
    const nextFile = event.target.files?.[0] ?? null;
    setFile(nextFile);
    setPreview(null);
    setResult(null);
    setError(null);
  }

  async function runDryRun() {
    if (!file) {
      return;
    }
    await run(async () => {
      const nextPreview = await api.talentImportDryRun(token, file);
      setPreview(nextPreview);
      setResult(null);
    });
  }

  async function runImport() {
    if (!file) {
      return;
    }
    await run(async () => {
      const nextResult = await api.talentImport(token, file);
      setResult(nextResult);
      setPreview(resultToPreview(nextResult));
    });
  }

  async function run(task: () => Promise<void>) {
    setWorking(true);
    setError(null);
    try {
      await task();
    } catch (caught) {
      setError(errorText(caught));
    } finally {
      setWorking(false);
    }
  }

  const summary = result ?? preview;

  return (
    <section className="panel import-panel">
      <div className="panel-heading">
        <div>
          <h2>탤런트 CSV 임포트</h2>
          <p>드라이런에서 이슈가 0건일 때만 실제 적재를 실행합니다.</p>
        </div>
      </div>

      <div className="import-body">
        <label className="file-picker">
          <span>CSV 파일</span>
          <input accept=".csv,text/csv" type="file" onChange={selectFile} />
        </label>

        <div className="import-actions">
          <button className="ghost-button" disabled={working || !file} type="button" onClick={runDryRun}>
            <FileText size={16} />
            드라이런
          </button>
          <button className="primary-button compact" disabled={working || !canImport} type="button" onClick={runImport}>
            <Upload size={16} />
            임포트
          </button>
        </div>

        {file && (
          <div className="import-file">
            <strong>{file.name}</strong>
            <span>{formatBytes(file.size)}</span>
          </div>
        )}

        {error && (
          <div className="message-bar error">
            <AlertTriangle size={16} />
            {error}
          </div>
        )}

        {summary && (
          <>
            <div className={`import-status ${summary.issueCount === 0 ? 'good' : 'danger'}`}>
              <CheckCircle2 size={17} />
              <strong>이슈 {summary.issueCount}건</strong>
              <span>
                탤런트 {summary.talentRows} · EX파워 {summary.exPowerRows} · 프롭 {summary.propRows}
              </span>
            </div>

            <div className="import-summary-grid">
              <Metric label="CSV 레코드" value={summary.csvRecords} />
              <Metric label="섹션" value={sectionRows} />
              <Metric label="프롭 관계" value={summary.propRelationRows} />
              <Metric label="EX 관계" value={exRelationRows} />
              {result && (
                <>
                  <Metric label="탤런트 생성" value={result.createdTalents} />
                  <Metric label="탤런트 수정" value={result.updatedTalents} />
                  <Metric label="프롭 생성" value={result.createdProps} />
                  <Metric label="프롭 수정" value={result.updatedProps} />
                </>
              )}
            </div>

            <pre className="import-report">{summary.reportMarkdown}</pre>
          </>
        )}
      </div>
    </section>
  );
}

function Metric({ label, value }: { label: string; value: number }) {
  return (
    <div>
      <span>{label}</span>
      <strong>{value}</strong>
    </div>
  );
}

function resultToPreview(result: TalentImportResult): TalentImportPreview {
  return {
    csvRecords: result.csvRecords,
    emptyRows: 0,
    sectionRows: 0,
    talentRows: result.talentRows,
    exPowerRows: result.exPowerRows,
    propRows: result.propRows,
    issueCount: result.issueCount,
    propRelationRows: result.propRelationRows,
    exPowerRelationRows: result.grantedExPowerLinks,
    reportMarkdown: result.reportMarkdown,
  };
}

function formatBytes(bytes: number) {
  if (bytes < 1024) {
    return `${bytes} B`;
  }
  if (bytes < 1024 * 1024) {
    return `${(bytes / 1024).toFixed(1)} KB`;
  }
  return `${(bytes / 1024 / 1024).toFixed(1)} MB`;
}
