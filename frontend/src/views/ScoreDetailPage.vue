<template>
  <div class="score-detail" v-if="score">
    <div class="detail-header">
      <h1>{{ score.title }}</h1>
      <p class="source" v-if="score.source">{{ score.source }}</p>
      <div class="tags">
        <el-tag v-for="t in score.tags" :key="t" size="small">{{ t }}</el-tag>
      </div>
      <div class="uploader">
        <el-avatar :size="24" :src="score.uploader?.avatarUrl" />
        <span>{{ score.uploader?.nickname || '匿名' }}</span>
        <span class="time">{{ formatTime(score.createdAt) }}</span>
      </div>
    </div>

    <div class="actions">
      <el-button :type="score.liked ? 'danger' : 'default'" @click="toggleLike" size="small">
        {{ score.liked ? '♥' : '♡' }} {{ score.likeCount }}
      </el-button>
      <el-button :type="score.collected ? 'warning' : 'default'" @click="toggleCollect" size="small">
        {{ score.collected ? '★' : '☆' }} {{ score.collectCount }}
      </el-button>
      <el-button size="small" @click="$router.push(`/score/${score.id}/play`)" v-if="score.midiFileKey">
        全屏播放
      </el-button>
    </div>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="播放" name="play">
        <div class="player-section">
          <MidiPlayer v-if="score.midiFileKey" :score-id="score.id" />
          <el-empty v-else description="暂无MIDI文件" />
        </div>
      </el-tab-pane>
      <el-tab-pane label="文本谱" name="txt">
        <div class="txt-viewer">
          <pre v-if="txtContent">{{ txtContent }}</pre>
          <el-empty v-else description="加载中..." />
        </div>
      </el-tab-pane>
      <el-tab-pane label="视频" name="video" v-if="score.bilibiliUrl || score.youtubeUrl">
        <div class="video-section">
          <VideoEmbed :bilibili-url="score.bilibiliUrl" :youtube-url="score.youtubeUrl" />
        </div>
      </el-tab-pane>
    </el-tabs>

    <div class="download-links">
      <el-button type="primary" @click="downloadTxt" size="small">下载文本谱</el-button>
      <el-button v-if="score.midiFileKey" @click="downloadMidi" size="small">下载MIDI</el-button>
    </div>

    <div class="comment-section">
      <h3>评论 ({{ score.commentCount }})</h3>
      <div class="comment-form" v-if="auth.isLoggedIn">
        <el-input v-model="commentText" type="textarea" :rows="3" placeholder="发表评论..." maxlength="2000" show-word-limit />
        <el-button type="primary" size="small" @click="submitComment" style="margin-top:8px">发表</el-button>
      </div>
      <div v-for="c in comments" :key="c.id" class="comment-item">
        <el-avatar :size="28" :src="c.user?.avatarUrl" />
        <div class="comment-body">
          <div class="comment-user">{{ c.user?.nickname || '匿名' }} <span class="comment-time">{{ formatTime(c.createdAt) }}</span></div>
          <div class="comment-content">{{ c.content }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getScoreDetail, getTxtContent } from '../api/score'
import { like, unlike, checkLikeStatus } from '../api/like'
import { collect, uncollect, checkCollectStatus } from '../api/collect'
import { listComments, createComment } from '../api/comment'
import { useAuthStore } from '../stores/auth'
import MidiPlayer from '../components/MidiPlayer.vue'
import VideoEmbed from '../components/VideoEmbed.vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const auth = useAuthStore()
const score = ref(null)
const txtContent = ref('')
const activeTab = ref('play')
const comments = ref([])
const commentText = ref('')

function formatTime(t) {
  if (!t) return ''
  return new Date(t).toLocaleDateString('zh-CN')
}

async function loadScore() {
  score.value = await getScoreDetail(route.params.id)
  try {
    txtContent.value = await getTxtContent(route.params.id)
  } catch {}
  try {
    const page = await listComments(route.params.id)
    comments.value = page.records || []
  } catch {}
}

async function toggleLike() {
  if (!auth.isLoggedIn) return ElMessage.warning('请先登录')
  try {
    if (score.value.liked) {
      await unlike(score.value.id)
      score.value.likeCount--
    } else {
      await like(score.value.id)
      score.value.likeCount++
    }
    score.value.liked = !score.value.liked
  } catch {}
}

async function toggleCollect() {
  if (!auth.isLoggedIn) return ElMessage.warning('请先登录')
  try {
    if (score.value.collected) {
      await uncollect(score.value.id)
      score.value.collectCount--
    } else {
      await collect(score.value.id)
      score.value.collectCount++
    }
    score.value.collected = !score.value.collected
  } catch {}
}

async function submitComment() {
  if (!commentText.value.trim()) return
  await createComment(score.value.id, commentText.value)
  commentText.value = ''
  const page = await listComments(score.value.id)
  comments.value = page.records || []
  score.value.commentCount++
  ElMessage.success('评论成功')
}

function downloadTxt() { window.open(`/api/v1/scores/${score.value.id}/txt`) }
function downloadMidi() { window.open(`/api/v1/scores/${score.value.id}/midi`) }

onMounted(loadScore)
</script>

<style scoped>
.score-detail { max-width: 800px; margin: 0 auto; }
.detail-header h1 { font-size: 24px; margin-bottom: 4px; }
.source { color: #666; margin-bottom: 8px; }
.tags { margin-bottom: 8px; display: flex; gap: 4px; }
.uploader { display: flex; align-items: center; gap: 8px; color: #999; font-size: 13px; margin-bottom: 16px; }
.actions { display: flex; gap: 8px; margin-bottom: 16px; }
.player-section { padding: 20px 0; }
.txt-viewer pre {
  background: #f5f5f5;
  padding: 16px;
  border-radius: 8px;
  font-family: 'Consolas', monospace;
  font-size: 13px;
  overflow-x: auto;
  white-space: pre-wrap;
}
.download-links { margin: 16px 0; display: flex; gap: 8px; }
.comment-section { margin-top: 32px; border-top: 1px solid #eee; padding-top: 16px; }
.comment-item { display: flex; gap: 8px; padding: 12px 0; border-bottom: 1px solid #f5f5f5; }
.comment-user { font-size: 13px; color: #333; margin-bottom: 4px; }
.comment-time { color: #999; font-size: 12px; margin-left: 8px; }
.comment-content { font-size: 14px; color: #333; }
</style>
