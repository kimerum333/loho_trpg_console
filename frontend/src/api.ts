import type {
  AuthResponse,
  CharacterClassGroup,
  CharacterProfile,
  Creed,
  ImageAsset,
  Item,
  ItemImportPreview,
  ItemImportResult,
  Masters,
  PrefixEffect,
  PrefixEffectFormPayload,
  PrefixEffectSubmission,
  Race,
  SaveCharacterProfileRequest,
  Subclass,
  Talent,
  TalentImportPreview,
  TalentImportResult,
} from './types';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? '/api';

type RequestOptions = {
  method?: string;
  token?: string | null;
  body?: unknown;
};

type ErrorBody = {
  message?: string;
  error?: string;
};

export class ApiError extends Error {
  readonly status: number;

  constructor(status: number, message: string) {
    super(message);
    this.status = status;
  }
}

async function request<T>(path: string, options: RequestOptions = {}): Promise<T> {
  const headers = new Headers();
  if (options.body !== undefined) {
    headers.set('Content-Type', 'application/json');
  }
  if (options.token) {
    headers.set('Authorization', `Bearer ${options.token}`);
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    method: options.method ?? 'GET',
    credentials: 'include',
    headers,
    body: options.body === undefined ? undefined : JSON.stringify(options.body),
  });

  if (!response.ok) {
    let errorBody: ErrorBody | null = null;
    try {
      errorBody = (await response.json()) as ErrorBody;
    } catch {
      errorBody = null;
    }
    throw new ApiError(response.status, errorBody?.message ?? errorBody?.error ?? 'request failed');
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return (await response.json()) as T;
}

async function multipartRequest<T>(path: string, token: string, file: File): Promise<T> {
  const formData = new FormData();
  formData.set('file', file);

  const response = await fetch(`${API_BASE_URL}${path}`, {
    method: 'POST',
    credentials: 'include',
    headers: {
      Authorization: `Bearer ${token}`,
    },
    body: formData,
  });

  if (!response.ok) {
    let errorBody: ErrorBody | null = null;
    try {
      errorBody = (await response.json()) as ErrorBody;
    } catch {
      errorBody = null;
    }
    throw new ApiError(response.status, errorBody?.message ?? errorBody?.error ?? 'request failed');
  }

  return (await response.json()) as T;
}

async function multipartFilesRequest<T>(path: string, token: string, files: File[]): Promise<T> {
  const formData = new FormData();
  for (const file of files) {
    formData.append('files', file);
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    method: 'POST',
    credentials: 'include',
    headers: {
      Authorization: `Bearer ${token}`,
    },
    body: formData,
  });

  if (!response.ok) {
    let errorBody: ErrorBody | null = null;
    try {
      errorBody = (await response.json()) as ErrorBody;
    } catch {
      errorBody = null;
    }
    throw new ApiError(response.status, errorBody?.message ?? errorBody?.error ?? 'request failed');
  }

  return (await response.json()) as T;
}

export const api = {
  login(email: string, password: string) {
    return request<AuthResponse>('/auth/login', {
      method: 'POST',
      body: { email, password },
    });
  },

  register(email: string, displayName: string, password: string) {
    return request<AuthResponse>('/auth/register', {
      method: 'POST',
      body: { email, displayName, password },
    });
  },

  refresh() {
    return request<AuthResponse>('/auth/refresh', { method: 'POST' });
  },

  logout() {
    return request<void>('/auth/logout', { method: 'POST' });
  },

  async uploadImage(token: string, file: File) {
    return multipartRequest<ImageAsset>('/images', token, file);
  },

  talentImportDryRun(token: string, file: File) {
    return multipartRequest<TalentImportPreview>('/admin/talent-imports/dry-run', token, file);
  },

  talentImport(token: string, file: File) {
    return multipartRequest<TalentImportResult>('/admin/talent-imports', token, file);
  },

  itemImportDryRun(token: string, files: File[]) {
    return multipartFilesRequest<ItemImportPreview>('/admin/item-imports/dry-run', token, files);
  },

  itemImport(token: string, files: File[]) {
    return multipartFilesRequest<ItemImportResult>('/admin/item-imports', token, files);
  },

  talents(token: string) {
    return request<Talent[]>('/talents', { token });
  },

  items(token: string) {
    return request<Item[]>('/items', { token });
  },

  prefixEffects(token: string) {
    return request<PrefixEffect[]>('/items/prefix-effects', { token });
  },

  submitPrefixEffect(token: string, body: PrefixEffectFormPayload) {
    return request<PrefixEffectSubmission>('/prefix-effect-submissions', {
      method: 'POST',
      token,
      body,
    });
  },

  myPrefixSubmissions(token: string) {
    return request<PrefixEffectSubmission[]>('/prefix-effect-submissions/mine', { token });
  },

  adminPrefixSubmissions(token: string) {
    return request<PrefixEffectSubmission[]>('/admin/prefix-effects/submissions', { token });
  },

  approvePrefixSubmission(token: string, submissionId: string, body: PrefixEffectFormPayload) {
    return request<PrefixEffectSubmission>(`/admin/prefix-effects/submissions/${submissionId}/approve`, {
      method: 'POST',
      token,
      body,
    });
  },

  rejectPrefixSubmission(token: string, submissionId: string, reason: string) {
    return request<PrefixEffectSubmission>(`/admin/prefix-effects/submissions/${submissionId}/reject`, {
      method: 'POST',
      token,
      body: { reason },
    });
  },

  createPrefixEffect(token: string, body: PrefixEffectFormPayload) {
    return request<PrefixEffect>('/admin/prefix-effects', {
      method: 'POST',
      token,
      body,
    });
  },

  async masters(token: string): Promise<Masters> {
    const [races, classGroups, subclasses, creeds] = await Promise.all([
      request<Race[]>('/character-masters/races', { token }),
      request<CharacterClassGroup[]>('/character-masters/class-groups', { token }),
      request<Subclass[]>('/character-masters/subclasses', { token }),
      request<Creed[]>('/character-masters/creeds', { token }),
    ]);

    return { races, classGroups, subclasses, creeds };
  },

  myCharacters(token: string) {
    return request<CharacterProfile[]>('/characters/mine', { token });
  },

  pendingCharacters(token: string) {
    return request<CharacterProfile[]>('/characters/pending-review', { token });
  },

  createCharacter(token: string, body: SaveCharacterProfileRequest) {
    return request<CharacterProfile>('/characters', {
      method: 'POST',
      token,
      body,
    });
  },

  updateCharacter(token: string, characterId: string, body: SaveCharacterProfileRequest) {
    return request<CharacterProfile>(`/characters/${characterId}`, {
      method: 'PUT',
      token,
      body,
    });
  },

  submitCharacter(token: string, characterId: string) {
    return request<CharacterProfile>(`/characters/${characterId}/submit`, {
      method: 'POST',
      token,
    });
  },

  approveCharacter(token: string, characterId: string) {
    return request<CharacterProfile>(`/characters/${characterId}/approve`, {
      method: 'POST',
      token,
    });
  },

  rejectCharacter(token: string, characterId: string, reason: string) {
    return request<CharacterProfile>(`/characters/${characterId}/reject`, {
      method: 'POST',
      token,
      body: { reason },
    });
  },

  requestCharacterDeletion(token: string, characterId: string) {
    return request<CharacterProfile>(`/characters/${characterId}/delete-request`, {
      method: 'POST',
      token,
    });
  },

  restoreCharacterDeletion(token: string, characterId: string) {
    return request<CharacterProfile>(`/characters/${characterId}/restore-deletion`, {
      method: 'POST',
      token,
    });
  },
};
