<script>
import L from 'leaflet'

const NOVI_SAD = [45.2671, 19.8335]

// Karta sa tačkama lokacija. Uz pickable klik na kartu bira mesto (forma lokacije).
export default {
  props: {
    locations: { type: Array, required: true },
    pickable: { type: Boolean, default: false },
  },
  emits: ['pick'],
  watch: {
    locations() {
      this.drawMarkers()
    },
  },
  mounted() {
    // map i markers nisu u data, jer Leaflet objekte Vue ne treba da prati.
    this.map = L.map(this.$refs.mapElement, { scrollWheelZoom: false }).setView(NOVI_SAD, 11)
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', { attribution: '© OpenStreetMap' }).addTo(this.map)
    this.markers = L.featureGroup().addTo(this.map)
    if (this.pickable) {
      this.map.on('click', (event) => this.$emit('pick', event.latlng))
    }
    this.drawMarkers()
  },
  beforeUnmount() {
    this.map.remove()
  },
  methods: {
    drawMarkers() {
      this.markers.clearLayers()
      for (const location of this.locations) {
        L.circleMarker([location.latitude, location.longitude], { radius: 7 })
          .bindTooltip(document.createTextNode(location.name))
          .addTo(this.markers)
      }
      if (this.locations.length > 1) {
        this.map.fitBounds(this.markers.getBounds(), { padding: [30, 30] })
      }
    },
  },
}
</script>

<template>
  <div ref="mapElement" class="map border rounded mb-3" :style="{ cursor: pickable ? 'crosshair' : '' }"></div>
</template>

<style scoped>
.map {
  height: 350px;
}
</style>
