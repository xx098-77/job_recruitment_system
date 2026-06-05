<template>
  <div class="position-page">
    <h1 class="page-title">岗位列表</h1>

    <!-- 工具栏 -->
    <div class="toolbar-card">
      <div class="toolbar-left">
        <el-input
          v-model="searchName"
          placeholder="搜索岗位名称..."
          clearable
          size="large"
          class="search-input"
          @clear="handleSearch"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <span class="input-icon">&#128269;</span>
          </template>
        </el-input>
        <el-select
          v-model="searchStatus"
          placeholder="全部状态"
          clearable
          size="large"
          class="status-select"
          @change="handleSearch"
        >
          <el-option label="全部状态" value="" />
          <el-option label="草稿" value="draft" />
          <el-option label="待审批" value="pending" />
          <el-option label="已发布" value="published" />
          <el-option label="已关闭" value="closed" />
          <el-option label="已归档" value="archived" />
        </el-select>
      </div>
      <div class="toolbar-right">
        <el-button size="large" @click="openCreateDialog" class="btn-create">
          <span class="btn-icon">+</span> 新建岗位
        </el-button>
        <el-button size="large" @click="openUploadDialog" class="btn-upload">
          <span class="btn-icon">&#8682;</span> Excel 批量导入
        </el-button>
      </div>
    </div>

    <!-- 表格 -->
    <div class="table-card card-wrapper">
      <el-table
        :data="tableData"
        v-loading="loading"
        stripe
        style="width: 100%"
        :header-cell-style="{ background: 'linear-gradient(180deg, #f5f3ff, #ede9fe)', color: '#1e1b4b', fontWeight: 600 }"
      >
        <el-table-column prop="id" label="#" width="60" align="center" />
        <el-table-column prop="name" label="岗位名称" min-width="150">
          <template #default="{ row }">
            <span class="job-name">{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column label="岗位描述" min-width="220">
          <template #default="{ row }">
            <span class="job-desc">{{ truncate(row.description, 55) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="105" align="center">
          <template #default="{ row }">
            <span class="status-tag" :class="'tag-' + row.status">
              {{ statusLabel(row.status) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="165" align="center">
          <template #default="{ row }">
            <span class="time-text">{{ row.createTime }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="updateTime" label="更新时间" width="165" align="center">
          <template #default="{ row }">
            <span class="time-text">{{ row.updateTime }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="360" align="center" fixed="right">
          <template #default="{ row }">
            <div class="action-btns">
              <el-button
                v-if="canEdit(row.status)"
                type="primary" size="small" plain
                @click="openEditDialog(row)"
              >编辑</el-button>
              <el-button
                v-if="row.status === 'draft'"
                type="warning" size="small" plain
                @click="handleSubmit(row.id)"
              >提交审批</el-button>
              <el-button
                v-if="row.status === 'pending'"
                type="success" size="small"
                @click="handleApprove(row.id)"
              >通过</el-button>
              <el-button
                v-if="row.status === 'pending'"
                type="danger" size="small" plain
                @click="handleReject(row.id)"
              >驳回</el-button>
              <el-button
                v-if="row.status === 'published'"
                type="warning" size="small" plain
                @click="handleClose(row.id)"
              >关闭</el-button>
              <el-button
                v-if="row.status === 'closed'"
                size="small" plain
                class="btn-archive"
                @click="handleArchive(row.id)"
              >归档</el-button>
              <el-button
                v-if="canDelete(row.status)"
                type="danger" size="small" plain
                @click="handleDelete(row.id)"
              >删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[5, 10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>

    <!-- 弹窗 -->
    <PositionForm v-model:visible="formVisible" :editing="editingPosition" @success="loadData" />
    <ExcelUpload v-model:visible="uploadVisible" @success="loadData" />

    <!-- 审批意见 -->
    <el-dialog v-model="approvalVisible" title="审批意见" width="460px" destroy-on-close>
      <el-input
        v-model="approvalComments"
        type="textarea"
        :rows="3"
        placeholder="请输入审批意见（可选）"
      />
      <template #footer>
        <el-button @click="approvalVisible = false" size="large">取消</el-button>
        <el-button type="primary" @click="confirmApprovalAction" size="large">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  fetchPositions, deletePosition, submitForApproval,
  approvePosition, rejectPosition, closePosition, archivePosition
} from '../api/position'
import PositionForm from '../components/PositionForm.vue'
import ExcelUpload from '../components/ExcelUpload.vue'

const loading = ref(false)
const tableData = ref([])
const searchName = ref('')
const searchStatus = ref('')
const pagination = reactive({ page: 1, size: 10, total: 0 })
const formVisible = ref(false)
const editingPosition = ref(null)
const uploadVisible = ref(false)
const approvalVisible = ref(false)
const approvalComments = ref('')
let pendingApprovalId = null
let pendingApprovalAction = null

const statusMap = {
  draft: '草稿', pending: '待审批', published: '已发布', closed: '已关闭', archived: '已归档'
}
const statusLabel = (s) => statusMap[s] || s
const canEdit = (s) => s === 'draft' || s === 'pending'
const canDelete = (s) => s !== 'archived'
const truncate = (t, max) => t ? (t.length > max ? t.slice(0, max) + '...' : t) : ''

const loadData = async () => {
  loading.value = true
  try {
    const res = await fetchPositions({
      page: pagination.page,
      size: pagination.size,
      name: searchName.value || undefined,
      status: searchStatus.value || undefined
    })
    tableData.value = res.data.records
    pagination.total = res.data.total
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { pagination.page = 1; loadData() }
const openCreateDialog = () => { editingPosition.value = null; formVisible.value = true }
const openEditDialog = (row) => { editingPosition.value = { ...row }; formVisible.value = true }
const openUploadDialog = () => { uploadVisible.value = true }

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确认删除该岗位？删除后将归档。', '提示', { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' })
    await deletePosition(id)
    ElMessage.success('已归档')
    loadData()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '操作失败')
  }
}

const handleSubmit = async (id) => {
  try {
    await submitForApproval(id)
    ElMessage.success('已提交审批')
    loadData()
  } catch (e) { ElMessage.error(e.message) }
}

const showApprovalDialog = (id, action) => {
  pendingApprovalId = id
  pendingApprovalAction = action
  approvalComments.value = ''
  approvalVisible.value = true
}

const confirmApprovalAction = async () => {
  try {
    if (pendingApprovalAction === 'approve') {
      await approvePosition(pendingApprovalId, approvalComments.value)
      ElMessage.success('审批已通过')
    } else {
      await rejectPosition(pendingApprovalId, approvalComments.value)
      ElMessage.success('已驳回')
    }
    approvalVisible.value = false
    loadData()
  } catch (e) { ElMessage.error(e.message) }
}

const handleApprove = (id) => showApprovalDialog(id, 'approve')
const handleReject = (id) => showApprovalDialog(id, 'reject')

const handleClose = async (id) => {
  try {
    await ElMessageBox.confirm('确认关闭该岗位？', '关闭确认', { type: 'warning', confirmButtonText: '确认关闭', cancelButtonText: '取消' })
    await closePosition(id)
    ElMessage.success('已关闭')
    loadData()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '操作失败')
  }
}

const handleArchive = async (id) => {
  try {
    await ElMessageBox.confirm('确认归档该岗位？', '归档确认', { type: 'info', confirmButtonText: '确认归档', cancelButtonText: '取消' })
    await archivePosition(id)
    ElMessage.success('已归档')
    loadData()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '操作失败')
  }
}

onMounted(loadData)
</script>

<style scoped>
.position-page {
  animation: fadeInUp 0.5s ease;
}

/* 工具栏 */
.toolbar-card {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  gap: 14px;
  background: #fff;
  border-radius: 14px;
  padding: 20px 24px;
  margin-bottom: 24px;
  box-shadow: 0 4px 16px rgba(108, 63, 170, 0.08);
  border: 1px solid rgba(124, 58, 237, 0.06);
}
.toolbar-left {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
}
.toolbar-right {
  display: flex;
  gap: 10px;
}
.search-input { width: 240px; }
.status-select { width: 140px; }
.input-icon { font-size: 16px; opacity: 0.5; }

.btn-create {
  background: linear-gradient(135deg, #7c3aed, #6d28d9) !important;
  border: none !important;
  color: #fff !important;
  font-weight: 600;
  box-shadow: 0 4px 14px rgba(124, 58, 237, 0.3);
  border-radius: 10px;
  transition: all 0.25s;
}
.btn-create:hover {
  box-shadow: 0 6px 20px rgba(124, 58, 237, 0.45);
  transform: translateY(-1px);
}
.btn-upload {
  background: #fff !important;
  border: 1.5px solid #a78bfa !important;
  color: #7c3aed !important;
  font-weight: 600;
  border-radius: 10px;
  transition: all 0.25s;
}
.btn-upload:hover {
  background: #f5f3ff !important;
  border-color: #7c3aed !important;
}
.btn-icon {
  font-size: 16px;
  font-weight: 700;
  margin-right: 2px;
}

/* 表格 */
.table-card { padding: 0; overflow: hidden; }
.job-name {
  font-weight: 600;
  color: #1e1b4b;
}
.job-desc {
  color: #6b7280;
  font-size: 13px;
  line-height: 1.5;
}
.time-text {
  font-size: 12px;
  color: #9ca3af;
  font-family: 'SF Mono', 'Monaco', monospace;
}

/* 状态标签 */
.status-tag {
  display: inline-block;
  padding: 3px 14px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.3px;
}
.tag-draft      { background: #f3f4f6; color: #6b7280; }
.tag-pending    { background: #fef3c7; color: #d97706; }
.tag-published  { background: #d1fae5; color: #059669; }
.tag-closed     { background: #fee2e2; color: #dc2626; }
.tag-archived   { background: #ede9fe; color: #7c3aed; }

/* 操作按钮 */
.action-btns {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
  justify-content: center;
}
.action-btns .el-button {
  border-radius: 7px;
  font-size: 12px;
  padding: 5px 12px;
}
.btn-archive {
  color: #7c3aed !important;
  border-color: #c4b5fd !important;
}
.btn-archive:hover {
  background: #f5f3ff !important;
  border-color: #7c3aed !important;
  color: #7c3aed !important;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  padding: 18px 24px;
  border-top: 1px solid #f3f0ff;
}
</style>