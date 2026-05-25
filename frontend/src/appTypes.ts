export type View = 'characters' | 'make' | 'review';
export type NavSection = 'characters' | 'admin';
export type AuthMode = 'login' | 'register';
export type MessageTone = 'success' | 'error' | 'info';
export type Message = { tone: MessageTone; text: string } | null;
