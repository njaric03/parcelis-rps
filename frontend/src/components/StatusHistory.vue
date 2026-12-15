<script>
import { formatDate } from '../format.js'
import { statusChangeLabels } from '../labels.js'

export default {
  props: { statusChanges: { type: Array, required: true } },
  data() {
    return { statusChangeLabels }
  },
  methods: { formatDate },
}
</script>

<template>
  <section>
    <h2 class="h5">Tok predmeta</h2>
    <ul class="list-group">
      <li v-for="change in statusChanges" :key="change.changedAt" class="list-group-item">
        {{ statusChangeLabels[change.newStatus] }}<template v-if="change.comment">: {{ change.comment }}</template>
        <div class="small text-secondary">{{ change.changedBy }}, {{ formatDate(change.changedAt) }}</div>
      </li>
    </ul>
  </section>
</template>
