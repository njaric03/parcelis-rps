<script>
import { locationApi } from '../api.js'
import { truckAccessLabels } from '../labels.js'
import LocationMap from '../components/LocationMap.vue'

export default {
  components: { LocationMap },
  // Bez id-a forma dodaje novu lokaciju, a sa id-em menja postojeću.
  props: { id: { type: String, default: null } },
  data() {
    return {
      location: { name: '', area: null, price: null, truckAccess: 'UNKNOWN', latitude: null, longitude: null, note: '' },
      error: '',
      truckAccessLabels,
    }
  },
  computed: {
    // Karta crta tačku tek kad je mesto izabrano.
    pickedLocations() {
      return this.location.latitude === null ? [] : [this.location]
    },
  },
  async mounted() {
    if (!this.id) return
    try {
      this.location = await locationApi.getById(this.id)
    } catch (e) {
      this.error = e.message
    }
  },
  methods: {
    pickPlace({ lat, lng }) {
      this.location = { ...this.location, latitude: lat, longitude: lng }
    },
    async save() {
      // Prazno polje je prazan tekst, a backend očekuje null.
      const data = { ...this.location, area: this.location.area || null, price: this.location.price || null }
      try {
        await (this.id ? locationApi.update(this.id, data) : locationApi.create(data))
        this.$router.push('/lokacije')
      } catch (e) {
        this.error = e.message
      }
    },
    async remove() {
      if (!confirm('Obrisati lokaciju?')) return
      try {
        await locationApi.delete(this.id)
        this.$router.push('/lokacije')
      } catch (e) {
        this.error = e.message
      }
    },
  },
}
</script>

<template>
  <RouterLink to="/lokacije">&larr; Lokacije</RouterLink>
  <h1 class="my-3">{{ id ? 'Izmena lokacije' : 'Nova lokacija' }}</h1>

  <form style="max-width: 720px" @submit.prevent="save">
    <div class="mb-3">
      <label class="form-label" for="name">Naziv</label>
      <input id="name" v-model="location.name" class="form-control" required maxlength="200" />
    </div>
    <div class="row mb-3">
      <div class="col">
        <label class="form-label" for="area">Površina, m²</label>
        <input id="area" v-model="location.area" class="form-control" type="number" min="1" max="999999999" />
      </div>
      <div class="col">
        <label class="form-label" for="price">Cena, EUR</label>
        <input id="price" v-model="location.price" class="form-control" type="number" min="1" max="999999999" />
      </div>
      <div class="col">
        <label class="form-label" for="truckAccess">Pristup za kamione</label>
        <select id="truckAccess" v-model="location.truckAccess" class="form-select">
          <option v-for="(label, value) in truckAccessLabels" :key="value" :value="value">{{ label }}</option>
        </select>
      </div>
    </div>
    <p class="form-label">Mesto na karti (kliknite da ga označite)</p>
    <LocationMap :locations="pickedLocations" pickable @pick="pickPlace" />
    <div class="mb-3">
      <label class="form-label" for="note">Napomena</label>
      <textarea id="note" v-model="location.note" class="form-control" rows="3" maxlength="1000"></textarea>
    </div>

    <div v-if="error" class="alert alert-danger">{{ error }}</div>
    <button class="btn btn-primary me-2">Sačuvaj</button>
    <button v-if="id" type="button" class="btn btn-outline-danger" @click="remove">Obriši lokaciju</button>
  </form>
</template>
