<template>
  <div class="page-card">
    <div class="page-header">
      <div class="page-title">预约管理</div>
    </div>

    <div class="toolbar">
      <el-input
        v-model="verifyCode"
        placeholder="输入核销码"
        style="width: 220px"
        clearable
        @keyup.enter="manualVerify"
      />
      <el-button type="primary" @click="manualVerify">核销</el-button>
      <el-divider direction="vertical" />
      <el-select v-model="query.status" placeholder="预约状态" clearable style="width: 150px">
        <el-option
          v-for="(item, key) in statusMap"
          :key="key"
          :label="item.text"
          :value="Number(key)"
        />
      </el-select>
      <el-date-picker
        v-model="query.bizDate"
        type="date"
        value-format="YYYY-MM-DD"
        placeholder="预约日期"
        style="width: 160px"
      />
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <el-table :data="records" v-loading="loading" stripe>
      <el-table-column prop="reservationNo" label="预约号" min-width="190" />
      <el-table-column prop="seatNo" label="座位" width="100" />
      <el-table-column prop="areaName" label="区域" width="120" />
      <el-table-column prop="bizDate" label="日期" width="120" />
      <el-table-column label="时段" width="140">
        <template #default="{ row }">
          {{ shortTime(row.startTime) }} - {{ shortTime(row.endTime) }}
        </template>
      </el-table-column>
      <el-table-column label="金额" width="100">
        <template #default="{ row }">¥{{ row.amount }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusMap[row.status] ? statusMap[row.status].type : 'info'">
            {{ statusMap[row.status] ? statusMap[row.status].text : row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="支付" width="90">
        <template #default="{ row }">
          <span :class="row.payStatus === 1 ? 'pay-ok' : 'muted'">
            {{ row.payStatus === 1 ? '已支付' : '未支付' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="verifyCode" label="核销码" min-width="170" />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 1" link type="primary" @click="handleVerify(row)">
            核销
          </el-button>
          <el-button link @click="openDetail(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next"
        :total="total"
        :page-size="query.pageSize"
        :current-page="query.page"
        @current-change="onPageChange"
        @size-change="onSizeChange"
      />
    </div>

    <el-dialog v-model="detailVisible" title="预约详情" width="520px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="预约号" :span="2">{{ detail.reservationNo }}</el-descriptions-item>
        <el-descriptions-item label="门店">{{ detail.storeName }}</el-descriptions-item>
        <el-descriptions-item label="区域">{{ detail.areaName }}</el-descriptions-item>
        <el-descriptions-item label="座位">{{ detail.seatNo }}</el-descriptions-item>
        <el-descriptions-item label="日期">{{ detail.bizDate }}</el-descriptions-item>
        <el-descriptions-item label="开始">{{ fmt(detail.startTime) }}</el-descriptions-item>
        <el-descriptions-item label="结束">{{ fmt(detail.endTime) }}</el-descriptions-item>
        <el-descriptions-item label="金额">¥{{ detail.amount }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          {{ statusMap[detail.status] ? statusMap[detail.status].text : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="核销码" :span="2">{{ detail.verifyCode }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getReservations, verifyReservation } from '../../api'

const loading = ref(false)
const records = ref([])
const total = ref(0)
const verifyCode = ref('')
const detailVisible = ref(false)
const detail = ref({})

const query = reactive({ page: 1, pageSize: 10, status: null, bizDate: null })

const statusMap = {
  0: { text: '待支付', type: 'warning' },
  1: { text: '已预约', type: 'primary' },
  2: { text: '使用中', type: 'success' },
  3: { text: '已完成', type: 'info' },
  4: { text: '已取消', type: 'danger' },
  5: { text: '已过期', type: 'info' }
}

const load = async () => {
  loading.value = true
  try {
    const res = await getReservations({ ...query })
    records.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.page = 1
  load()
}

const handleReset = () => {
  query.status = null
  query.bizDate = null
  query.page = 1
  load()
}

const handleVerify = row => {
  ElMessageBox.confirm(`确定核销预约 ${row.reservationNo} 吗？`, '扫码核销', {
    type: 'warning'
  })
    .then(async () => {
      await verifyReservation({ verifyCode: row.verifyCode })
      ElMessage.success('核销成功')
      load()
    })
    .catch(() => {})
}

const manualVerify = async () => {
  if (!verifyCode.value) {
    ElMessage.warning('请输入核销码')
    return
  }
  await verifyReservation({ verifyCode: verifyCode.value })
  ElMessage.success('核销成功')
  verifyCode.value = ''
  load()
}

const openDetail = row => {
  detail.value = row
  detailVisible.value = true
}

const onPageChange = page => {
  query.page = page
  load()
}

const onSizeChange = size => {
  query.pageSize = size
  query.page = 1
  load()
}

const fmt = time => (time ? time.replace('T', ' ').slice(0, 16) : '-')
const shortTime = time => (time ? time.slice(11, 16) : '-')

onMounted(load)
</script>

<style scoped>
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.pay-ok {
  color: #2f9e8f;
  font-weight: 600;
}
</style>
