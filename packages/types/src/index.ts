// Tipos compartilhados entre web e mobile. Espelham os DTOs da API (apps/api).

export type GardenType = 'VASO' | 'CANTEIRO' | 'ESTUFA' | 'OUTRO';

export type PlantOrigin = 'SEED' | 'SEEDLING';

export type PlantStatus =
  | 'SEMEADA'
  | 'GERMINANDO'
  | 'EM_CRESCIMENTO'
  | 'PRONTA_COLHEITA'
  | 'COLHIDA'
  | 'MORTA';

export type ReminderType =
  | 'REGA'
  | 'ADUBACAO'
  | 'TRANSPLANTE'
  | 'COLHEITA'
  | 'INSPECAO_PRAGAS';

export type ReminderStatus = 'PENDENTE' | 'ENVIADO' | 'CONCLUIDO';

export type DevicePlatform = 'ANDROID' | 'IOS' | 'WEB';

// ---- Auth ----
export interface UserResponse {
  id: string;
  name: string;
  email: string;
  timezone: string;
  locale: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
  user: UserResponse;
}

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
  timezone?: string;
  locale?: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

// ---- Hortas ----
export interface GardenResponse {
  id: string;
  name: string;
  location?: string | null;
  type: GardenType;
  createdAt: string;
}

export interface CreateGardenRequest {
  name: string;
  location?: string;
  type: GardenType;
}

// ---- Espécies ----
export interface SpeciesSummaryResponse {
  id: string;
  commonName: string;
  scientificName?: string | null;
  wateringsPerWeek: number;
  avgHarvestDays: number;
  needsTransplant: boolean;
}

export interface SpeciesResponse extends SpeciesSummaryResponse {
  idealSoilType?: string | null;
  phMin?: number | null;
  phMax?: number | null;
  plantingDepthCm?: number | null;
  spacingCm?: number | null;
  avgGerminationDays: number;
  transplantOffsetDays?: number | null;
  transplantInstructions?: string | null;
  pestTips?: string | null;
  fertilizingTips?: string | null;
  soilPreparationSteps?: string | null;
}

export interface SoilPreparationResponse {
  speciesId: string;
  commonName: string;
  idealSoilType?: string | null;
  phMin?: number | null;
  phMax?: number | null;
  plantingDepthCm?: number | null;
  spacingCm?: number | null;
  steps?: string | null;
}

// ---- Plantas ----
export interface PlantSummaryResponse {
  id: string;
  nickname: string;
  gardenId: string;
  speciesId: string;
  speciesCommonName: string;
  status: PlantStatus;
  plantingDate: string;
  expectedHarvestDate?: string | null;
  lastWateredAt?: string | null;
  nextWateringAt?: string | null;
}

export interface PlantDetailResponse {
  id: string;
  nickname: string;
  gardenId: string;
  gardenName: string;
  speciesId: string;
  speciesCommonName: string;
  plantingDate: string;
  origin: PlantOrigin;
  expectedGerminationDate?: string | null;
  expectedHarvestDate?: string | null;
  expectedTransplantDate?: string | null;
  needsTransplant: boolean;
  status: PlantStatus;
  wateringFrequencyDays?: number | null;
  wateringPreferredTime?: string | null;
  wateringActive?: boolean | null;
  lastWateredAt?: string | null;
  nextWateringAt?: string | null;
  createdAt: string;
}

export interface CreatePlantRequest {
  gardenId: string;
  speciesId: string;
  nickname?: string;
  plantingDate: string; // YYYY-MM-DD
  origin: PlantOrigin;
  needsTransplant?: boolean;
}

export interface UpdatePlantRequest {
  nickname?: string;
  status?: PlantStatus;
  needsTransplant?: boolean;
}

// ---- Regas ----
export interface WateringLogResponse {
  id: string;
  plantInstanceId: string;
  wateredAt: string;
  amountMl?: number | null;
  notes?: string | null;
}

export interface LogWateringRequest {
  wateredAt?: string;
  amountMl?: number;
  notes?: string;
  clientId?: string;
}

// ---- Lembretes ----
export interface ReminderResponse {
  id: string;
  type: ReminderType;
  plantInstanceId?: string | null;
  triggerAt: string;
  status: ReminderStatus;
  recurring: boolean;
  recurrenceRule?: string | null;
}

// ---- Cuidados ----
export interface NoteResponse {
  id: string;
  plantInstanceId: string;
  title: string;
  content?: string | null;
  createdAt: string;
}

export interface CreateNoteRequest {
  title: string;
  content?: string;
}

export interface PestIssueResponse {
  id: string;
  plantInstanceId: string;
  occurredAt: string;
  description: string;
  pestType?: string | null;
  actionTaken?: string | null;
}

export interface CreatePestIssueRequest {
  occurredAt?: string;
  description: string;
  pestType?: string;
  actionTaken?: string;
}

// ---- Notificações ----
export interface RegisterDeviceTokenRequest {
  token: string;
  platform: DevicePlatform;
}

// ---- Erros ----
export interface ApiErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  fieldErrors?: Record<string, string>;
}
