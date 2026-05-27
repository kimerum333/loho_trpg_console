import { FormEvent, useEffect, useMemo, useRef, useState } from 'react';
import { api } from './api';
import type { AuthResponse, CharacterProfile, Masters, Member } from './types';
import type { AuthMode, Message, MessageTone, NavSection, View } from './appTypes';
import { LoadingScreen } from './components/LoadingScreen';
import { AuthPanel } from './features/auth/AuthPanel';
import { CharacterForm } from './features/characters/CharacterForm';
import { CharacterList } from './features/characters/CharacterList';
import { ReviewQueue } from './features/characters/ReviewQueue';
import { ItemImportPanel } from './features/items/ItemImportPanel';
import { ItemLookupPanel } from './features/items/ItemLookupPanel';
import { PrefixEffectLookupPanel } from './features/items/PrefixEffectLookupPanel';
import { PrefixEffectSubmitPanel } from './features/items/PrefixEffectSubmitPanel';
import { PrefixEffectReviewPanel } from './features/items/PrefixEffectReviewPanel';
import { SheetLookupPanel } from './features/sheets/SheetLookupPanel';
import { TalentImportPanel } from './features/talents/TalentImportPanel';
import { TalentLookupPanel } from './features/talents/TalentLookupPanel';
import {
  buildInitialForm,
  emptyMasters,
  formFromCharacter,
  formToRequest,
  type CharacterFormState,
} from './features/characters/characterFormModel';
import { isAdmin, isStaff } from './features/members/memberRules';
import { WorkspaceLayout } from './layout/WorkspaceLayout';
import { errorText } from './utils/errors';

const TOKEN_KEY = 'loho.accessToken';

