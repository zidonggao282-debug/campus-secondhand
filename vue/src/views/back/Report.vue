<template>
  <div>
    <div class="card">
      <div class="card-header">
        <h3>举报管理</h3>
      </div>

      <!-- 搜索 -->
      <div class="search-bar">
        <el-select v-model="searchForm.status" placeholder="状态筛选" clearable style="width: 150px; margin-right: 10px;">
          <el-option label="待处理" value="待处理"></el-option>
          <el-option label="已处理" value="已处理"></el-option>
          <el-option label="已驳回" value="已驳回"></el-option>
        </el-select>
        <el-button type="primary" @click="loadData">搜索</el-button>
      </div>

      <!-- 表格 -->
      <el-table :data="tableData" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="60"></el-table-column>
        <el-table-column prop="goodsId" label="商品ID" width="80"></el-table-column>
        <el-table-column prop="reason" label="举报原因" width="150"></el-table-column>
        <el-table-column prop="content" label="详细说明" show-overflow-tooltip></el-table-column>
        <el-table-column prop="userId" label="举报人ID" width="80"></el-table-column>
        <el-table-column prop="reportedUserId" label="被举报人ID" width="100"></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === '待处理' ? 'warning' : scope.row.status === '已处理' ? 'success' : 'info'">
              {{ scope.row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="result" label="处理结果" width="150"></el-table-column>
        <el-table-column prop="createTime" label="举报时间" width="160"></el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="primary" link v-if="scope.row.status === '待处理'" @click="handleReport(scope.row)">
              处理
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        @current-change="loadData"
        layout="total, prev, pager, next"
        style="margin-top: 20px; justify-content: center;">
      </el-pagination>
    </div>

    <!-- 处理举报对话框 -->
    <el-dialog v-model="dialogVisible" title="处理举报" width="500px">
      <el-form :model="handleForm" label-width="80px">
        <el-form-item label="处理结果">
          <el-radio-group v-model="handleForm.status">
            <el-radio label="已处理">通过（商品下架）</el-radio>
            <el-radio label="已驳回">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处理说明">
          <el-input v-model="handleForm.result" type="textarea" rows="3" placeholder="请输入处理说明"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitHandle">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const tableData = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchForm = ref({
  status: ''
})

const dialogVisible = ref(false)
const handleForm = ref({
  id: null,
  status: '已处理',
  result: ''
})

const loadData = () => {
  request.get('/report/page', {
    params: {
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      status: searchForm.value.status
    }
  }).then(res => {
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
  })
}

const handleReport = (row) => {
  handleForm.value = {
    id: row.id,
    status: '已处理',
    result: ''
  }
  dialogVisible.value = true
}

const submitHandle = () => {
  request.put(`/report/handle/${handleForm.value.id}`, handleForm.value).then(res => {
    ElMessage.success('处理成功')
    dialogVisible.value = false
    loadData()
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.card {
  background: white;
  padding: 20px;
  border-radius: 8px;
}
.card-header {
  margin-bottom: 20px;
}
.search-bar {
  margin-bottom: 20px;
}
</style>
