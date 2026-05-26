import { PackageSearch } from 'lucide-react';

export function ItemLookupPanel() {
  return (
    <section className="panel item-lookup-panel">
      <div className="panel-heading">
        <div>
          <h2>아이템 자료실</h2>
          <p>장비, 소비품, 네임드 아이템 마스터를 조회할 위치입니다.</p>
        </div>
      </div>

      <div className="lookup-placeholder">
        <PackageSearch size={34} />
        <strong>아이템 마스터가 아직 준비되지 않았습니다.</strong>
        <p>목록, 검색, 필터는 실제 아이템 API가 생긴 뒤 연결합니다.</p>
      </div>
    </section>
  );
}