export default function App() {
  const booted = useRef(false);
  const [booting, setBooting] = useState(true);
  const [busy, setBusy] = useState(false);
  const [token, setToken] = useState<string | null>(() => localStorage.getItem(TOKEN_KEY));
  const [member, setMember] = useState<Member | null>(null);
  const [masters, setMasters] = useState<Masters | null>(null);
  const [characters, setCharacters] = useState<CharacterProfile[]>([]);
  const [pendingCharacters, setPendingCharacters] = useState<CharacterProfile[]>([]);
  const [view, setView] = useState<View>('characters');
  const [message, setMessage] = useState<Message>(null);
  const [authMode, setAuthMode] = useState<AuthMode>('login');
  const [authEmail, setAuthEmail] = useState('');
  const [authName, setAuthName] = useState('');
  const [authPassword, setAuthPassword] = useState('');
  const [form, setForm] = useState<CharacterFormState>(() => buildInitialForm());
  const [editingId, setEditingId] = useState<string | null>(null);
  const [reviewReasons, setReviewReasons] = useState<Record<string, string>>({});
  const [openNavSections, setOpenNavSections] = useState<Record<NavSection, boolean>>({
    characters: true,
    library: true,
    admin: true,
  });

  const baseSlotUsed = useMemo(
    () => characters.filter((character) => character.slotType === 'BASE' && character.status !== 'ARCHIVED').length,
    [characters],
  );
  const pendingReviewCount = pendingCharacters.length;

  useEffect(() => {
    if (booted.current) {
      return;
    }
    booted.current = true;

    api
      .refresh()
      .then((session) => handleSession(session, 'info'))
      .catch(() => clearSession())
      .finally(() => setBooting(false));
  }, []);

  useEffect(() => {
    if (!masters) {
      return;
    }
    setForm((current) => (current.raceCode ? current : buildInitialForm(masters)));
  }, [masters]);

  async function handleSession(session: AuthResponse, tone: MessageTone = 'success') {
    localStorage.setItem(TOKEN_KEY, session.accessToken);
    setToken(session.accessToken);
    setMember(session.member);
    await loadWorkspace(session.accessToken, session.member);
    setMessage({ tone, text: `${session.member.displayName} 계정으로 접속했습니다.` });
  }

  function clearSession() {
    localStorage.removeItem(TOKEN_KEY);
    setToken(null);
    setMember(null);
    setMasters(null);
    setCharacters([]);
    setPendingCharacters([]);
    setView('characters');
  }

  async function loadWorkspace(nextToken = token, nextMember = member) {
    if (!nextToken || !nextMember) {
      return;
    }

    const [nextMasters, myCharacters] = await Promise.all([
      api.masters(nextToken),
      api.myCharacters(nextToken),
    ]);
    setMasters(nextMasters);
    setCharacters(myCharacters);

    if (isStaff(nextMember)) {
      setPendingCharacters(await api.pendingCharacters(nextToken));
    } else {
      setPendingCharacters([]);
    }
  }

  async function runTask(task: () => Promise<void>, successText?: string) {
    setBusy(true);
    setMessage(null);
    try {
      await task();
      if (successText) {
        setMessage({ tone: 'success', text: successText });
      }
    } catch (error) {
      setMessage({ tone: 'error', text: errorText(error) });
    } finally {
      setBusy(false);
    }
  }

  async function submitAuth(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    await runTask(async () => {
      const session =
        authMode === 'login'
          ? await api.login(authEmail, authPassword)
          : await api.register(authEmail, authName, authPassword);
      await handleSession(session);
      setAuthPassword('');
    });
  }

  async function logout() {
    await runTask(async () => {
      try {
        await api.logout();
      } finally {
        clearSession();
      }
    }, '로그아웃했습니다.');
  }

  async function refreshAll() {
    await runTask(async () => {
      await loadWorkspace();
    }, '최신 데이터를 불러왔습니다.');
  }

  async function saveCharacter(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!token) {
      return;
    }
    await runTask(async () => {
      const request = formToRequest(form);
      if (editingId) {
        await api.updateCharacter(token, editingId, request);
      } else {
        await api.createCharacter(token, request);
      }
      await loadWorkspace();
      setForm(buildInitialForm(masters ?? emptyMasters));
      setEditingId(null);
      setView('characters');
    }, editingId ? '캐릭터 프로필을 수정했습니다.' : '캐릭터 프로필을 생성했습니다.');
  }

  async function uploadPortrait(file: File) {
    if (!token) {
      throw new Error('로그인이 필요합니다.');
    }

    setBusy(true);
    setMessage(null);
    try {
      const image = await api.uploadImage(token, file);
      setMessage({ tone: 'success', text: '포트레이트를 업로드했습니다.' });
      return image;
    } catch (error) {
      setMessage({ tone: 'error', text: errorText(error) });
      throw error;
    } finally {
      setBusy(false);
    }
  }

  function startNewCharacter() {
    setEditingId(null);
    setForm(buildInitialForm(masters ?? emptyMasters));
    setView('make');
  }

  function startEditCharacter(character: CharacterProfile) {
    setEditingId(character.id);
    setForm(formFromCharacter(character));
    setView('make');
  }

  async function submitCharacter(characterId: string) {
    if (!token) {
      return;
    }
    await runTask(async () => {
      await api.submitCharacter(token, characterId);
      await loadWorkspace();
    }, '승인 요청을 보냈습니다.');
  }

  async function requestCharacterDeletion(characterId: string) {
    if (!token) {
      return;
    }
    await runTask(async () => {
      await api.requestCharacterDeletion(token, characterId);
      await loadWorkspace();
    }, '캐릭터를 삭제 대기 상태로 옮겼습니다.');
  }

  async function restoreCharacterDeletion(characterId: string) {
    if (!token) {
      return;
    }
    await runTask(async () => {
      await api.restoreCharacterDeletion(token, characterId);
      await loadWorkspace();
    }, '캐릭터를 복구했습니다.');
  }

  async function approveCharacter(characterId: string) {
    if (!token) {
      return;
    }
    await runTask(async () => {
      await api.approveCharacter(token, characterId);
      await loadWorkspace();
    }, '프로필을 승인했습니다.');
  }

  async function rejectCharacter(characterId: string) {
    if (!token) {
      return;
    }
    await runTask(async () => {
      await api.rejectCharacter(token, characterId, reviewReasons[characterId] ?? '');
      await loadWorkspace();
      setReviewReasons((current) => {
        const next = { ...current };
        delete next[characterId];
        return next;
      });
    }, '프로필을 반려했습니다.');
  }

  if (booting) {
    return <LoadingScreen />;
  }

  if (!member || !token) {
    return (
      <AuthPanel
        busy={busy}
        email={authEmail}
        message={message}
        mode={authMode}
        name={authName}
        password={authPassword}
        onEmailChange={setAuthEmail}
        onModeChange={setAuthMode}
        onNameChange={setAuthName}
        onPasswordChange={setAuthPassword}
        onSubmit={submitAuth}
      />
    );
  }

  return (
    <WorkspaceLayout
      busy={busy}
      member={member}
      message={message}
      openSections={openNavSections}
      pendingReviewCount={pendingReviewCount}
      title={viewTitle(view, editingId)}
      view={view}
      onLogout={logout}
      onRefresh={refreshAll}
      onToggleSection={(section) =>
        setOpenNavSections((current) => ({ ...current, [section]: !current[section] }))
      }
      onViewChange={setView}
    >
      {view === 'characters' && (
        <CharacterList
          characters={characters}
          limit={member.characterSlotLimit}
          used={baseSlotUsed}
          busy={busy}
          onCreate={startNewCharacter}
          onEdit={startEditCharacter}
          onSubmit={submitCharacter}
          onRequestDeletion={requestCharacterDeletion}
          onRestoreDeletion={restoreCharacterDeletion}
        />
      )}

      {view === 'make' && (
        <CharacterForm
          busy={busy}
          editing={editingId !== null}
          form={form}
          masters={masters ?? emptyMasters}
          onCancel={() => {
            setEditingId(null);
            setForm(buildInitialForm(masters ?? emptyMasters));
            setView('characters');
          }}
          onChange={setForm}
          onPortraitUpload={uploadPortrait}
          onSubmit={saveCharacter}
        />
      )}

      {view === 'review' && (
        <ReviewQueue
          busy={busy}
          pendingCharacters={pendingCharacters}
          reviewReasons={reviewReasons}
          onApprove={approveCharacter}
          onReject={rejectCharacter}
          onReasonChange={(characterId, reason) =>
            setReviewReasons((current) => ({ ...current, [characterId]: reason }))
          }
        />
      )}

      {view === 'sheet-lookup' && (
        <SheetLookupPanel
          characters={characters}
          onOpenItems={() => setView('item-lookup')}
          onOpenPrefixes={() => setView('prefix-lookup')}
          onOpenTalents={() => setView('talent-lookup')}
        />
      )}

      {view === 'talent-lookup' && <TalentLookupPanel classGroups={masters?.classGroups ?? []} token={token} />}

      {view === 'item-lookup' && <ItemLookupPanel token={token} />}

      {view === 'prefix-lookup' && <PrefixEffectLookupPanel token={token} />}

      {view === 'prefix-submit' && (
        <PrefixEffectSubmitPanel
          classGroups={masters?.classGroups ?? []}
          races={masters?.races ?? []}
          subclasses={masters?.subclasses ?? []}
          token={token}
        />
      )}

      {view === 'prefix-review' && isAdmin(member) && (
        <PrefixEffectReviewPanel
          classGroups={masters?.classGroups ?? []}
          races={masters?.races ?? []}
          subclasses={masters?.subclasses ?? []}
          token={token}
        />
      )}

      {view === 'talent-import' && <TalentImportPanel token={token} />}

      {view === 'item-import' && <ItemImportPanel token={token} />}
    </WorkspaceLayout>
  );
}

function viewTitle(view: View, editingId: string | null) {
  if (view === 'make') {
    return editingId ? '캐릭터 프로필 수정' : '캐릭터메이크';
  }
  if (view === 'review') {
    return '승인 대기열';
  }
  if (view === 'sheet-lookup') {
    return '시트 자료실';
  }
  if (view === 'talent-lookup') {
    return '특기 자료실';
  }
  if (view === 'item-lookup') {
    return '아이템 자료실';
  }
  if (view === 'prefix-lookup') {
    return '프리픽스드 자료실';
  }
  if (view === 'prefix-submit') {
    return '프리픽스드 신청';
  }
  if (view === 'prefix-review') {
    return '프리픽스드 검토';
  }
  if (view === 'talent-import') {
    return '특기 임포트';
  }
  if (view === 'item-import') {
    return '아이템 임포트';
  }
  return '내 캐릭터';
}
