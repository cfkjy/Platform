<template>
  <div class="page-card">
    <div class="page-header">
      <div class="page-title">门店管理</div>
      <el-button type="primary" @click="openAdd">新增门店</el-button>
    </div>

    <el-table :data="stores" v-loading="loading" stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="门店名称" min-width="180" />
      <el-table-column prop="address" label="地址" min-width="220" />
      <el-table-column prop="phone" label="电话" width="140" />
      <el-table-column label="营业时间" width="160">
        <template #default="{ row }">{{ row.openTime }} - {{ row.closeTime }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '营业中' : '打烊' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link :type="row.status === 1 ? 'warning' : 'success'" @click="toggleStatus(row)">
            {{ row.status === 1 ? '打烊' : '营业' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="门店名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入门店名称" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入门店地址" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="营业时间" prop="openTime">
          <div style="display: flex; gap: 8px; align-items: center">
            <el-time-picker v-model="form.openTime" value-format="HH:mm:ss" format="HH:mm" placeholder="开始" />
            <span class="muted">至</span>
            <el-time-picker v-model="form.closeTime" value-format="HH:mm:ss" format="HH:mm" placeholder="结束" />
          </div>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">营业中</el-radio>
            <el-radio :value="0">打烊</el-radio>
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
import { ElMessage } from 'element-plus'
import { getStores, saveStore, updateStore, updateStoreStatus } from '../../api'

const loading = ref(false)
const stores = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增门店')
const formRef = ref()

const emptyForm = () => ({
  id: null,
  name: '',
  address: '',
  phone: '',
  openTime: '08:00:00',
  closeTime: '22:00:00',
  status: 1
})
const form = reactive(emptyForm())

const rules = {
  name: [{ required: true, message: '请输入门店名称', trigger: 'blur' }],
  address: [{ required: true, message: '请输入门店地址', trigger: 'blur' }],
  openTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  closeTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

const load = async () => {
  loading.value = true
  try {
    const res = await getStores()
    stores.value = res.data || []
  } finally {
    loading.value = false
  }
}

const openAdd = () => {
  Object.assign(form, emptyForm())
  dialogTitle.value = '新增门店'
  dialogVisible.value = true
}

const openEdit = row => {
  Object.assign(form, row)
  dialogTitle.value = '编辑门店'
  dialogVisible.value = true
}

const submit = () => {
  formRef.value.validate(async valid => {
    if (!valid) return
    if (form.id) {
      await updateStore(form)
    } else {
      await saveStore(form)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  })
}

const toggleStatus = async row => {
  const target = row.status === 1 ? 0 : 1
  await updateStoreStatus(row.id, target)
  ElMessage.success('状态已更新')
  load()
}

onMounted(load)
</script>
