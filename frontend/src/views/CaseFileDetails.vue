<script setup>
import { computed, onMounted, ref } from 'vue'
import { caseFileApi, locationApi } from '../api.js'
import { currentUser } from '../auth.js'
import { formatArea, formatDate, formatPrice } from '../format.js'
import { statusLabels } from '../labels.js'
import CandidateTable from '../components/CandidateTable.vue'
import ReviewForm from '../components/ReviewForm.vue'
import StatusHistory from '../components/StatusHistory.vue'

const props = defineProps({ id: { type: String, required: true } })

const caseFile = ref(null)
const locations = ref([])
const selectedLocationId = ref(null)
const error = ref('')

// Isto proverava i server; ovde se samo odlučuje koja se dugmad prikazuju.
const editable = computed(() =>
  caseFile.value.status === 'IN_PREPARATION' && caseFile.value.analystUsername === currentUser.username)
const reviewable = computed(() => caseFile.value.status === 'IN_REVIEW' && currentUser.isReviewer)

const lastChange = computed(() => caseFile.value.statusChanges.at(-1))
const availableLocations = computed(() =>
  locations.value.filter((location) =>
    !caseFile.value.candidates.some((candidate) => candidate.locationId === location.id)))

/** Svaki poziv vraća ceo predmet, pa se strana osvežava na isti način posle svake radnje. */
async function showResult(request) {
  error.value = ''
  try {
    caseFile.value = await request
  } catch (e) {
    error.value = e.message
  }
}

async function addCandidate() {
  await showResult(caseFileApi.addCandidate(props.id, selectedLocationId.value))
  selectedLocationId.value = null
}

function printReport() {
  window.print()
}

onMounted(async () => {
  await showResult(caseFileApi.findById(props.id))
  if (caseFile.value && editable.value) {
    locations.value = await locationApi.findAll()
  }
})
</script>

<template>
  <RouterLink to="/predmeti" class="back-link no-print">&larr; Predmeti</RouterLink>
  <p v-if="error" class="error" role="alert">{{ error }}</p>

  <template v-if="caseFile">
    <div class="page-header">
      <div>
        <h1>{{ caseFile.name }}</h1>
        <p class="muted">
          {{ caseFile.client }}, vodi {{ caseFile.analystName }}. <b>{{ statusLabels[caseFile.status] }}</b>
        </p>
      </div>
      <button v-if="editable" class="button primary no-print" :disabled="caseFile.candidates.length === 0"
              @click="showResult(caseFileApi.sendToReview(id))">
        Pošalji na pregled
      </button>
      <button v-if="caseFile.status === 'APPROVED'" class="button primary no-print" @click="printReport">
        Štampaj izveštaj
      </button>
    </div>

    <p v-if="caseFile.status === 'IN_PREPARATION' && lastChange" class="notice">
      <b>Vraćeno na doradu.</b> {{ lastChange.comment }}
    </p>
    <p v-if="caseFile.status === 'APPROVED'" class="notice success">
      <b>Odobreno.</b> {{ lastChange.changedBy }}, {{ formatDate(lastChange.changedAt) }}.
      Podaci o lokacijama su isti kao kad je predmet poslat na pregled.
    </p>

    <dl class="requirements">
      <div>
        <dt>Površina, najmanje</dt>
        <dd>{{ caseFile.minArea === null ? 'Nije uslov' : formatArea(caseFile.minArea) }}</dd>
      </div>
      <div>
        <dt>Cena, najviše</dt>
        <dd>{{ caseFile.maxPrice === null ? 'Nije uslov' : formatPrice(caseFile.maxPrice) }}</dd>
      </div>
      <div>
        <dt>Pristup za kamione</dt>
        <dd>{{ caseFile.truckAccessRequired ? 'Potreban' : 'Nije uslov' }}</dd>
      </div>
      <RouterLink v-if="editable" :to="`/predmeti/${id}/izmena`" class="link-button no-print">
        Izmeni predmet
      </RouterLink>
      <p v-if="caseFile.note">{{ caseFile.note }}</p>
    </dl>

    <p v-if="caseFile.candidates.length === 0" class="muted">Predmet još nema lokacija.</p>
    <CandidateTable v-else :case-file="caseFile" :editable="editable"
                    @remove="(locationId) => showResult(caseFileApi.removeCandidate(id, locationId))" />

    <form v-if="editable && availableLocations.length > 0" class="add-candidate no-print"
          @submit.prevent="addCandidate">
      <select v-model="selectedLocationId" aria-label="Lokacija" required>
        <option :value="null" disabled>Izaberite lokaciju</option>
        <option v-for="location in availableLocations" :key="location.id" :value="location.id">
          {{ location.name }}
        </option>
      </select>
      <button class="button">Dodaj lokaciju</button>
    </form>

    <div class="columns">
      <ReviewForm v-if="reviewable" @approve="(comment) => showResult(caseFileApi.approve(id, comment))"
                  @return-for-changes="(comment) => showResult(caseFileApi.returnForChanges(id, comment))" />
      <StatusHistory v-if="caseFile.statusChanges.length > 0" :status-changes="caseFile.statusChanges" />
    </div>
  </template>
</template>

<style scoped>
.requirements {
  display: grid;
  grid-template-columns: repeat(3, 1fr) auto;
  align-items: end;
  gap: 0.75rem 2rem;
  margin: 0 0 1.5rem;
  padding-block: 0.9rem;
  border-block: 1px solid var(--line);
}

.requirements dt {
  color: var(--muted);
  font-size: 0.8125rem;
}

.requirements dd {
  margin: 0;
  font-size: 1.1875rem;
  font-weight: 600;
}

.requirements p {
  grid-column: 1 / -1;
  margin: 0;
}

.add-candidate {
  display: flex;
  gap: 0.6rem;
  margin-top: 1rem;
}

.add-candidate select {
  width: 24rem;
}

.columns {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 2.5rem;
  margin-top: 2rem;
}
</style>
