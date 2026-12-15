<script>
import { caseFileApi } from '../api.js'

export default {
  // Bez id-a forma otvara nov predmet, a sa id-em menja postojeći.
  props: { id: { type: String, default: null } },
  data() {
    return {
      caseFile: { name: '', client: '', minArea: null, maxPrice: null, truckAccessRequired: true, note: '' },
      error: '',
    }
  },
  async mounted() {
    if (!this.id) return
    try {
      this.caseFile = await caseFileApi.getById(this.id)
    } catch (e) {
      this.error = e.message
    }
  },
  methods: {
    async save() {
      // Prazno polje je prazan tekst, a backend očekuje null.
      const data = {
        ...this.caseFile,
        minArea: this.caseFile.minArea || null,
        maxPrice: this.caseFile.maxPrice || null,
      }
      try {
        const saved = this.id ? await caseFileApi.update(this.id, data) : await caseFileApi.create(data)
        this.$router.push(`/predmeti/${saved.id}`)
      } catch (e) {
        this.error = e.message
      }
    },
    async remove() {
      if (!confirm('Obrisati predmet?')) return
      try {
        await caseFileApi.delete(this.id)
        this.$router.push('/predmeti')
      } catch (e) {
        this.error = e.message
      }
    },
  },
}
</script>

<template>
  <RouterLink :to="id ? `/predmeti/${id}` : '/predmeti'">&larr; {{ id ? 'Predmet' : 'Predmeti' }}</RouterLink>
  <h1 class="my-3">{{ id ? 'Izmena predmeta' : 'Novi predmet' }}</h1>

  <form style="max-width: 720px" @submit.prevent="save">
    <div class="mb-3">
      <label class="form-label" for="name">Naziv</label>
      <input id="name" v-model="caseFile.name" class="form-control" required maxlength="200" />
    </div>
    <div class="mb-3">
      <label class="form-label" for="client">Klijent</label>
      <input id="client" v-model="caseFile.client" class="form-control" required maxlength="200" />
    </div>
    <div class="row mb-3">
      <div class="col">
        <label class="form-label" for="minArea">Najmanja površina, m²</label>
        <input id="minArea" v-model="caseFile.minArea" class="form-control" type="number" min="1" max="999999999" />
      </div>
      <div class="col">
        <label class="form-label" for="maxPrice">Najviša cena, EUR</label>
        <input id="maxPrice" v-model="caseFile.maxPrice" class="form-control" type="number" min="1" max="999999999" />
      </div>
      <div class="col">
        <label class="form-label" for="truckAccess">Pristup za kamione</label>
        <select id="truckAccess" v-model="caseFile.truckAccessRequired" class="form-select">
          <option :value="true">Potreban</option>
          <option :value="false">Nije uslov</option>
        </select>
      </div>
    </div>
    <div class="mb-3">
      <label class="form-label" for="note">Napomena</label>
      <textarea id="note" v-model="caseFile.note" class="form-control" rows="3" maxlength="1000"></textarea>
    </div>

    <div v-if="error" class="alert alert-danger">{{ error }}</div>
    <button class="btn btn-primary me-2">Sačuvaj</button>
    <button v-if="id" type="button" class="btn btn-outline-danger" @click="remove">Obriši predmet</button>
  </form>
</template>
