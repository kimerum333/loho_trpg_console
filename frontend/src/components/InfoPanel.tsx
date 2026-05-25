export function InfoPanel({ title, subtitle, text }: { title: string; subtitle: string; text?: string }) {
  return (
    <article className="info-panel">
      <span>{subtitle}</span>
      <strong>{title}</strong>
      <p>{text && text.trim() ? text : '설명 데이터가 아직 준비되지 않았습니다.'}</p>
    </article>
  );
}
