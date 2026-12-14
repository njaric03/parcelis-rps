import { createRouter, createWebHistory } from 'vue-router'
import CaseFileList from './views/CaseFileList.vue'
import CaseFileDetails from './views/CaseFileDetails.vue'
import CaseFileForm from './views/CaseFileForm.vue'
import LocationList from './views/LocationList.vue'
import LocationForm from './views/LocationForm.vue'

export default createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/predmeti', component: CaseFileList },
    { path: '/predmeti/novi', component: CaseFileForm },
    { path: '/predmeti/:id', component: CaseFileDetails, props: true },
    { path: '/predmeti/:id/izmena', component: CaseFileForm, props: true },
    { path: '/lokacije', component: LocationList },
    { path: '/lokacije/nova', component: LocationForm },
    { path: '/lokacije/:id/izmena', component: LocationForm, props: true },
    { path: '/:path(.*)', redirect: '/predmeti' },
  ],
})
