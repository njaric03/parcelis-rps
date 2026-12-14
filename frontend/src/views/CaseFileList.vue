<script setup>
import { onMounted, ref } from 'vue'
import { caseFileApi } from '../api.js'
import { currentUser } from '../auth.js'
import { statusLabels } from '../labels.js'

const caseFiles = ref(null)
const error = ref('')

onMounted(async () => {
  try {
    caseFiles.value = await caseFileApi.findAll()
  } catch (e) {
    error.value = e.message
  }
})
</script>

<template>
  <div class="page-header">
    <h1>Predmeti</h1>
    <RouterLink v-if="currentUser.isAnalyst" to="/predmeti/novi" class="button primary">Novi predmet</RouterLink>
  </div>

  <p v-if="error" class="error" role="alert">{{ error }}</p>
  <p v-else-if="caseFiles?.length === 0" class="muted">Još nema predmeta.</p>
  <table v-else-if="caseFiles">
    <thead>
      <tr>
        <th>Predmet</th>
        <th>Klijent</th>
        <th>Analitičar</th>
        <th class="number">Lokacija</th>
        <th>Stanje</th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="caseFile in caseFiles" :key="caseFile.id">
        <td><RouterLink :to="`/predmeti/${caseFile.id}`" class="row-link">{{ caseFile.name }}</RouterLink></td>
        <td>{{ caseFile.client }}</td>
        <td>{{ caseFile.analystName }}</td>
        <td class="number">{{ caseFile.candidateCount }}</td>
        <td>
          {{ statusLabels[caseFile.status] }}
          <span v-if="currentUser.isReviewer && caseFile.status === 'IN_REVIEW'" class="waiting">· čeka odluku</span>
        </td>
      </tr>
    </tbody>
  </table>
</template>

<style scoped>
.waiting {
  color: var(--yellow-dark);
  font-weight: 500;
}
</style>
