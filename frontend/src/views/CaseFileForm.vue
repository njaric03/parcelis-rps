<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { caseFileApi } from '../api.js'

// Bez id-a forma otvara nov predmet, a sa id-em menja postojeći.
const props = defineProps({ id: { type: String, default: null } })

const router = useRouter()
const caseFile = ref({ name: '', client: '', minArea: null, maxPrice: null, truckAccessRequired: true, note: '' })
const error = ref('')

onMounted(async () => {
  if (!props.id) return
  try {
    caseFile.value = await caseFileApi.findById(props.id)
  } catch (e) {
    error.value = e.message
  }
})

async function save() {
  // Prazno polje je prazan tekst, a backend očekuje null.
  const data = { ...caseFile.value, minArea: caseFile.value.minArea || null, maxPrice: caseFile.value.maxPrice || null }
  try {
    const saved = props.id ? await caseFileApi.update(props.id, data) : await caseFileApi.create(data)
    router.push(`/predmeti/${saved.id}`)
  } catch (e) {
    error.value = e.message
  }
}

async function remove() {
  if (!confirm('Obrisati predmet?')) return
  try {
    await caseFileApi.delete(props.id)
    router.push('/predmeti')
  } catch (e) {
    error.value = e.message
  }
}
</script>

<template>
  <RouterLink :to="id ? `/predmeti/${id}` : '/predmeti'" class="back-link">
    &larr; {{ id ? 'Predmet' : 'Predmeti' }}
  </RouterLink>
  <div class="page-header">
    <h1>{{ id ? 'Izmena predmeta' : 'Novi predmet' }}</h1>
  </div>

  <form class="form" @submit.prevent="save">
    <label>Naziv <input v-model="caseFile.name" required maxlength="200" /></label>
    <label>Klijent <input v-model="caseFile.client" required maxlength="200" /></label>
    <div class="three-columns">
      <label>Najmanja površina, m² <input v-model="caseFile.minArea" type="number" min="1" max="999999999" /></label>
      <label>Najviša cena, EUR <input v-model="caseFile.maxPrice" type="number" min="1" max="999999999" /></label>
      <label>
        Pristup za kamione
        <select v-model="caseFile.truckAccessRequired">
          <option :value="true">Potreban</option>
          <option :value="false">Nije uslov</option>
        </select>
      </label>
    </div>
    <label>Napomena <textarea v-model="caseFile.note" rows="3" maxlength="1000"></textarea></label>

    <p v-if="error" class="error" role="alert">{{ error }}</p>
    <div class="actions">
      <button class="button primary">Sačuvaj</button>
      <button v-if="id" type="button" class="button danger" @click="remove">Obriši predmet</button>
    </div>
  </form>
</template>
