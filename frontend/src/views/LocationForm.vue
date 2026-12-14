<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { locationApi } from '../api.js'
import { truckAccessLabels } from '../labels.js'
import LocationMap from '../components/LocationMap.vue'

// Bez id-a forma dodaje novu lokaciju, a sa id-em menja postojeću.
const props = defineProps({ id: { type: String, default: null } })

const router = useRouter()
const location = ref({
  name: '', area: null, price: null, truckAccess: 'UNKNOWN', latitude: null, longitude: null, note: '',
})
const error = ref('')

// Karta crta tačku tek kad je mesto izabrano.
const pickedLocations = computed(() => (location.value.latitude === null ? [] : [location.value]))

onMounted(async () => {
  if (!props.id) return
  try {
    location.value = await locationApi.findById(props.id)
  } catch (e) {
    error.value = e.message
  }
})

function pickPlace({ lat, lng }) {
  location.value = { ...location.value, latitude: lat, longitude: lng }
}

async function save() {
  // Prazno polje je prazan tekst, a backend očekuje null.
  const data = { ...location.value, area: location.value.area || null, price: location.value.price || null }
  try {
    await (props.id ? locationApi.update(props.id, data) : locationApi.create(data))
    router.push('/lokacije')
  } catch (e) {
    error.value = e.message
  }
}

async function remove() {
  if (!confirm('Obrisati lokaciju?')) return
  try {
    await locationApi.delete(props.id)
    router.push('/lokacije')
  } catch (e) {
    error.value = e.message
  }
}
</script>

<template>
  <RouterLink to="/lokacije" class="back-link">&larr; Lokacije</RouterLink>
  <div class="page-header">
    <h1>{{ id ? 'Izmena lokacije' : 'Nova lokacija' }}</h1>
  </div>

  <form class="form" @submit.prevent="save">
    <label>Naziv <input v-model="location.name" required maxlength="200" /></label>
    <div class="three-columns">
      <label>Površina, m² <input v-model="location.area" type="number" min="1" max="999999999" /></label>
      <label>Cena, EUR <input v-model="location.price" type="number" min="1" max="999999999" /></label>
      <label>
        Pristup za kamione
        <select v-model="location.truckAccess">
          <option v-for="(label, value) in truckAccessLabels" :key="value" :value="value">{{ label }}</option>
        </select>
      </label>
    </div>
    <div class="field">
      Mesto na karti <span class="muted">(kliknite da ga označite)</span>
      <LocationMap :locations="pickedLocations" pickable @pick="pickPlace" />
    </div>
    <label>Napomena <textarea v-model="location.note" rows="3" maxlength="1000"></textarea></label>

    <p v-if="error" class="error" role="alert">{{ error }}</p>
    <div class="actions">
      <button class="button primary">Sačuvaj</button>
      <button v-if="id" type="button" class="button danger" @click="remove">Obriši lokaciju</button>
    </div>
  </form>
</template>
