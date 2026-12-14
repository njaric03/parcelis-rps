<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import L from 'leaflet'

// Karta sa tačkama lokacija. Uz pickable klik na kartu bira mesto (forma lokacije).
const props = defineProps({
  locations: { type: Array, required: true },
  pickable: { type: Boolean, default: false },
})
const emit = defineEmits(['pick'])

const NOVI_SAD = [45.2671, 19.8335]
const MARKER_STYLE = { radius: 7, weight: 2, color: '#fff', fillColor: '#1f5b45', fillOpacity: 1 }

const mapElement = ref(null)
let map
let markers

onMounted(() => {
  map = L.map(mapElement.value, { scrollWheelZoom: false }).setView(NOVI_SAD, 11)
  L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', { attribution: '© OpenStreetMap' }).addTo(map)
  markers = L.featureGroup().addTo(map)
  if (props.pickable) {
    map.on('click', (event) => emit('pick', event.latlng))
  }
  drawMarkers()
})

onBeforeUnmount(() => map.remove())

watch(() => props.locations, drawMarkers)

function drawMarkers() {
  markers.clearLayers()
  for (const location of props.locations) {
    L.circleMarker([location.latitude, location.longitude], MARKER_STYLE)
      .bindTooltip(document.createTextNode(location.name))
      .addTo(markers)
  }
  if (props.locations.length > 1) {
    map.fitBounds(markers.getBounds(), { padding: [30, 30] })
  }
}
</script>

<template>
  <div ref="mapElement" class="map" :class="{ pickable }"></div>
</template>

<style scoped>
.map {
  height: 380px;
  border: 1px solid var(--line-control);
  border-radius: 12px;
}

.map.pickable {
  height: 300px;
  cursor: crosshair;
}

.map :deep(.leaflet-tile-pane) {
  filter: saturate(0.5) opacity(0.8);
}
</style>
