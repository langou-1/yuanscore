<template>
  <div class="keyboard-container" ref="container">
    <svg ref="svg" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const container = ref(null)
const svg = ref(null)

onMounted(() => {
  const s = svg.value
  const parent = container.value
  if (!s || !parent) return

  const w = parent.clientWidth
  const h = parent.clientHeight
  s.setAttribute('width', w)
  s.setAttribute('height', h)
  s.setAttribute('viewBox', `0 0 ${w} ${h}`)

  const whiteKeys = 52
  const keyWidth = w / whiteKeys

  for (let i = 0; i < 52; i++) {
    const rect = document.createElementNS('http://www.w3.org/2000/svg', 'rect')
    rect.setAttribute('x', i * keyWidth)
    rect.setAttribute('y', 0)
    rect.setAttribute('width', keyWidth - 1)
    rect.setAttribute('height', h)
    rect.setAttribute('fill', '#fff')
    rect.setAttribute('stroke', '#ccc')
    rect.setAttribute('stroke-width', '0.5')
    rect.dataset.midi = String(21 + [0,2,4,5,7,9,11][i % 7] + Math.floor(i / 7) * 12)
    s.appendChild(rect)
  }

  const blackPattern = [1,0,1,0,1,1,0,1,0,1,0,1]
  let blackIdx = 0
  for (let oct = 0; oct < 7; oct++) {
    for (let j = 0; j < 12; j++) {
      if (blackPattern[j]) {
        const midi = 21 + oct * 12 + j
        const wp = midi - 21 - blackIdx
        const rect = document.createElementNS('http://www.w3.org/2000/svg', 'rect')
        rect.setAttribute('x', wp * keyWidth - keyWidth * 0.3)
        rect.setAttribute('y', 0)
        rect.setAttribute('width', keyWidth * 0.6)
        rect.setAttribute('height', h * 0.6)
        rect.setAttribute('fill', '#333')
        rect.dataset.midi = String(midi)
        s.appendChild(rect)
        blackIdx++
      }
    }
  }
})
</script>

<style scoped>
.keyboard-container { width: 100%; height: 100%; }
</style>
