import { createApp } from 'vue'
import '@fontsource-variable/archivo'
import 'leaflet/dist/leaflet.css'
import './theme.css'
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
