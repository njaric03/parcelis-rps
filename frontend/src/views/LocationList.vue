<script setup>
import { onMounted, ref } from 'vue'
import { locationApi } from '../api.js'
import { currentUser } from '../auth.js'
import { formatArea, formatPrice } from '../format.js'
import { truckAccessLabels } from '../labels.js'
import LocationMap from '../components/LocationMap.vue'

const locations = ref(null)
const error = ref('')

onMounted(async () => {
  try {
    locations.value = await locationApi.findAll()
  } catch (e) {
    error.value = e.message
  }
})
</script>

<template>
  <div class="page-header">
    <h1>Lokacije</h1>
    <RouterLink v-if="currentUser.isAnalyst" to="/lokacije/nova" class="button primary">Nova lokacija</RouterLink>
  </div>

  <p v-if="error" class="error" role="alert">{{ error }}</p>
  <template v-else-if="locations">
    <LocationMap :locations="locations" />
    <table>
      <thead>
        <tr>
          <th>Lokacija</th>
          <th class="number">Površina</th>
          <th class="number">Cena</th>
          <th>Pristup</th>
          <th>Napomena</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="location in locations" :key="location.id">
          <td>
            <RouterLink v-if="currentUser.isAnalyst" :to="`/lokacije/${location.id}/izmena`" class="row-link">
              {{ location.name }}
            </RouterLink>
            <b v-else>{{ location.name }}</b>
          </td>
          <td class="number">{{ formatArea(location.area) }}</td>
          <td class="number">{{ formatPrice(location.price) }}</td>
          <td>{{ truckAccessLabels[location.truckAccess] }}</td>
          <td class="muted">{{ location.note }}</td>
        </tr>
      </tbody>
    </table>
  </template>
</template>

<style scoped>
table {
  margin-top: 1.25rem;
}
</style>
