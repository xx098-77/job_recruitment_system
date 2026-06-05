<template>
  <el-dialog
    :model-value="visible"
    @update:model-value="$emit('update:visible', $event)"
    :title="isEdit ? '编辑岗位' : '新建岗位'"
    width="620px"
    destroy-on-close
    :close-on-click-modal="false"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="100px"
      class="position-form"
    >
      <el-form-item label="岗位名称" prop="name">
        <el-input
          v-model="form.name"
          placeholder="例：高级 Java 开发工程师"
          maxlength="100"
          show-word-limit
          size="large"
        />
      </el-form-item>
      <el-form-item label="岗位描述" prop="description">
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="9"
          placeholder="请按照以下格式填写：&#10;&#10;职责：&#10;1. 负责...&#10;2. 参与...&#10;&#10;要求：&#10;1. ...&#10;2. ...&#10;&#10;加分项：&#10;1. ..."
          size="large"
        />
        <div class="form-help">
          <strong>建议格式：</strong>
          <ul>
            <li>职责：岗位主要工作内容</li>
            <li>要求：学历、经验、技能等硬性条件</li>
            <li>加分项：优先考虑的额外技能</li>
          </ul>
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="$emit('update:visible', false)" size="large">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit" size="large" class="btn-submit">
        {{ isEdit ? '保存修改' : '创建岗位' }}
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { createPosition, updatePosition } from '../api/position'

const props = defineProps({
  visible: Boolean,
  editing: Object
})

const emit = defineEmits(['update:visible', 'success'])

const isEdit = computed(() => !!props.editing?.id)
const formRef = ref(null)
const submitting = ref(false)

const form = reactive({ name: '', description: '' })
const rules = {
  name: [{ required: true, message: '请输入岗位名称', trigger: 'blur' }]
}

watch(() => props.visible, (val) => {
  if (val) {
    if (props.editing) {
      form.name = props.editing.name || ''
      form.description = props.editing.description || ''
    } else {
      form.name = ''
      form.description = ''
    }
  }
})

const handleSubmit = async () => {
  try { await formRef.value.validate() } catch { return }
  submitting.value = true
  try {
    if (isEdit.value) {
      await updatePosition(props.editing.id, { name: form.name, description: form.description })
      ElMessage.success('岗位信息已更新')
    } else {
      await createPosition({ name: form.name, description: form.description })
      ElMessage.success('岗位创建成功')
    }
    emit('update:visible', false)
    emit('success')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.position-form .el-form-item {
  margin-bottom: 22px;
}
.position-form .el-form-item__label {
  font-weight: 600;
  color: #374151;
}
.form-help {
  margin-top: 8px;
  padding: 10px 14px;
  background: #faf8ff;
  border-radius: 8px;
  border-left: 3px solid #a78bfa;
  font-size: 12px;
  color: #6b7280;
  line-height: 1.7;
}
.form-help ul {
  margin: 4px 0 0 14px;
  padding: 0;
}
.btn-submit {
  background: linear-gradient(135deg, #7c3aed, #6d28d9) !important;
  border: none !important;
  box-shadow: 0 4px 14px rgba(124, 58, 237, 0.3);
  border-radius: 10px;
  font-weight: 600;
}
.btn-submit:hover {
  box-shadow: 0 6px 20px rgba(124, 58, 237, 0.45);
}
</style>