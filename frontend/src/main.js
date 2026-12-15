import { createApp } from 'vue'
import 'bootstrap/dist/css/bootstrap.min.css'
import 'leaflet/dist/leaflet.css'
import App from './App.vue'
import router from './router.js'
import { login } from './auth.js'

// Aplikacija se prikazuje tek kad se korisnik prijavi.
login()
  .then(() => createApp(App).use(router).mount('#app'))
  .catch(() => {
    document.getElementById('app').textContent =
      'Prijava nije uspela. Proverite da li Keycloak radi i osvežite stranu.'
  })
