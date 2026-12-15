<script>
import { currentUser, logout } from './auth.js'
import BrandMark from './components/BrandMark.vue'

export default {
  components: { BrandMark },
  data() {
    return { currentUser }
  },
  methods: { logout },
}
</script>

<template>
  <nav class="navbar navbar-expand bg-body-tertiary border-bottom mb-4 d-print-none">
    <div class="container">
      <RouterLink to="/predmeti" class="navbar-brand d-flex align-items-center gap-2"><BrandMark /> Parcelis</RouterLink>
      <div class="navbar-nav me-auto">
        <RouterLink to="/predmeti" class="nav-link">Predmeti</RouterLink>
        <RouterLink to="/lokacije" class="nav-link">Lokacije</RouterLink>
      </div>
      <span class="navbar-text me-3">
        {{ currentUser.name }} ({{ currentUser.isReviewer ? 'kontrolor' : 'analitičar' }})
      </span>
      <button class="btn btn-outline-secondary btn-sm" @click="logout">Odjava</button>
    </div>
  </nav>

  <main class="container pb-5">
    <RouterView />
  </main>
</template>
