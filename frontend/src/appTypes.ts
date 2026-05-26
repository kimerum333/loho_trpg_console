export type View =
  | 'characters'
  | 'make'
  | 'sheet-lookup'
  | 'talent-lookup'
  | 'item-lookup'
  | 'prefix-lookup'
  | 'review'
  | 'talent-import'
  | 'item-import';
export type NavSection = 'characters' | 'library' | 'admin';
export type AuthMode = 'login' | 'register';
export type MessageTone = 'success' | 'error' | 'info';
export type Message = { tone: MessageTone; text: string } | null;
