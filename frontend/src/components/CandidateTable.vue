<script>
import { formatArea, formatPrice } from '../format.js'
import { truckAccessLabels } from '../labels.js'
import OutcomeMark from './OutcomeMark.vue'

export default {
  components: { OutcomeMark },
  props: {
    caseFile: { type: Object, required: true },
    editable: { type: Boolean, default: false },
  },
  emits: ['remove'],
  data() {
    return { truckAccessLabels }
  },
  methods: { formatArea, formatPrice },
}
</script>

<template>
  <table class="table">
    <thead>
      <tr>
        <th>Lokacija</th>
        <th class="text-end">Površina</th>
        <th class="text-end">Cena</th>
        <th>Pristup</th>
        <th>Ishod</th>
        <th v-if="editable" class="d-print-none"></th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="candidate in caseFile.candidates" :key="candidate.locationId">
        <td>{{ candidate.locationName }}</td>
        <td class="text-end">
          {{ formatArea(candidate.area) }}
          <div v-if="candidate.areaOutcome === 'FAILS'" class="small text-danger">
            nedostaje {{ formatArea(caseFile.minArea - candidate.area) }}
          </div>
        </td>
        <td class="text-end">
          {{ formatPrice(candidate.price) }}
          <div v-if="candidate.priceOutcome === 'FAILS'" class="small text-danger">
            {{ formatPrice(candidate.price - caseFile.maxPrice) }} iznad
          </div>
        </td>
        <td>
          {{ truckAccessLabels[candidate.truckAccess] }}
          <div v-if="candidate.truckAccessOutcome === 'FAILS'" class="small text-danger">potreban je</div>
        </td>
        <td><OutcomeMark :outcome="candidate.overallOutcome" /></td>
        <td v-if="editable" class="text-end d-print-none">
          <button class="btn btn-sm btn-outline-danger" @click="$emit('remove', candidate.locationId)">Ukloni</button>
        </td>
      </tr>
    </tbody>
  </table>
</template>
