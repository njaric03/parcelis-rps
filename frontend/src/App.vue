<script setup>
import { currentUser, logout } from './auth.js'
import BrandMark from './components/BrandMark.vue'
</script>

<template>
  <header class="navigation no-print">
    <div class="page-width">
      <RouterLink to="/predmeti" class="brand"><BrandMark /> Parcelis</RouterLink>
      <nav>
        <RouterLink to="/predmeti">Predmeti</RouterLink>
        <RouterLink to="/lokacije">Lokacije</RouterLink>
      </nav>
      <div class="user">
        {{ currentUser.name }}
        <small>{{ currentUser.isReviewer ? 'kontrolor' : 'analitičar' }}</small>
      </div>
      <button class="button" @click="logout">Odjava</button>
    </div>
  </header>

  <main class="page-width">
    <RouterView />
  </main>
</template>

<style scoped>
.navigation {
  background: var(--surface);
  border-bottom: 1px solid var(--line);
}

.navigation > div {
  display: flex;
  align-items: center;
  gap: 1.75rem;
  height: 57px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 0.6rem;
  color: var(--ink);
  font-size: 1.125rem;
  font-weight: 600;
  text-decoration: none;
}

nav {
  display: flex;
  gap: 1.5rem;
  height: 100%;
  margin-right: auto;
}

nav a {
  display: flex;
  align-items: center;
  padding-inline: 0.25rem;
  border-block: 2px solid transparent;
  color: var(--muted);
  font-weight: 500;
  text-decoration: none;
}

nav a:hover {
  color: var(--ink);
}

nav a.router-link-active {
  border-bottom-color: var(--green);
  color: var(--ink);
}

.user {
  font-size: 0.875rem;
  line-height: 1.25;
  text-align: right;
}

.user small {
  display: block;
  color: var(--muted);
}

main {
  padding-block: 1.75rem 4rem;
}
</style>
