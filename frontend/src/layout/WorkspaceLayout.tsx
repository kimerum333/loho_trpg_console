import type { ReactNode } from 'react';
import { RefreshCw } from 'lucide-react';
import type { Message, NavSection, View } from '../appTypes';
import { MessageBar } from '../components/MessageBar';
import type { Member } from '../types';
import { AppSidebar } from './AppSidebar';

type WorkspaceLayoutProps = {
  busy: boolean;
  children: ReactNode;
  member: Member;
  message: Message;
  openSections: Record<NavSection, boolean>;
  pendingReviewCount: number;
  title: string;
  view: View;
  onLogout: () => void;
  onRefresh: () => void;
  onToggleSection: (section: NavSection) => void;
  onViewChange: (view: View) => void;
};

export function WorkspaceLayout({
  busy,
  children,
  member,
  message,
  openSections,
  pendingReviewCount,
  title,
  view,
  onLogout,
  onRefresh,
  onToggleSection,
  onViewChange,
}: WorkspaceLayoutProps) {
  return (
    <main className="workspace">
      <AppSidebar
        busy={busy}
        member={member}
        openSections={openSections}
        pendingReviewCount={pendingReviewCount}
        view={view}
        onLogout={onLogout}
        onToggleSection={onToggleSection}
        onViewChange={onViewChange}
      />

      <section className="content">
        <header className="topbar">
          <div>
            <p className="eyebrow">Character Operations</p>
            <h1>{title}</h1>
          </div>
          <div className="topbar-actions">
            <div className="member-chip">
              <strong>{member.displayName}</strong>
              <span>{member.email}</span>
            </div>
            <button className="icon-button" disabled={busy} title="새로고침" type="button" onClick={onRefresh}>
              <RefreshCw size={18} />
            </button>
          </div>
        </header>

        {message && <MessageBar message={message} />}
        {children}
      </section>
    </main>
  );
}
