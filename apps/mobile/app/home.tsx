import { ApiError } from '@garden/api-client';
import type {
  GardenResponse,
  PlantOrigin,
  PlantSummaryResponse,
  ReminderResponse,
  SpeciesSummaryResponse,
} from '@garden/types';
import { useCallback, useEffect, useState } from 'react';
import {
  RefreshControl,
  ScrollView,
  StyleSheet,
  Text,
  TouchableOpacity,
  View,
} from 'react-native';
import { Badge, Card, colors } from '../components/ui';
import { useAuth } from '../lib/auth';
import { formatDate, statusLabel, wateringBadge } from '../lib/format';
import { uuid } from '../lib/id';
import { registerForPush } from '../lib/push';

const today = () => new Date().toISOString().slice(0, 10);

export default function HomeScreen() {
  const { api, user, logout } = useAuth();

  const [gardens, setGardens] = useState<GardenResponse[]>([]);
  const [plants, setPlants] = useState<PlantSummaryResponse[]>([]);
  const [reminders, setReminders] = useState<ReminderResponse[]>([]);
  const [species, setSpecies] = useState<SpeciesSummaryResponse[]>([]);
  const [selectedGarden, setSelectedGarden] = useState<string | null>(null);
  const [selectedSpecies, setSelectedSpecies] = useState<string | null>(null);
  const [origin, setOrigin] = useState<PlantOrigin>('SEED');
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [busyPlant, setBusyPlant] = useState<string | null>(null);
  const [adding, setAdding] = useState(false);
  const [error, setError] = useState<string | null>(null);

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
      setSelectedGarden((prev) => prev ?? g[0]?.id ?? null);
      setSelectedSpecies((prev) => prev ?? s[0]?.id ?? null);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Falha ao carregar os dados.');
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }, [api]);

  useEffect(() => {
    void refresh();
    void registerForPush(api);
  }, [refresh, api]);

  async function water(plant: PlantSummaryResponse) {
    setBusyPlant(plant.id);
    try {
      await api.waterings.log(plant.id, { clientId: uuid() });
      await refresh();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Não foi possível registrar a rega.');
    } finally {
      setBusyPlant(null);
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

  async function createFirstGarden() {
    try {
      const garden = await api.gardens.create({ name: 'Minha horta', type: 'CANTEIRO' });
      setSelectedGarden(garden.id);
      await refresh();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Não foi possível criar a horta.');
    }
  }

  async function addPlant() {
    if (!selectedGarden || !selectedSpecies) return;
    setAdding(true);
    try {
      await api.plants.create({
        gardenId: selectedGarden,
        speciesId: selectedSpecies,
        plantingDate: today(),
        origin,
      });
      await refresh();
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Não foi possível adicionar a planta.');
    } finally {
      setAdding(false);
    }
  }

  const wateringReminders = reminders.filter((r) => r.type === 'REGA');

  return (
    <ScrollView
      contentContainerStyle={styles.container}
      refreshControl={
        <RefreshControl
          refreshing={refreshing}
          onRefresh={() => {
            setRefreshing(true);
            void refresh();
          }}
          tintColor={colors.green600}
        />
      }
    >
      <View style={styles.headerRow}>
        <Text style={styles.hello}>Olá, {user?.name?.split(' ')[0] ?? 'jardineiro'} 👋</Text>
        <TouchableOpacity onPress={() => void logout()}>
          <Text style={styles.logout}>Sair</Text>
        </TouchableOpacity>
      </View>

      {error && (
        <Card>
          <Text style={styles.error}>{error}</Text>
        </Card>
      )}

      {loading ? (
        <Text style={styles.muted}>Carregando…</Text>
      ) : (
        <>
          <Card>
            <Text style={styles.cardTitle}>💧 Regas pendentes</Text>
            {wateringReminders.length === 0 ? (
              <Text style={styles.muted}>Tudo em dia por aqui 🎉</Text>
            ) : (
              wateringReminders.map((r) => {
                const badge = wateringBadge(r.triggerAt);
                return (
                  <View key={r.id} style={styles.row}>
                    <Badge label={badge.label} tone={badge.tone} />
                    <TouchableOpacity onPress={() => completeReminder(r.id)}>
                      <Text style={styles.link}>Concluir</Text>
                    </TouchableOpacity>
                  </View>
                );
              })
            )}
          </Card>

          {gardens.length === 0 ? (
            <Card>
              <Text style={styles.cardTitle}>Bem-vindo! 🌿</Text>
              <Text style={styles.muted}>Crie sua primeira horta para começar.</Text>
              <TouchableOpacity style={styles.button} onPress={createFirstGarden}>
                <Text style={styles.buttonText}>Criar minha primeira horta</Text>
              </TouchableOpacity>
            </Card>
          ) : (
            <>
              <Text style={styles.sectionTitle}>Minhas plantas</Text>
              {plants.length === 0 ? (
                <Card>
                  <Text style={styles.muted}>Nenhuma planta ainda. Adicione abaixo.</Text>
                </Card>
              ) : (
                plants.map((plant) => {
                  const badge = wateringBadge(plant.nextWateringAt);
                  return (
                    <Card key={plant.id}>
                      <View style={styles.row}>
                        <View style={{ flex: 1 }}>
                          <Text style={styles.plantName}>{plant.nickname}</Text>
                          <Text style={styles.muted}>
                            {plant.speciesCommonName} · colheita {formatDate(plant.expectedHarvestDate)}
                          </Text>
                          <View style={{ flexDirection: 'row', gap: 6, marginTop: 6 }}>
                            <Badge label={statusLabel(plant.status)} tone="muted" />
                            <Badge label={badge.label} tone={badge.tone} />
                          </View>
                        </View>
                        <TouchableOpacity
                          style={[styles.button, busyPlant === plant.id && styles.buttonDisabled]}
                          onPress={() => water(plant)}
                          disabled={busyPlant === plant.id}
                        >
                          <Text style={styles.buttonText}>{busyPlant === plant.id ? '…' : '💧 Regar'}</Text>
                        </TouchableOpacity>
                      </View>
                    </Card>
                  );
                })
              )}

              <Text style={styles.sectionTitle}>Adicionar planta</Text>
              <Card>
                {species.length === 0 ? (
                  <Text style={styles.muted}>Catálogo de espécies vazio. Rode o seed da API.</Text>
                ) : (
                  <>
                    <Text style={styles.label}>Espécie</Text>
                    <ScrollView horizontal showsHorizontalScrollIndicator={false} style={{ marginBottom: 8 }}>
                      {species.map((s) => (
                        <Chip
                          key={s.id}
                          label={s.commonName}
                          active={selectedSpecies === s.id}
                          onPress={() => setSelectedSpecies(s.id)}
                        />
                      ))}
                    </ScrollView>

                    {gardens.length > 1 && (
                      <>
                        <Text style={styles.label}>Horta</Text>
                        <ScrollView horizontal showsHorizontalScrollIndicator={false} style={{ marginBottom: 8 }}>
                          {gardens.map((g) => (
                            <Chip
                              key={g.id}
                              label={g.name}
                              active={selectedGarden === g.id}
                              onPress={() => setSelectedGarden(g.id)}
                            />
                          ))}
                        </ScrollView>
                      </>
                    )}

                    <Text style={styles.label}>Origem</Text>
                    <View style={{ flexDirection: 'row', gap: 8, marginBottom: 8 }}>
                      <Chip label="Semente" active={origin === 'SEED'} onPress={() => setOrigin('SEED')} />
                      <Chip label="Muda" active={origin === 'SEEDLING'} onPress={() => setOrigin('SEEDLING')} />
                    </View>

                    <TouchableOpacity
                      style={[styles.button, adding && styles.buttonDisabled]}
                      onPress={addPlant}
                      disabled={adding}
                    >
                      <Text style={styles.buttonText}>{adding ? 'Adicionando…' : 'Adicionar planta'}</Text>
                    </TouchableOpacity>
                  </>
                )}
              </Card>
            </>
          )}
        </>
      )}
    </ScrollView>
  );
}

function Chip({ label, active, onPress }: { label: string; active: boolean; onPress: () => void }) {
  return (
    <TouchableOpacity
      onPress={onPress}
      style={[styles.chip, active ? styles.chipActive : null]}
    >
      <Text style={[styles.chipText, active ? styles.chipTextActive : null]}>{label}</Text>
    </TouchableOpacity>
  );
}

const styles = StyleSheet.create({
  container: { padding: 16 },
  headerRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 12,
  },
  hello: { fontSize: 18, fontWeight: '800', color: colors.slate900 },
  logout: { color: colors.green700, fontWeight: '600' },
  cardTitle: { fontSize: 15, fontWeight: '700', marginBottom: 8, color: colors.slate900 },
  sectionTitle: {
    fontSize: 12,
    fontWeight: '700',
    textTransform: 'uppercase',
    letterSpacing: 0.5,
    color: colors.slate600,
    marginTop: 8,
    marginBottom: 6,
  },
  row: { flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', gap: 12, marginVertical: 4 },
  plantName: { fontSize: 16, fontWeight: '700', color: colors.slate900 },
  muted: { color: colors.slate400, fontSize: 14 },
  label: { fontSize: 13, fontWeight: '600', color: colors.slate600, marginBottom: 4, marginTop: 4 },
  link: { color: colors.green700, fontWeight: '600' },
  button: {
    backgroundColor: colors.green600,
    borderRadius: 8,
    paddingVertical: 10,
    paddingHorizontal: 14,
    alignItems: 'center',
    marginTop: 8,
  },
  buttonDisabled: { opacity: 0.6 },
  buttonText: { color: colors.white, fontWeight: '700' },
  chip: {
    borderWidth: 1,
    borderColor: colors.slate200,
    backgroundColor: colors.white,
    borderRadius: 999,
    paddingVertical: 8,
    paddingHorizontal: 14,
    marginRight: 8,
  },
  chipActive: { backgroundColor: colors.green600, borderColor: colors.green600 },
  chipText: { color: colors.slate600, fontWeight: '600' },
  chipTextActive: { color: colors.white },
  error: { color: colors.red600, fontSize: 13 },
});
