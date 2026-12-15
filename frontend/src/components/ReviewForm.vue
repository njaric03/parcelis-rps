<script>
export default {
  emits: ['approve', 'returnForChanges'],
  data() {
    return { comment: '' }
  },
}
</script>

<template>
  <section class="d-print-none">
    <h2 class="h5">Odluka</h2>
    <label class="form-label" for="comment">Komentar (obavezan za vraćanje)</label>
    <textarea id="comment" v-model="comment" class="form-control mb-3" rows="3" maxlength="1000"></textarea>
    <button class="btn btn-success me-2" @click="$emit('approve', comment)">Odobri</button>
    <button class="btn btn-outline-secondary" @click="$emit('returnForChanges', comment)">Vrati na doradu</button>
  </section>
</template>
