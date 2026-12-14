<script setup>
import { formatArea, formatPrice } from '../format.js'
import { truckAccessLabels } from '../labels.js'
import OutcomeMark from './OutcomeMark.vue'

defineProps({
  caseFile: { type: Object, required: true },
  editable: { type: Boolean, default: false },
})
defineEmits(['remove'])
</script>

<template>
  <table>
    <thead>
      <tr>
        <th>Lokacija</th>
        <th class="number">Površina</th>
        <th class="number">Cena</th>
        <th>Pristup</th>
        <th>Ishod</th>
        <th v-if="editable" class="no-print"></th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="candidate in caseFile.candidates" :key="candidate.locationId">
        <td class="name">{{ candidate.locationName }}</td>
        <td class="number">
          {{ formatArea(candidate.area) }}
          <small v-if="candidate.areaOutcome === 'FAILS'">
            nedostaje {{ formatArea(caseFile.minArea - candidate.area) }}
          </small>
        </td>
        <td class="number">
          {{ formatPrice(candidate.price) }}
          <small v-if="candidate.priceOutcome === 'FAILS'">
            {{ formatPrice(candidate.price - caseFile.maxPrice) }} iznad
          </small>
        </td>
        <td>
          {{ truckAccessLabels[candidate.truckAccess] }}
          <small v-if="candidate.truckAccessOutcome === 'FAILS'">potreban je</small>
        </td>
        <td><OutcomeMark :outcome="candidate.overallOutcome" /></td>
        <td v-if="editable" class="number no-print">
          <button class="link-button" @click="$emit('remove', candidate.locationId)">Ukloni</button>
        </td>
      </tr>
    </tbody>
  </table>
</template>

<style scoped>
.name {
  width: 34%;
  font-weight: 600;
}

/* Zašto uslov nije ispunjen */
small {
  display: block;
  color: var(--red-dark);
}
</style>
