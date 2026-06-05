<template>
  <div class="approval-page">
    <h1 class="page-title">审批管理</h1>

    <div class="card-wrapper" style="padding: 0; overflow: hidden;">
      <div class="approval-header">
        <div class="approval-count">
          待审批岗位 <span class="count-num">{{ tableData.length }}</span> 个
        </div>
      </div>
      <el-table
        :data="tableData"
        v-loading="loading"
        stripe
        style="width: 100%"
        :header-cell-style="{ background: 'linear-gradient(180deg, #fffbeb, #fef3c7)', color: '#1e1b4b', fontWeight: 600 }"
      >
        <el-table-column prop="id" label="#" width="60" align="center" />
        <el-table-column prop="name" label="岗位名称" min-width="150">
          <template #default="{ row }">
            <span class="job-name">{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column label="岗位描述" min-width="280">
          <template #default="{ row }">
            <span class="job-desc">{{ (row.description || '').slice(0, 90) }}{{ (row.description || '').length > 90 ? '...' : '' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default>
            <span class="status-tag tag-pending">待审批</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" align="center">
          <template #default="{ row }">
            <span class="time-text">{{ row.createTime }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" align="center">
          <template #default="{ row }">
            <div class="action-btns">
              <el-button type="success" size="small" @click="handleApprove(row.id)" class="btn-approve">
                &#10003; 通过
              </el-button>
              <el-button type="danger" size="small" plain @click="handleReject(row.id)" class="btn-reject">
                &#10007; 驳回
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && tableData.length === 0" description="暂无待审批的岗位，干得漂亮！" style="padding: 48px 0;" />
    </div>

    <!-- 审批意见弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="460px" destroy-on-close>
      <el-input
        v-model="comments"
        type="textarea"
        :rows="3"
        placeholder="请输入审批意见（可选）"
      />
      <template #footer>
        <el-button @click="dialogVisible = false" size="large">取消</el-button>
        <el-button type="primary" @click="confirmAction" size="large">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchPositions, approvePosition, rejectPosition } from '../api/position'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('')
const comments = ref('')
let pendingId = null
let pendingAction = null

const loadData = async () => {
  loading.value = true
  try {
    const res = await fetchPositions({ page: 1, size: 100, status: 'pending' })
    tableData.value = res.data.records
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

const showDialog = (id, action) => {
  pendingId = id
  pendingAction = action
  comments.value = ''
  dialogTitle.value = action === 'approve' ? '审批通过' : '审批驳回'
  dialogVisible.value = true
}

const confirmAction = async () => {
  try {
    if (pendingAction === 'approve') {
      await approvePosition(pendingId, comments.value)
      ElMessage.success('审批已通过，岗位已发布')
    } else {
      await rejectPosition(pendingId, comments.value)
      ElMessage.success('已驳回至草稿状态')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

const handleApprove = (id) => showDialog(id, 'approve')
const handleReject = (id) => showDialog(id, 'reject')

onMounted(loadData)
</script>

<style scoped>
.approval-page {
  animation: fadeInUp 0.5s ease;
}
.approval-header {
  padding: 18px 24px;
  background: linear-gradient(135deg, #fffbeb, #fef3c7);
  border-bottom: 2px solid #fde68a;
}
.approval-count {
  font-size: 15px;
  font-weight: 600;
  color: #92400e;
}
.count-num {
  display: inline-block;
  background: #f59e0b;
  color: #fff;
  border-radius: 12px;
  padding: 1px 12px;
  font-size: 18px;
  font-weight: 700;
  margin: 0 4px;
}
.job-name { font-weight: 600; color: #1e1b4b; }
.job-desc { color: #6b7280; font-size: 13px; line-height: 1.5; }
.time-text { font-size: 12px; color: #9ca3af; font-family: 'SF Mono', 'Monaco', monospace; }
.status-tag {
  display: inline-block;
  padding: 3px 14px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}
.tag-pending { background: #fef3c7; color: #d97706; }
.action-btns { display: flex; gap: 8px; justify-content: center; }
.btn-approve {
  border-radius: 8px;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(16, 185, 129, 0.25);
}
.btn-reject {
  border-radius: 8px;
  font-weight: 600;
}
</style>