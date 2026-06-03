'use client';

import { useAuth } from '@/lib/auth';
import { formatDate, statusLabel, wateringBadge } from '@/lib/format';
import { ApiError } from '@garden/api-client';
import type {
  GardenResponse,
  PlantOrigin,
  PlantSummaryResponse,
  ReminderResponse,
  SpeciesSummaryResponse,
} from '@garden/types';
import { useCallback, useEffect, useState } from 'react';

const today = () => new Date().toISOString().slice(0, 10);

export function Dashboard() {
  const { api, user, logout } = useAuth();

  const [gardens, setGardens] = useState<GardenResponse[]>([]);
  const [plants, setPlants] = useState<PlantSummaryResponse[]>([]);
  const [reminders, setReminders] = useState<ReminderResponse[]>([]);
  const [species, setSpecies] = useState<SpeciesSummaryResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [busyPlantId, setBusyPlantId] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    setError(null);
    try {
      const [g, p, r, s] = await Promise.all([
        api.gardens.list(),
        api.plants.list(),
        api.reminders.list('PENDENTE'),
        api.species.list(),
      ]);
      setGardens(g);
      setPlants(p);
      setReminders(r);
      setSpecies(s);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Falha ao carregar os dados.');
    } finally {
      setLoading(false);
    }
  }, [api]);

  useEffect(() => {
    void refresh();
  }, [refresh]);

  async function water(plant: PlantSummaryResponse) {
    setBusyPlantId(plant.id);
    try {
      await api.waterings.log(plant.id, { clientId: crypto.randomUUID() });
      await refresh();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Não foi possível registrar a rega.');
    } finally {
      setBusyPlantId(null);
    }
  }

  async function completeReminder(id: string) {
    try {
      await api.reminders.complete(id);
      await refresh();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Não foi possível concluir o lembrete.');
    }
  }

  const wateringReminders = reminders.filter((r) => r.type === 'REGA');

  return (
    <>
      <div className="topbar">
        <h1>🌱 Garden Care Flow</h1>
        <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
          <span style={{ fontSize: 14 }}>{user?.name}</span>
          <button className="btn ghost" onClick={logout}>
            Sair
          </button>
        </div>
      </div>

      <div className="container">
        {error && <div className="card" style={{ borderColor: 'var(--red-600)' }}><p className="error" style={{ margin: 0 }}>{error}</p></div>}

        {loading ? (
          <p className="muted">Carregando…</p>
        ) : (
          <>
            <RemindersCard reminders={wateringReminders} onComplete={completeReminder} />

            {gardens.length === 0 ? (
              <Onboarding onCreated={refresh} />
            ) : (
              <>
                <PlantsCard plants={plants} busyPlantId={busyPlantId} onWater={water} />
                <AddPlantCard gardens={gardens} species={species} onCreated={refresh} />
                <GardensCard gardens={gardens} onCreated={refresh} />
              </>
            )}
          </>
        )}
      </div>
    </>
  );
}

function RemindersCard({
  reminders,
  onComplete,
}: {
  reminders: ReminderResponse[];
  onComplete: (id: string) => void;
}) {
  if (reminders.length === 0) {
    return (
      <div className="card">
        <strong>Tudo em dia 🎉</strong>
        <p className="muted" style={{ margin: '4px 0 0' }}>Nenhuma rega pendente no momento.</p>
      </div>
    );
  }
  return (
    <div className="card">
      <strong>💧 Regas pendentes</strong>
      {reminders.map((r) => {
        const badge = wateringBadge(r.triggerAt);
        return (
          <div className="plant" key={r.id}>
            <div>
              <span className={`badge ${badge.tone}`}>{badge.label}</span>
              <div className="plant-meta">Disparo: {formatDate(r.triggerAt)}</div>
            </div>
            <button className="btn secondary" onClick={() => onComplete(r.id)}>
              Concluir
            </button>
          </div>
        );
      })}
    </div>
  );
}

function PlantsCard({
  plants,
  busyPlantId,
  onWater,
}: {
  plants: PlantSummaryResponse[];
  busyPlantId: string | null;
  onWater: (plant: PlantSummaryResponse) => void;
}) {
  return (
    <>
      <div className="section-title">Minhas plantas</div>
      <div className="card">
        {plants.length === 0 ? (
          <p className="muted" style={{ margin: 0 }}>Nenhuma planta ainda. Adicione a primeira abaixo.</p>
        ) : (
          plants.map((plant) => {
            const badge = wateringBadge(plant.nextWateringAt);
            return (
              <div className="plant" key={plant.id}>
                <div>
                  <strong>{plant.nickname}</strong>{' '}
                  <span className="badge muted">{statusLabel(plant.status)}</span>
                  <div className="plant-meta">
                    {plant.speciesCommonName} · colheita prevista {formatDate(plant.expectedHarvestDate)}
                  </div>
                </div>
                <div style={{ textAlign: 'right' }}>
                  <span className={`badge ${badge.tone}`}>{badge.label}</span>
                  <div style={{ marginTop: 6 }}>
                    <button
                      className="btn"
                      onClick={() => onWater(plant)}
                      disabled={busyPlantId === plant.id}
                    >
                      {busyPlantId === plant.id ? '…' : '💧 Regar'}
                    </button>
                  </div>
                </div>
              </div>
            );
          })
        )}
      </div>
    </>
  );
}

