import { AlertTriangle, CheckCircle2, FileText, Upload } from 'lucide-react';
import { ChangeEvent, useMemo, useState } from 'react';
import { api } from '../../api';
import type { ItemImportPreview, ItemImportResult } from '../../types';
import { errorText } from '../../utils/errors';

type ItemImportPanelProps = {
  token: string;
};

export function ItemImportPanel({ token }: ItemImportPanelProps) {
  const [files, setFiles] = useState<File[]>([]);
  const [working, setWorking] = useState(false);
  const [preview, setPreview] = useState<ItemImportPreview | null>(null);
  const [result, setResult] = useState<ItemImportResult | null>(null);
  const [error, setError] = useState<string | null>(null);

  const canImport = preview !== null && preview.issueCount === 0 && files.length > 0;
  const totalBytes = useMemo(() => files.reduce((sum, file) => sum + file.size, 0), [files]);
  const summary = result ?? preview;

  function selectFiles(event: ChangeEvent<HTMLInputElement>) {
    const nextFiles = [...(event.target.files ?? [])];
    setFiles(nextFiles);
    setPreview(null);
    setResult(null);
    setError(null);
  }

  async function runDryRun() {
    if (files.length === 0) {
      return;
    }
    await run(async () => {
      const nextPreview = await api.itemImportDryRun(token, files);
      setPreview(nextPreview);
      setResult(null);
    });
  }

  async function runImport() {
    if (files.length === 0) {
      return;
    }
    await run(async () => {
      const nextResult = await api.itemImport(token, files);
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

  return (
    <section className="panel import-panel">
      <div className="panel-heading">
        <div>
          <h2>아이템 CSV 임포트</h2>
          <p>여러 아이템 CSV와 프리픽스드 CSV를 함께 드라이런한 뒤 적재합니다.</p>
        </div>
      </div>

      <div className="import-body">
        <label className="file-picker">
          <span>CSV 파일</span>
          <input accept=".csv,text/csv" multiple type="file" onChange={selectFiles} />
        </label>

        <div className="import-actions">
          <button className="ghost-button" disabled={working || files.length === 0} type="button" onClick={runDryRun}>
            <FileText size={16} />
            드라이런
          </button>
          <button className="primary-button compact" disabled={working || !canImport} type="button" onClick={runImport}>
            <Upload size={16} />
            임포트
          </button>
        </div>

        {files.length > 0 && (
          <div className="import-file">
            <strong>{files.length}개 파일</strong>
            <span>{formatBytes(totalBytes)}</span>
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
                아이템 {summary.itemRows} · 프리픽스드 {summary.prefixRows} · EX {summary.relatedPowerRows}
              </span>
            </div>

            <div className="import-summary-grid">
              <Metric label="파일" value={summary.sourceFiles} />
              <Metric label="CSV 레코드" value={summary.csvRecords} />
              <Metric label="밀림 보정" value={summary.shiftedRows} />
              <Metric label="EX 관계" value={summary.relatedPowerRows} />
              {result && (
                <>
                  <Metric label="아이템 생성" value={result.createdItems} />
                  <Metric label="아이템 수정" value={result.updatedItems} />
                  <Metric label="프리픽스드 생성" value={result.createdPrefixEffects} />
                  <Metric label="프리픽스드 수정" value={result.updatedPrefixEffects} />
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

function resultToPreview(result: ItemImportResult): ItemImportPreview {
  return {
    sourceFiles: result.sourceFiles,
    csvRecords: result.csvRecords,
    emptyRows: 0,
    sectionRows: 0,
    skippedRows: 0,
    itemRows: result.itemRows,
    prefixRows: result.prefixRows,
    relatedPowerRows: result.relatedPowerRows,
    shiftedRows: result.shiftedRows,
    issueCount: result.issueCount,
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
