import {
  BookOpen,
  ChevronDown,
  ChevronRight,
  ClipboardCheck,
  ClipboardList,
  Database,
  LogOut,
  PackageSearch,
  PlusCircle,
  ScrollText,
  ShieldCheck,
  Sparkles,
  Users,
} from 'lucide-react';
import type { NavSection, View } from '../appTypes';
import type { Member } from '../types';
import { isAdmin, isStaff } from '../features/members/memberRules';

type AppSidebarProps = {
  busy: boolean;
  member: Member;
  openSections: Record<NavSection, boolean>;
  pendingReviewCount: number;
  view: View;
  onLogout: () => void;
  onToggleSection: (section: NavSection) => void;
  onViewChange: (view: View) => void;
};

export function AppSidebar({
  busy,
  member,
  openSections,
  pendingReviewCount,
  view,
  onLogout,
  onToggleSection,
  onViewChange,
}: AppSidebarProps) {
  return (
    <aside className="sidebar">
      <div className="sidebar-brand">
        <div className="brand-mark">
          <ShieldCheck size={22} />
        </div>
        <div>
          <strong>Loho TRPG Console</strong>
          <span>{member.role}</span>
        </div>
      </div>

      <nav className="side-nav">
        <div className={`nav-section ${view === 'characters' || view === 'make' ? 'active' : ''}`}>
          <button
            aria-expanded={openSections.characters}
            className="nav-section-trigger"
            type="button"
            onClick={() => onToggleSection('characters')}
          >
            {openSections.characters ? <ChevronDown size={16} /> : <ChevronRight size={16} />}
            <span>캐릭터</span>
          </button>
          {openSections.characters && (
            <div className="nav-section-items">
              <button
                className={view === 'characters' ? 'active' : ''}
                type="button"
                onClick={() => onViewChange('characters')}
              >
                <Users size={18} />
                내 캐릭터
              </button>
            </div>
          )}
        </div>
        <div className={`nav-section ${isLibraryView(view) ? 'active' : ''}`}>
          <button
            aria-expanded={openSections.library}
            className="nav-section-trigger"
            type="button"
            onClick={() => onToggleSection('library')}
          >
            {openSections.library ? <ChevronDown size={16} /> : <ChevronRight size={16} />}
            <span>자료실</span>
          </button>
          {openSections.library && (
            <div className="nav-section-items">
              <button
                className={view === 'sheet-lookup' ? 'active' : ''}
                type="button"
                onClick={() => onViewChange('sheet-lookup')}
              >
                <BookOpen size={18} />
                시트
              </button>
              <button
                className={view === 'talent-lookup' ? 'active' : ''}
                type="button"
                onClick={() => onViewChange('talent-lookup')}
              >
                <ScrollText size={18} />
                특기
              </button>
              <button
                className={view === 'item-lookup' ? 'active' : ''}
                type="button"
                onClick={() => onViewChange('item-lookup')}
              >
                <PackageSearch size={18} />
                아이템
              </button>
              <button
                className={view === 'prefix-lookup' ? 'active' : ''}
                type="button"
                onClick={() => onViewChange('prefix-lookup')}
              >
                <Sparkles size={18} />
                프리픽스드
              </button>
              <button
                className={view === 'prefix-submit' ? 'active' : ''}
                type="button"
                onClick={() => onViewChange('prefix-submit')}
              >
                <PlusCircle size={18} />
                프리픽스드 신청
              </button>
            </div>
          )}
        </div>
        {(isStaff(member) || isAdmin(member)) && (
          <div
            className={`nav-section ${
              view === 'review' || view === 'prefix-review' || view === 'talent-import' || view === 'item-import'
                ? 'active'
                : ''
            }`}
          >
            <button
              aria-expanded={openSections.admin}
              className="nav-section-trigger"
              type="button"
              onClick={() => onToggleSection('admin')}
            >
              {openSections.admin ? <ChevronDown size={16} /> : <ChevronRight size={16} />}
              <span>관리자</span>
              {pendingReviewCount > 0 && <span className="nav-count">{pendingReviewCount}</span>}
            </button>
            {openSections.admin && (
              <div className="nav-section-items">
                <button className={view === 'review' ? 'active' : ''} type="button" onClick={() => onViewChange('review')}>
                  <ClipboardCheck size={18} />
                  승인 대기
                  {pendingReviewCount > 0 && <span className="nav-count">{pendingReviewCount}</span>}
                </button>
                {isAdmin(member) && (
                  <>
                    <button
                      className={view === 'prefix-review' ? 'active' : ''}
                      type="button"
                      onClick={() => onViewChange('prefix-review')}
                    >
                      <ClipboardList size={18} />
                      프리픽스드 검토
                    </button>
                    <button
                      className={view === 'talent-import' ? 'active' : ''}
                      type="button"
                      onClick={() => onViewChange('talent-import')}
                    >
                      <Database size={18} />
                      특기 임포트
                    </button>
                    <button
                      className={view === 'item-import' ? 'active' : ''}
                      type="button"
                      onClick={() => onViewChange('item-import')}
                    >
                      <Database size={18} />
                      아이템 임포트
                    </button>
                  </>
                )}
              </div>
            )}
          </div>
        )}
      </nav>

      <button className="ghost-button sidebar-logout" disabled={busy} type="button" onClick={onLogout}>
        <LogOut size={17} />
        로그아웃
      </button>
    </aside>
  );
}

function isLibraryView(view: View) {
  return (
    view === 'sheet-lookup' ||
    view === 'talent-lookup' ||
    view === 'item-lookup' ||
    view === 'prefix-lookup' ||
    view === 'prefix-submit'
  );
}
