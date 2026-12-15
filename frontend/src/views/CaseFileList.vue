<script>
import { caseFileApi } from '../api.js'
import { currentUser } from '../auth.js'
import { statusLabels } from '../labels.js'

export default {
  data() {
    return { caseFiles: null, error: '', currentUser, statusLabels }
  },
  async mounted() {
    try {
      this.caseFiles = await caseFileApi.getAll()
    } catch (e) {
      this.error = e.message
    }
  },
}
</script>

<template>
  <div class="d-flex justify-content-between align-items-center mb-3">
    <h1>Predmeti</h1>
    <RouterLink v-if="currentUser.isAnalyst" to="/predmeti/novi" class="btn btn-primary">Novi predmet</RouterLink>
  </div>

  <div v-if="error" class="alert alert-danger">{{ error }}</div>
  <p v-else-if="caseFiles?.length === 0" class="text-secondary">Još nema predmeta.</p>
  <table v-else-if="caseFiles" class="table table-hover">
    <thead>
      <tr>
        <th>Predmet</th>
        <th>Klijent</th>
        <th>Analitičar</th>
        <th class="text-end">Lokacija</th>
        <th>Stanje</th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="caseFile in caseFiles" :key="caseFile.id">
        <td><RouterLink :to="`/predmeti/${caseFile.id}`">{{ caseFile.name }}</RouterLink></td>
        <td>{{ caseFile.client }}</td>
        <td>{{ caseFile.analystName }}</td>
        <td class="text-end">{{ caseFile.candidates.length }}</td>
        <td>
          {{ statusLabels[caseFile.status] }}
          <span v-if="currentUser.isReviewer && caseFile.status === 'IN_REVIEW'" class="badge text-bg-warning">
            čeka odluku
          </span>
        </td>
      </tr>
    </tbody>
  </table>
</template>
