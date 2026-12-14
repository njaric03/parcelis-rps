<script setup>
import { formatDate } from '../format.js'
import { statusChangeLabels } from '../labels.js'

defineProps({ statusChanges: { type: Array, required: true } })
</script>

<template>
  <section>
    <h2>Tok predmeta</h2>
    <ul>
      <li v-for="change in statusChanges" :key="change.changedAt">
        {{ statusChangeLabels[change.newStatus] }}<template v-if="change.comment">: {{ change.comment }}</template>
        <div class="muted">{{ change.changedBy }}, {{ formatDate(change.changedAt) }}</div>
      </li>
    </ul>
  </section>
</template>

<style scoped>
ul {
  margin: 0;
  padding: 0;
  list-style: none;
}

li {
  padding-block: 0.6rem;
  border-bottom: 1px solid var(--line);
  overflow-wrap: anywhere;
}
</style>
