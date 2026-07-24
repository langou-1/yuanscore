<template>
  <div class="home-page">
    <div class="tag-filter">
      <el-tag
        v-for="tag in tags"
        :key="tag.name"
        :type="selectedTag === tag.name ? '' : 'info'"
        :effect="selectedTag === tag.name ? 'dark' : 'plain'"
        @click="selectTag(tag.name)"
        style="cursor: pointer; margin: 0 6px 6px 0;"
      >
        {{ tag.name }}
      </el-tag>
    </div>

    <div class="sort-bar">
      <el-radio-group v-model="sort" size="small" @change="fetchData">
        <el-radio-button value="latest">最新</el-radio-button>
        <el-radio-button value="popular">最热</el-radio-button>
      </el-radio-group>
    </div>

    <div v-if="loading" class="loading-wrap">
      <el-skeleton :rows="5" animated />
    </div>

    <div v-else-if="!records.length" class="empty-wrap">
      <el-empty description="暂无乐谱" />
    </div>

    <div v-else class="score-grid">
      <div class="score-card" v-for="item in records" :key="item.id" @click="$router.push(`/score/${item.id}`)">
        <div class="card-title">{{ item.title }}</div>
        <div class="card-source" v-if="item.source">{{ item.source }}</div>
        <div class="card-tags">
          <el-tag v-for="t in item.tags" :key="t" size="small" type="info">{{ t }}</el-tag>
        </div>
        <div class="card-meta">
          <span>{{ item.uploader?.nickname || '匿名' }}</span>
          <span>{{ item.likeCount }} 赞 · {{ item.collectCount }} 收藏</span>
        </div>
      </div>
    </div>

    <div class="pagination-wrap" v-if="total > size">
      <el-pagination
        v-model:current-page="page"
        :page-size="size"
        :total="total"
        layout="prev, pager, next"
        @current-change="fetchData"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { listScores } from '../api/score'
import { getHotTags } from '../api/tag'

const route = useRoute()
const records = ref([])
const tags = ref([])
const loading = ref(false)
const page = ref(1)
const size = 20
const total = ref(0)
const sort = ref('latest')
const selectedTag = ref(null)

async function fetchData() {
  loading.value = true
  try {
    const data = await listScores({
      page: page.value,
      size,
      sort: sort.value,
      keyword: route.query.keyword || undefined,
      tag: selectedTag.value || undefined
    })
    records.value = data.records || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function selectTag(name) {
  selectedTag.value = selectedTag.value === name ? null : name
  page.value = 1
  fetchData()
}

onMounted(async () => {
  try {
    tags.value = await getHotTags()
  } catch {}
  fetchData()
})

watch(() => route.query.keyword, () => {
  page.value = 1
  fetchData()
})
</script>

<style scoped>
.tag-filter { margin-bottom: 16px; }
.sort-bar { margin-bottom: 16px; }
.loading-wrap, .empty-wrap { padding: 60px 0; }
.score-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}
.score-card {
  border: 1px solid #e8e8e8;
  border-radius: 8px;
  padding: 16px;
  cursor: pointer;
  transition: box-shadow 0.2s;
}
.score-card:hover { box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
.card-title { font-size: 16px; font-weight: 600; margin-bottom: 4px; }
.card-source { color: #666; font-size: 13px; margin-bottom: 8px; }
.card-tags { margin-bottom: 8px; display: flex; gap: 4px; flex-wrap: wrap; }
.card-meta { display: flex; justify-content: space-between; color: #999; font-size: 12px; }
.pagination-wrap { margin-top: 24px; display: flex; justify-content: center; }
</style>
