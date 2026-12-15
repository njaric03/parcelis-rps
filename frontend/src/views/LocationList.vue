<script>
import { locationApi } from '../api.js'
import { currentUser } from '../auth.js'
import { formatArea, formatPrice } from '../format.js'
import { truckAccessLabels } from '../labels.js'
import LocationMap from '../components/LocationMap.vue'

export default {
  components: { LocationMap },
  data() {
    return { locations: null, error: '', currentUser, truckAccessLabels }
  },
  async mounted() {
    try {
      this.locations = await locationApi.getAll()
    } catch (e) {
      this.error = e.message
    }
  },
  methods: { formatArea, formatPrice },
}
</script>

<template>
  <div class="d-flex justify-content-between align-items-center mb-3">
    <h1>Lokacije</h1>
    <RouterLink v-if="currentUser.isAnalyst" to="/lokacije/nova" class="btn btn-primary">Nova lokacija</RouterLink>
  </div>

  <div v-if="error" class="alert alert-danger">{{ error }}</div>
  <template v-else-if="locations">
    <LocationMap :locations="locations" />
    <table class="table table-hover">
      <thead>
        <tr>
          <th>Lokacija</th>
          <th class="text-end">Površina</th>
          <th class="text-end">Cena</th>
          <th>Pristup</th>
          <th>Napomena</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="location in locations" :key="location.id">
          <td>
            <RouterLink v-if="currentUser.isAnalyst" :to="`/lokacije/${location.id}/izmena`">
              {{ location.name }}
            </RouterLink>
            <template v-else>{{ location.name }}</template>
          </td>
          <td class="text-end">{{ formatArea(location.area) }}</td>
          <td class="text-end">{{ formatPrice(location.price) }}</td>
          <td>{{ truckAccessLabels[location.truckAccess] }}</td>
          <td class="text-secondary">{{ location.note }}</td>
        </tr>
      </tbody>
    </table>
  </template>
</template>
