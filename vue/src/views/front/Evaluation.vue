<template>
  <div>
    <div class="card">
      <div class="card-header">
        <h3>商品评价</h3>
        <el-button type="primary" @click="goBack">返回</el-button>
      </div>

      <!-- 评价统计 -->
      <el-row :gutter="20" class="stats-row">
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-value">{{ stats.total }}</div>
            <div class="stat-label">评价总数</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-value">{{ stats.avgScore }}</div>
            <div class="stat-label">综合评分</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-value">{{ stats.fiveStar }}</div>
            <div class="stat-label">5星好评</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-value">{{ stats.oneStar }}</div>
            <div class="stat-label">1星差评</div>
          </div>
        </el-col>
      </el-row>

      <!-- 评价列表 -->
      <el-empty v-if="evaluations.length === 0" description="暂无评价"></el-empty>
      <div v-else class="evaluation-list">
        <div v-for="item in evaluations" :key="item.id" class="evaluation-item">
          <div class="eval-header">
            <el-rate v-model="item.score" disabled text-color="#ff9900"></el-rate>
            <span class="eval-type">{{ item.type }}</span>
            <span class="eval-time">{{ item.createTime }}</span>
          </div>
          <div class="eval-content">{{ item.content }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

// 从路由获取用户ID（卖家ID）
const userId = ref(route.query.userId)
const evaluations = ref([])
const stats = ref({
  total: 0,
  avgScore: 0,
  fiveStar: 0,
  fourStar: 0,
  threeStar: 0,
  twoStar: 0,
  oneStar: 0
})

const loadData = () => {
  if (!userId.value) return

  // 获取该用户收到的评价
  request.get(`/evaluation/user/${userId.value}`).then(res => {
    evaluations.value = res.data || []
  })

  // 获取评价统计
  request.get(`/evaluation/user/${userId.value}/stats`).then(res => {
    stats.value = res.data || stats.value
  })
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  if (userId.value) {
    loadData()
  }
})
</script>

<style scoped>
.card {
  background: white;
  padding: 20px;
  border-radius: 8px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.stats-row {
  margin-bottom: 30px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}
.stat-item {
  text-align: center;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #409eff;
}
.stat-label {
  color: #909399;
  margin-top: 5px;
}
.evaluation-list {
  margin-top: 20px;
}
.evaluation-item {
  padding: 15px;
  border-bottom: 1px solid #eee;
}
.eval-header {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}
.eval-type {
  margin-left: 15px;
  color: #909399;
  font-size: 14px;
}
.eval-time {
  margin-left: auto;
  color: #909399;
  font-size: 14px;
}
.eval-content {
  color: #606266;
  line-height: 1.6;
}
</style>