function Onboarding({ onCreated }: { onCreated: () => void }) {
  return (
    <>
      <div className="card">
        <strong>Bem-vindo! 🌿</strong>
        <p className="muted" style={{ marginBottom: 0 }}>
          Para começar, crie sua primeira horta. Depois você poderá adicionar plantas e
          acompanhar regas e colheitas.
        </p>
      </div>
      <GardensCard gardens={[]} onCreated={onCreated} />
    </>
  );
}

function GardensCard({
  gardens,
  onCreated,
}: {
  gardens: GardenResponse[];
  onCreated: () => void;
}) {
  const { api } = useAuth();
  const [name, setName] = useState('');
  const [type, setType] = useState<GardenResponse['type']>('CANTEIRO');
  const [saving, setSaving] = useState(false);
  const [err, setErr] = useState<string | null>(null);

  async function create(e: React.FormEvent) {
    e.preventDefault();
    setSaving(true);
    setErr(null);
    try {
      await api.gardens.create({ name, type });
      setName('');
      onCreated();
    } catch (e2) {
      setErr(e2 instanceof ApiError ? e2.message : 'Falha ao criar horta.');
    } finally {
      setSaving(false);
    }
  }

  return (
    <>
      <div className="section-title">Hortas</div>
      <div className="card">
        {gardens.map((g) => (
          <div className="plant" key={g.id}>
            <div>
              <strong>{g.name}</strong>
              <div className="plant-meta">{g.type.toLowerCase()}</div>
            </div>
          </div>
        ))}
        <form onSubmit={create} className="row" style={{ marginTop: gardens.length ? 12 : 0, alignItems: 'end' }}>
          <div style={{ flex: 2 }}>
            <label htmlFor="garden-name">Nova horta</label>
            <input
              id="garden-name"
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="Ex: Canteiro da varanda"
              required
            />
          </div>
          <div>
            <label htmlFor="garden-type">Tipo</label>
            <select id="garden-type" value={type} onChange={(e) => setType(e.target.value as GardenResponse['type'])}>
              <option value="VASO">Vaso</option>
              <option value="CANTEIRO">Canteiro</option>
              <option value="ESTUFA">Estufa</option>
              <option value="OUTRO">Outro</option>
            </select>
          </div>
          <div style={{ flex: 0, minWidth: 120 }}>
            <button className="btn" type="submit" disabled={saving || !name}>
              {saving ? '…' : 'Criar'}
            </button>
          </div>
        </form>
        {err && <p className="error">{err}</p>}
      </div>
    </>
  );
}

function AddPlantCard({
  gardens,
  species,
  onCreated,
}: {
  gardens: GardenResponse[];
  species: SpeciesSummaryResponse[];
  onCreated: () => void;
}) {
  const { api } = useAuth();
  const [gardenId, setGardenId] = useState(gardens[0]?.id ?? '');
  const [speciesId, setSpeciesId] = useState(species[0]?.id ?? '');
  const [plantingDate, setPlantingDate] = useState(today());
  const [origin, setOrigin] = useState<PlantOrigin>('SEED');
  const [saving, setSaving] = useState(false);
  const [err, setErr] = useState<string | null>(null);

  // Mantém selects válidos quando os dados chegam.
  useEffect(() => {
    if (!gardenId && gardens[0]) setGardenId(gardens[0].id);
  }, [gardens, gardenId]);
  useEffect(() => {
    if (!speciesId && species[0]) setSpeciesId(species[0].id);
  }, [species, speciesId]);

  async function create(e: React.FormEvent) {
    e.preventDefault();
    setSaving(true);
    setErr(null);
    try {
      await api.plants.create({ gardenId, speciesId, plantingDate, origin });
      onCreated();
    } catch (e2) {
      setErr(e2 instanceof ApiError ? e2.message : 'Falha ao adicionar planta.');
    } finally {
      setSaving(false);
    }
  }

  if (species.length === 0) {
    return (
      <>
        <div className="section-title">Adicionar planta</div>
        <div className="card">
          <p className="muted" style={{ margin: 0 }}>
            Nenhuma espécie no catálogo. Rode as migrations (seed) da API para popular o catálogo.
          </p>
        </div>
      </>
    );
  }

  return (
    <>
      <div className="section-title">Adicionar planta</div>
      <div className="card">
        <form onSubmit={create}>
          <div className="row">
            <div>
              <label htmlFor="plant-species">Espécie</label>
              <select id="plant-species" value={speciesId} onChange={(e) => setSpeciesId(e.target.value)}>
                {species.map((s) => (
                  <option key={s.id} value={s.id}>
                    {s.commonName}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label htmlFor="plant-garden">Horta</label>
              <select id="plant-garden" value={gardenId} onChange={(e) => setGardenId(e.target.value)}>
                {gardens.map((g) => (
                  <option key={g.id} value={g.id}>
                    {g.name}
                  </option>
                ))}
              </select>
            </div>
          </div>
          <div className="row">
            <div>
              <label htmlFor="plant-date">Data de plantio</label>
              <input
                id="plant-date"
                type="date"
                value={plantingDate}
                max={today()}
                onChange={(e) => setPlantingDate(e.target.value)}
              />
            </div>
            <div>
              <label htmlFor="plant-origin">Origem</label>
              <select id="plant-origin" value={origin} onChange={(e) => setOrigin(e.target.value as PlantOrigin)}>
                <option value="SEED">Semente</option>
                <option value="SEEDLING">Muda</option>
              </select>
            </div>
          </div>
          <button className="btn" type="submit" disabled={saving || !gardenId || !speciesId} style={{ marginTop: 16 }}>
            {saving ? 'Adicionando…' : 'Adicionar planta'}
          </button>
          {err && <p className="error">{err}</p>}
        </form>
      </div>
    </>
  );
}
