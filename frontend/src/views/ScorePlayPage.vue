<template>
  <div class="play-page">
    <div class="play-toolbar">
      <el-button @click="$router.back()" text>← 返回</el-button>
      <span class="play-title">{{ score?.title }}</span>
      <MidiPlayer v-if="score?.midiFileKey" :score-id="score.id" />
    </div>
    <div class="play-area">
      <div class="piano-roll"><PianoRoll ref="pianoRollRef" /></div>
      <div class="keyboard-area"><KeyboardAnimation ref="keyboardRef" /></div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getScoreDetail } from '../api/score'
import MidiPlayer from '../components/MidiPlayer.vue'
import PianoRoll from '../components/PianoRoll.vue'
import KeyboardAnimation from '../components/KeyboardAnimation.vue'

const route = useRoute()
const score = ref(null)
const pianoRollRef = ref(null)
const keyboardRef = ref(null)

onMounted(async () => {
  score.value = await getScoreDetail(route.params.id)
})
</script>

<style scoped>
.play-page { height: 100vh; display: flex; flex-direction: column; background: #1a1a2e; color: #fff; }
.play-toolbar { display: flex; align-items: center; gap: 16px; padding: 8px 16px; border-bottom: 1px solid #333; }
.play-title { font-size: 16px; }
.play-area { flex: 1; display: flex; flex-direction: column; }
.piano-roll { flex: 1; overflow: hidden; }
.keyboard-area { height: 120px; border-top: 1px solid #333; }
</style>
