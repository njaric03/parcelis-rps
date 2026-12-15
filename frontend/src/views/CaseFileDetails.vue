<script>
import { caseFileApi, locationApi } from '../api.js'
import { currentUser } from '../auth.js'
import { formatArea, formatDate, formatPrice } from '../format.js'
import { statusLabels } from '../labels.js'
import CandidateTable from '../components/CandidateTable.vue'
import ReviewForm from '../components/ReviewForm.vue'
import StatusHistory from '../components/StatusHistory.vue'

export default {
  components: { CandidateTable, ReviewForm, StatusHistory },
  props: { id: { type: String, required: true } },
  data() {
    return { caseFile: null, locations: [], selectedLocationId: null, error: '', statusLabels }
  },
  computed: {
    // Isto proverava i server; ovde se samo odlučuje koja se dugmad prikazuju.
    editable() {
      return this.caseFile.status === 'IN_PREPARATION' && this.caseFile.analystUsername === currentUser.username
    },
    reviewable() {
      return this.caseFile.status === 'IN_REVIEW' && currentUser.isReviewer
    },
    lastChange() {
      return this.caseFile.statusChanges.at(-1)
    },
    availableLocations() {
      return this.locations.filter((location) =>
        !this.caseFile.candidates.some((candidate) => candidate.locationId === location.id))
    },
  },
  async mounted() {
    await this.showResult(caseFileApi.getById(this.id))
    if (this.caseFile && this.editable) {
      this.locations = await locationApi.getAll()
    }
  },
  methods: {
    formatArea,
    formatDate,
    formatPrice,
    /** Svaki poziv vraća ceo predmet, pa se strana osvežava na isti način posle svake radnje. */
    async showResult(request) {
      this.error = ''
      try {
        this.caseFile = await request
      } catch (e) {
        this.error = e.message
      }
    },
    async addCandidate() {
      await this.showResult(caseFileApi.addCandidate(this.id, this.selectedLocationId))
      this.selectedLocationId = null
    },
    removeCandidate(locationId) {
      this.showResult(caseFileApi.removeCandidate(this.id, locationId))
    },
    sendToReview() {
      this.showResult(caseFileApi.sendToReview(this.id))
    },
    approve(comment) {
      this.showResult(caseFileApi.approve(this.id, comment))
    },
    returnForChanges(comment) {
      this.showResult(caseFileApi.returnForChanges(this.id, comment))
    },
    printReport() {
      window.print()
    },
  },
}
</script>

<template>
  <RouterLink to="/predmeti" class="d-print-none">&larr; Predmeti</RouterLink>
  <div v-if="error" class="alert alert-danger mt-3">{{ error }}</div>

  <template v-if="caseFile">
    <div class="d-flex justify-content-between align-items-end my-3">
      <div>
        <h1>{{ caseFile.name }}</h1>
        <div class="text-secondary">
          {{ caseFile.client }}, vodi {{ caseFile.analystName }}.
          <span class="badge text-bg-secondary">{{ statusLabels[caseFile.status] }}</span>
        </div>
      </div>
      <button v-if="editable" class="btn btn-primary d-print-none" :disabled="caseFile.candidates.length === 0"
              @click="sendToReview">
        Pošalji na pregled
      </button>
      <button v-if="caseFile.status === 'APPROVED'" class="btn btn-primary d-print-none" @click="printReport">
        Štampaj izveštaj
      </button>
    </div>

    <div v-if="caseFile.status === 'IN_PREPARATION' && lastChange" class="alert alert-warning">
      <b>Vraćeno na doradu.</b> {{ lastChange.comment }}
    </div>
    <div v-if="caseFile.status === 'APPROVED'" class="alert alert-success">
      <b>Odobreno.</b> {{ lastChange.changedBy }}, {{ formatDate(lastChange.changedAt) }}.
      Podaci o lokacijama su isti kao kad je predmet poslat na pregled.
    </div>

    <div class="row border-top border-bottom py-2 mb-3">
      <div class="col">
        <div class="small text-secondary">Površina, najmanje</div>
        <b>{{ caseFile.minArea === null ? 'Nije uslov' : formatArea(caseFile.minArea) }}</b>
      </div>
      <div class="col">
        <div class="small text-secondary">Cena, najviše</div>
        <b>{{ caseFile.maxPrice === null ? 'Nije uslov' : formatPrice(caseFile.maxPrice) }}</b>
      </div>
      <div class="col">
        <div class="small text-secondary">Pristup za kamione</div>
        <b>{{ caseFile.truckAccessRequired ? 'Potreban' : 'Nije uslov' }}</b>
      </div>
      <div v-if="editable" class="col-auto align-self-center d-print-none">
        <RouterLink :to="`/predmeti/${id}/izmena`">Izmeni predmet</RouterLink>
      </div>
    </div>
    <p v-if="caseFile.note">{{ caseFile.note }}</p>

    <p v-if="caseFile.candidates.length === 0" class="text-secondary">Predmet još nema lokacija.</p>
    <CandidateTable v-else :case-file="caseFile" :editable="editable"
                    @remove="removeCandidate" />

    <form v-if="editable && availableLocations.length > 0" class="d-flex gap-2 d-print-none"
          @submit.prevent="addCandidate">
      <select v-model="selectedLocationId" class="form-select w-auto" required>
        <option :value="null" disabled>Izaberite lokaciju</option>
        <option v-for="location in availableLocations" :key="location.id" :value="location.id">
          {{ location.name }}
        </option>
      </select>
      <button class="btn btn-outline-primary">Dodaj lokaciju</button>
    </form>

    <div class="row mt-4">
      <div v-if="reviewable" class="col">
        <ReviewForm @approve="approve" @return-for-changes="returnForChanges" />
      </div>
      <div v-if="caseFile.statusChanges.length > 0" class="col">
        <StatusHistory :status-changes="caseFile.statusChanges" />
      </div>
    </div>
  </template>
</template>
