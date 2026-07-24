<template>
  <div class="video-embed" v-if="bilibiliId || youtubeId">
    <div v-if="bilibiliId" class="video-wrap">
      <h4>B站视频</h4>
      <iframe
        :src="`//player.bilibili.com/player.html?bvid=${bilibiliId}&page=1`"
        scrolling="no"
        border="0"
        frameborder="no"
        framespacing="0"
        allowfullscreen="true"
        style="width:100%;height:400px"
      />
    </div>
    <div v-if="youtubeId" class="video-wrap">
      <h4>YouTube</h4>
      <iframe
        :src="`//www.youtube.com/embed/${youtubeId}`"
        frameborder="0"
        allowfullscreen
        style="width:100%;height:400px"
      />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({ bilibiliUrl: String, youtubeUrl: String })

const bilibiliId = computed(() => {
  if (!props.bilibiliUrl) return null
  const m = props.bilibiliUrl.match(/BV[a-zA-Z0-9]+/)
  return m ? m[0] : null
})

const youtubeId = computed(() => {
  if (!props.youtubeUrl) return null
  const m = props.youtubeUrl.match(/(?:v=|\/)([a-zA-Z0-9_-]{11})/)
  return m ? m[1] : null
})
</script>

<style scoped>
.video-embed { margin-top: 8px; }
.video-wrap { margin-bottom: 16px; }
.video-wrap h4 { margin-bottom: 8px; }
</style>
