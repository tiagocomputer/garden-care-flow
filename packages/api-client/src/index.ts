import type {
  AuthResponse,
  CreateGardenRequest,
  CreateNoteRequest,
  CreatePestIssueRequest,
  CreatePlantRequest,
  GardenResponse,
  LogWateringRequest,
  LoginRequest,
  NoteResponse,
  PestIssueResponse,
  PlantDetailResponse,
  PlantSummaryResponse,
  RegisterDeviceTokenRequest,
  RegisterRequest,
  ReminderResponse,
  ReminderStatus,
  SoilPreparationResponse,
  SpeciesResponse,
  SpeciesSummaryResponse,
  UpdatePlantRequest,
  WateringLogResponse,
} from '@garden/types';

export class ApiError extends Error {
  status: number;
  body: unknown;

  constructor(status: number, message: string, body: unknown) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.body = body;
  }
}

export interface ApiClientOptions {
  baseUrl: string;
  /** Retorna o access token atual (ou null se não autenticado). */
  getToken?: () => string | null | undefined | Promise<string | null | undefined>;
  /** Chamado quando a API responde 401. */
  onUnauthorized?: () => void;
}

export function createApiClient(options: ApiClientOptions) {
  const { baseUrl, getToken, onUnauthorized } = options;

  async function request<T>(method: string, path: string, body?: unknown): Promise<T> {
    const headers: Record<string, string> = { Accept: 'application/json' };
    if (body !== undefined) {
      headers['Content-Type'] = 'application/json';
    }
    const token = getToken ? await getToken() : null;
    if (token) {
      headers['Authorization'] = `Bearer ${token}`;
    }

    const response = await fetch(`${baseUrl}${path}`, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined,
    });

    if (response.status === 401) {
      onUnauthorized?.();
    }

    const text = await response.text();
    const parsed = text ? JSON.parse(text) : undefined;

    if (!response.ok) {
      const message =
        parsed && typeof parsed === 'object' && 'message' in parsed
          ? String((parsed as { message: unknown }).message)
          : `Erro ${response.status}`;
      throw new ApiError(response.status, message, parsed);
    }

    return parsed as T;
  }

  return {
    auth: {
      register: (data: RegisterRequest) => request<AuthResponse>('POST', '/v1/auth/register', data),
      login: (data: LoginRequest) => request<AuthResponse>('POST', '/v1/auth/login', data),
      refresh: (refreshToken: string) =>
        request<AuthResponse>('POST', '/v1/auth/refresh', { refreshToken }),
    },
    gardens: {
      list: () => request<GardenResponse[]>('GET', '/v1/gardens'),
      create: (data: CreateGardenRequest) => request<GardenResponse>('POST', '/v1/gardens', data),
    },
    species: {
      list: (search?: string) =>
        request<SpeciesSummaryResponse[]>(
          'GET',
          `/v1/plant-species${search ? `?search=${encodeURIComponent(search)}` : ''}`,
        ),
      get: (id: string) => request<SpeciesResponse>('GET', `/v1/plant-species/${id}`),
      soilPreparation: (id: string) =>
        request<SoilPreparationResponse>('GET', `/v1/plant-species/${id}/soil-preparation`),
    },
    plants: {
      list: (gardenId?: string) =>
        request<PlantSummaryResponse[]>(
          'GET',
          `/v1/plants${gardenId ? `?gardenId=${gardenId}` : ''}`,
        ),
      create: (data: CreatePlantRequest) => request<PlantDetailResponse>('POST', '/v1/plants', data),
      get: (id: string) => request<PlantDetailResponse>('GET', `/v1/plants/${id}`),
      update: (id: string, data: UpdatePlantRequest) =>
        request<PlantDetailResponse>('PATCH', `/v1/plants/${id}`, data),
    },
    waterings: {
      list: (plantId: string) =>
        request<WateringLogResponse[]>('GET', `/v1/plants/${plantId}/waterings`),
      log: (plantId: string, data: LogWateringRequest) =>
        request<WateringLogResponse>('POST', `/v1/plants/${plantId}/waterings`, data),
    },
    reminders: {
      list: (status?: ReminderStatus) =>
        request<ReminderResponse[]>('GET', `/v1/reminders${status ? `?status=${status}` : ''}`),
      complete: (id: string) => request<ReminderResponse>('POST', `/v1/reminders/${id}/complete`),
    },
    notes: {
      list: (plantId: string) => request<NoteResponse[]>('GET', `/v1/plants/${plantId}/notes`),
      create: (plantId: string, data: CreateNoteRequest) =>
        request<NoteResponse>('POST', `/v1/plants/${plantId}/notes`, data),
    },
    pestIssues: {
      list: (plantId: string) =>
        request<PestIssueResponse[]>('GET', `/v1/plants/${plantId}/pest-issues`),
      create: (plantId: string, data: CreatePestIssueRequest) =>
        request<PestIssueResponse>('POST', `/v1/plants/${plantId}/pest-issues`, data),
    },
    notifications: {
      registerDeviceToken: (data: RegisterDeviceTokenRequest) =>
        request<void>('POST', '/v1/notifications/device-tokens', data),
    },
  };
}

export type ApiClient = ReturnType<typeof createApiClient>;
