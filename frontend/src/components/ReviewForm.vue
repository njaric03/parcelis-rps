<script setup>
import { ref } from 'vue'

defineEmits(['approve', 'returnForChanges'])

const comment = ref('')
</script>

<template>
  <section class="no-print">
    <h2>Odluka</h2>
    <label>
      Komentar <span class="muted">(obavezan za vraćanje)</span>
      <textarea v-model="comment" rows="3" maxlength="1000"></textarea>
    </label>
    <div class="actions">
      <button class="button primary" @click="$emit('approve', comment)">Odobri</button>
      <button class="button" @click="$emit('returnForChanges', comment)">Vrati na doradu</button>
    </div>
  </section>
</template>
