<script>
import { outcomeLabels } from '../labels.js'

// Boja ishoda: zeleno zadovoljava, crveno ne zadovoljava, žuto nepoznato.
const badgeColors = { MEETS: 'text-bg-success', FAILS: 'text-bg-danger', UNKNOWN: 'text-bg-warning' }

export default {
  props: { outcome: { type: String, required: true } },
  data() {
    return { outcomeLabels, badgeColors }
  },
}
</script>

<template>
  <span class="badge" :class="badgeColors[outcome]">{{ outcomeLabels[outcome] }}</span>
</template>
