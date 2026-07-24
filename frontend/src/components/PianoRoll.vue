<template>
  <div class="piano-roll-container" ref="container">
    <canvas ref="canvas" />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const container = ref(null)
const canvas = ref(null)
let animFrame = null

function draw() {
  const c = canvas.value
  const parent = container.value
  if (!c || !parent) return
  c.width = parent.clientWidth
  c.height = parent.clientHeight

  const ctx = c.getContext('2d')
  const w = c.width
  const h = c.height

  ctx.fillStyle = '#1a1a2e'
  ctx.fillRect(0, 0, w, h)

  const noteHeight = h / 88
  for (let i = 0; i < 88; i++) {
    const y = h - (i + 1) * noteHeight
    const isBlack = [1, 3, 6, 8, 10].includes(i % 12)
    ctx.fillStyle = isBlack ? '#2a2a3e' : '#222236'
    ctx.fillRect(0, y, w, noteHeight)
    ctx.strokeStyle = '#333'
    ctx.beginPath()
    ctx.moveTo(0, y)
    ctx.lineTo(w, y)
    ctx.stroke()
  }

  const notes = window._midiNotes || []
  const dur = window._midiDuration || 1
  const pxPerSec = w / Math.max(dur, 1)

  notes.forEach(n => {
    const noteIdx = n.midi - 21
    if (noteIdx < 0 || noteIdx >= 88) return
    const x = n.time * pxPerSec
    const nw = Math.max(n.duration * pxPerSec, 2)
    const ny = h - (noteIdx + 1) * noteHeight

    const hue = (noteIdx * 4) % 360
    ctx.fillStyle = `hsla(${hue}, 70%, 60%, 0.8)`
    ctx.fillRect(x, ny, nw, noteHeight)
  })

  animFrame = requestAnimationFrame(draw)
}

onMounted(() => {
  window._midiDuration = 0
  draw()
})

onUnmounted(() => {
  if (animFrame) cancelAnimationFrame(animFrame)
})
</script>

<style scoped>
.piano-roll-container { width: 100%; height: 100%; }
canvas { width: 100%; height: 100%; }
</style>
