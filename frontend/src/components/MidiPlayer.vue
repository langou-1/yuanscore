<template>
  <div class="midi-player">
    <el-button @click="togglePlay" :icon="playing ? 'VideoPause' : 'VideoPlay'" circle size="small" />
    <el-slider v-model="progress" :max="duration" :disabled="!duration" size="small" style="width:200px" @input="seek" />
    <span class="time">{{ formatTime(currentTime) }} / {{ formatTime(duration) }}</span>
    <el-slider v-model="volume" :max="100" size="small" style="width:80px" @input="setVolume" />
  </div>
</template>

<script setup>
import { ref, onUnmounted } from 'vue'

const props = defineProps({ scoreId: { type: [String, Number], required: true } })

const playing = ref(false)
const currentTime = ref(0)
const duration = ref(0)
const progress = ref(0)
const volume = ref(80)

let audioCtx = null
let scheduledNodes = []
let startTime = 0
let pauseOffset = 0
let timer = null

function formatTime(s) {
  const m = Math.floor(s / 60)
  const sec = Math.floor(s % 60)
  return `${m}:${String(sec).padStart(2, '0')}`
}

async function togglePlay() {
  if (!audioCtx) {
    try {
      const { Midi } = await import('@tonejs/midi')
      const resp = await fetch(`/api/v1/scores/${props.scoreId}/midi/data`)
      const buf = await resp.arrayBuffer()
      const midi = new Midi(buf)

      const notes = []
      midi.tracks.forEach(track => {
        track.notes.forEach(n => {
          notes.push({ name: n.name, midi: n.midi, time: n.time, duration: n.duration, velocity: n.velocity })
        })
      })
      notes.sort((a, b) => a.time - b.time)

      duration.value = notes.length ? notes[notes.length - 1].time + notes[notes.length - 1].duration : 0
      audioCtx = new (window.AudioContext || window.webkitAudioContext)()
      window._midiNotes = notes
    } catch (e) {
      console.error('MIDI load failed', e)
      return
    }
  }

  if (playing.value) {
    pause()
  } else {
    play()
  }
}

function play() {
  if (!audioCtx) return
  if (audioCtx.state === 'suspended') audioCtx.resume()

  const notes = window._midiNotes || []
  const now = audioCtx.currentTime
  startTime = now - pauseOffset

  notes.forEach(n => {
    const noteStart = startTime + n.time
    if (noteStart < now) return

    const osc = audioCtx.createOscillator()
    const gain = audioCtx.createGain()
    osc.type = 'square'
    osc.frequency.value = 440 * Math.pow(2, (n.midi - 69) / 12)
    gain.gain.setValueAtTime(n.velocity / 127 * volume.value / 100, noteStart)
    gain.gain.exponentialRampToValueAtTime(0.001, noteStart + Math.min(n.duration, 2))
    osc.connect(gain)
    gain.connect(audioCtx.destination)
    osc.start(noteStart)
    osc.stop(noteStart + Math.min(n.duration, 2))
    scheduledNodes.push(osc)
  })

  playing.value = true
  timer = setInterval(() => {
    currentTime.value = audioCtx.currentTime - startTime
    progress.value = currentTime.value
    if (currentTime.value >= duration.value) stop()
  }, 100)
}

function pause() {
  scheduledNodes.forEach(n => { try { n.stop() } catch {} })
  scheduledNodes = []
  pauseOffset = audioCtx.currentTime - startTime
  playing.value = false
  clearInterval(timer)
}

function stop() {
  scheduledNodes.forEach(n => { try { n.stop() } catch {} })
  scheduledNodes = []
  playing.value = false
  currentTime.value = 0
  progress.value = 0
  pauseOffset = 0
  clearInterval(timer)
}

function seek(val) {
  pauseOffset = val
  currentTime.value = val
  progress.value = val
  if (playing.value) {
    scheduledNodes.forEach(n => { try { n.stop() } catch {} })
    scheduledNodes = []
    play()
  }
}

function setVolume(val) {
  volume.value = val
}

onUnmounted(() => {
  stop()
  if (audioCtx) audioCtx.close()
})
</script>

<style scoped>
.midi-player {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
}
.time { font-size: 12px; color: #999; white-space: nowrap; min-width: 80px; }
</style>
