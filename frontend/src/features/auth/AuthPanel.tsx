import { FormEvent } from 'react';
import { LogIn, ShieldCheck, UserPlus } from 'lucide-react';
import type { AuthMode, Message } from '../../appTypes';
import { MessageBar } from '../../components/MessageBar';

type AuthPanelProps = {
  busy: boolean;
  email: string;
  mode: AuthMode;
  name: string;
  password: string;
  message: Message;
  onEmailChange: (email: string) => void;
  onModeChange: (mode: AuthMode) => void;
  onNameChange: (name: string) => void;
  onPasswordChange: (password: string) => void;
  onSubmit: (event: FormEvent<HTMLFormElement>) => void;
};

export function AuthPanel({
  busy,
  email,
  mode,
  name,
  password,
  message,
  onEmailChange,
  onModeChange,
  onNameChange,
  onPasswordChange,
  onSubmit,
}: AuthPanelProps) {
  return (
    <main className="auth-page">
      <section className="auth-panel">
        <div className="auth-brand">
          <div className="brand-mark">
            <ShieldCheck size={24} />
          </div>
          <div>
            <h1>Loho TRPG Console</h1>
            <p>상시 플레이 팀 운영 콘솔</p>
          </div>
        </div>

        <div className="segmented">
          <button className={mode === 'login' ? 'active' : ''} type="button" onClick={() => onModeChange('login')}>
            <LogIn size={16} />
            로그인
          </button>
          <button className={mode === 'register' ? 'active' : ''} type="button" onClick={() => onModeChange('register')}>
            <UserPlus size={16} />
            가입
          </button>
        </div>

        <form className="auth-form" onSubmit={onSubmit}>
          <label>
            이메일
            <input
              autoComplete="email"
              type="email"
              value={email}
              onChange={(event) => onEmailChange(event.target.value)}
              required
            />
          </label>
          {mode === 'register' && (
            <label>
              표시 이름
              <input
                autoComplete="name"
                value={name}
                onChange={(event) => onNameChange(event.target.value)}
                required
              />
            </label>
          )}
          <label>
            비밀번호
            <input
              autoComplete={mode === 'login' ? 'current-password' : 'new-password'}
              minLength={8}
              type="password"
              value={password}
              onChange={(event) => onPasswordChange(event.target.value)}
              required
            />
          </label>
          <button className="primary-button" disabled={busy} type="submit">
            {mode === 'login' ? <LogIn size={17} /> : <UserPlus size={17} />}
            {mode === 'login' ? '로그인' : '가입'}
          </button>
        </form>
        {message && <MessageBar message={message} />}
      </section>
    </main>
  );
}
