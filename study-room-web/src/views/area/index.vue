<template>
  <div class="page-card">
    <div class="page-header">
      <div class="page-title">区域管理</div>
      <el-button type="primary" :disabled="!storeId" @click="openAdd">新增区域</el-button>
    </div>

    <div class="toolbar">
      <el-select v-model="storeId" placeholder="选择门店" style="width: 220px" @change="loadAreas">
        <el-option v-for="s in stores" :key="s.id" :label="s.name" :value="s.id" />
      </el-select>
      <el-button @click="loadAreas">刷新</el-button>
    </div>

    <el-table :data="areas" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="区域名称" width="160" />
      <el-table-column prop="description" label="描述" min-width="220" />
      <el-table-column label="单价" width="130">
        <template #default="{ row }">¥{{ row.price }} / 小时</template>
      </el-table-column>
      <el-table-column prop="sort" label="排序" width="90" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="460px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="区域名称" prop="name">
          <el-input v-model="form.name" placeholder="如：静音区 / 讨论区" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="区域说明" />
        </el-form-item>
        <el-form-item label="单价" prop="price">
          <el-input-number v-model="form.price" :min="0" :precision="2" :step="1" />
          <span class="muted" style="margin-left: 8px">元 / 小时</span>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteArea, getAreas, getStores, saveArea, updateArea } from '../../api'

const stores = ref([])
const storeId = ref(null)
const areas = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增区域')
const formRef = ref()

const emptyForm = () => ({
  id: null,
  storeId: null,
  name: '',
  description: '',
  price: 5,
  sort: 0,
  status: 1
})
const form = reactive(emptyForm())

const rules = {
  name: [{ required: true, message: '请输入区域名称', trigger: 'blur' }],
  price: [{ required: true, message: '请输入单价', trigger: 'change' }]
}

const loadStores = async () => {
  const res = await getStores()
  stores.value = res.data || []
  if (stores.value.length) {
    storeId.value = stores.value[0].id
    await loadAreas()
  }
}

const loadAreas = async () => {
  if (!storeId.value) return
  loading.value = true
  try {
    const res = await getAreas(storeId.value)
    areas.value = res.data || []
  } finally {
    loading.value = false
  }
}

const openAdd = () => {
  Object.assign(form, emptyForm(), { storeId: storeId.value })
  dialogTitle.value = '新增区域'
  dialogVisible.value = true
}

const openEdit = row => {
  Object.assign(form, row)
  dialogTitle.value = '编辑区域'
  dialogVisible.value = true
}

const submit = () => {
  formRef.value.validate(async valid => {
    if (!valid) return
    form.storeId = storeId.value
    if (form.id) {
      await updateArea(form)
    } else {
      await saveArea(form)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadAreas()
  })
}

const remove = row => {
  ElMessageBox.confirm(`确定删除区域「${row.name}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await deleteArea(row.id)
      ElMessage.success('已删除')
      loadAreas()
    })
    .catch(() => {})
}

onMounted(loadStores)
</script>
