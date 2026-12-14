<script setup>
import { outcomeLabels } from '../labels.js'

defineProps({ outcome: { type: String, required: true } })
</script>

<template>
  <span class="outcome" :class="outcome">{{ outcomeLabels[outcome] }}</span>
</template>

<style scoped>
.outcome {
  font-weight: 600;
  white-space: nowrap;
}

.outcome::before {
  content: '';
  display: inline-block;
  width: 0.5rem;
  height: 0.5rem;
  margin-right: 0.45rem;
  border-radius: 50%;
  background: var(--green);
  print-color-adjust: exact;
}

.FAILS {
  color: var(--red-dark);
}

.FAILS::before {
  background: var(--red);
}

.UNKNOWN::before {
  background: var(--yellow);
}
</style>
