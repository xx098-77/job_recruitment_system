<template>
  <el-dialog
    :model-value="visible"
    @update:model-value="$emit('update:visible', $event)"
    title="Excel 批量导入"
    width="560px"
    destroy-on-close
  >
    <!-- 下载模板 -->
    <div class="template-bar">
      <div class="template-info">
        <span class="template-icon">&#128196;</span>
        <span>还没有模板？下载标准模板填写数据</span>
      </div>
      <el-button type="primary" plain size="small" @click="downloadTemplate">
        &#8615; 下载模板
      </el-button>
    </div>

    <!-- 上传区 -->
    <el-upload
      ref="uploadRef"
      drag
      :auto-upload="false"
      :limit="1"
      accept=".xlsx,.xls"
      :on-change="handleFileChange"
      :on-remove="() => file = null"
      class="upload-zone"
    >
      <div class="upload-inner">
        <div class="upload-graphic">
          <svg viewBox="0 0 24 24" fill="none" stroke="#a78bfa" stroke-width="1.5" width="48" height="48">
            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
            <polyline points="14 2 14 8 20 8"/>
            <line x1="12" y1="18" x2="12" y2="12"/>
            <polyline points="9 15 12 12 15 15"/>
          </svg>
        </div>
        <div class="upload-text">
          <strong>拖拽文件到此处</strong>
          <span>或点击选择文件</span>
        </div>
        <div class="upload-hint">支持 .xlsx / .xls 格式，文件大小不超过 10MB</div>
      </div>
    </el-upload>

    <!-- 底部操作 -->
    <div class="upload-footer">
      <el-button @click="$emit('update:visible', false)" size="large">取消</el-button>
      <el-button
        type="primary"
        :loading="uploading"
        :disabled="!file"
        @click="handleUpload"
        size="large"
        class="btn-upload-start"
      >
        {{ file ? '开始上传解析' : '请先选择文件' }}
      </el-button>
    </div>

    <!-- 结果 -->
    <div v-if="uploadResult" class="upload-result" :class="{ 'has-errors': uploadResult.failCount > 0 }">
      <div class="result-summary">
        <div class="result-item result-success">
          <span class="result-num">{{ uploadResult.successCount }}</span>
          <span class="result-label">成功导入</span>
        </div>
        <div class="result-divider"></div>
        <div class="result-item result-fail">
          <span class="result-num">{{ uploadResult.failCount }}</span>
          <span class="result-label">失败</span>
        </div>
      </div>
      <div v-if="uploadResult.errors && uploadResult.errors.length" class="error-list">
        <div class="error-title">错误详情：</div>
        <p v-for="(err, idx) in uploadResult.errors" :key="idx" class="error-item">{{ err }}</p>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadExcel } from '../api/position'

defineProps({ visible: Boolean })
const emit = defineEmits(['update:visible', 'success'])

const file = ref(null)
const uploading = ref(false)
const uploadResult = ref(null)

const handleFileChange = (uploadFile) => {
  file.value = uploadFile.raw
  uploadResult.value = null
}

const handleUpload = async () => {
  if (!file.value) { ElMessage.warning('请选择文件'); return }
  uploading.value = true
  try {
    const res = await uploadExcel(file.value)
    uploadResult.value = res.data
    if (res.data.failCount === 0) {
      ElMessage.success(`全部导入成功，共 ${res.data.successCount} 条记录`)
      emit('success')
    } else {
      ElMessage.warning(`成功 ${res.data.successCount} 条，失败 ${res.data.failCount} 条`)
    }
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    uploading.value = false
  }
}

const downloadTemplate = () => {
  const bom = '﻿'
  const csv = bom + '岗位名称,岗位描述\n' +
    'Java开发工程师,"职责：1.负责后端服务开发；2.参与架构设计\n要求：1.本科以上学历；2.3年以上Java经验"\n' +
    '前端开发工程师,"职责：1.负责Web前端开发\n要求：1.2年以上Vue/React经验"'
  const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = '岗位导入模板.csv'
  link.click()
  URL.revokeObjectURL(url)
}
</script>

<style scoped>
.template-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: #faf8ff;
  border-radius: 10px;
  margin-bottom: 20px;
  border: 1px solid rgba(124, 58, 237, 0.1);
}
.template-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #6b7280;
}
.template-icon { font-size: 20px; }

.upload-zone {
  margin-bottom: 4px;
}
.upload-inner {
  padding: 20px 0;
}
.upload-graphic {
  margin-bottom: 12px;
}
.upload-text {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.upload-text strong {
  font-size: 15px;
  color: #1e1b4b;
}
.upload-text span {
  font-size: 13px;
  color: #9ca3af;
}
.upload-hint {
  font-size: 12px;
  color: #c4b5fd;
  margin-top: 8px;
}

.upload-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
}
.btn-upload-start {
  background: linear-gradient(135deg, #7c3aed, #6d28d9) !important;
  border: none !important;
  box-shadow: 0 4px 14px rgba(124, 58, 237, 0.3);
  border-radius: 10px;
  font-weight: 600;
}
.btn-upload-start:hover {
  box-shadow: 0 6px 20px rgba(124, 58, 237, 0.45);
}

/* 结果 */
.upload-result {
  margin-top: 20px;
  padding: 18px;
  border-radius: 12px;
  background: #ecfdf5;
  border: 1px solid #a7f3d0;
}
.upload-result.has-errors {
  background: #fffbeb;
  border-color: #fde68a;
}
.result-summary {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 24px;
}
.result-item {
  text-align: center;
}
.result-num {
  display: block;
  font-size: 28px;
  font-weight: 800;
}
.result-success .result-num { color: #10b981; }
.result-fail .result-num { color: #ef4444; }
.result-label {
  font-size: 12px;
  color: #6b7280;
  font-weight: 500;
}
.result-divider {
  width: 1px;
  height: 36px;
  background: #d1d5db;
}
.error-list {
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px solid #fde68a;
  max-height: 180px;
  overflow-y: auto;
}
.error-title {
  font-size: 13px;
  font-weight: 600;
  color: #92400e;
  margin-bottom: 4px;
}
.error-item {
  font-size: 12px;
  color: #dc2626;
  line-height: 1.8;
  margin: 0;
}
</style>