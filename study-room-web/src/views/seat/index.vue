<template>
  <div class="page-card">
    <div class="page-header">
      <div class="page-title">座位管理</div>
      <el-button type="primary" @click="openBatch">批量生成座位</el-button>
    </div>

    <div class="toolbar">
      <el-select v-model="storeId" placeholder="选择门店" style="width: 220px" @change="onStoreChange">
        <el-option v-for="s in stores" :key="s.id" :label="s.name" :value="s.id" />
      </el-select>
      <el-select
        v-model="areaId"
        placeholder="全部区域"
        clearable
        style="width: 180px"
        @change="loadSeats"
      >
        <el-option v-for="a in areas" :key="a.id" :label="a.name" :value="a.id" />
      </el-select>
      <el-button @click="loadSeats">刷新</el-button>
    </div>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="座位列表" name="list">
        <el-table :data="seats" v-loading="loading" stripe>
          <el-table-column prop="seatNo" label="座位号" width="120" />
          <el-table-column label="区域" width="160">
            <template #default="{ row }">{{ areaMap[row.areaId] || '-' }}</template>
          </el-table-column>
          <el-table-column label="位置">
            <template #default="{ row }">第 {{ row.rowNo }} 排 · 第 {{ row.colNo }} 列</template>
          </el-table-column>
          <el-table-column label="状态" width="110">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'">
                {{ row.status === 1 ? '可用' : '停用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button link type="primary" @click="toggleSeat(row)">
                {{ row.status === 1 ? '停用' : '启用' }}
              </el-button>
              <el-button link type="danger" @click="removeSeat(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="座位图" name="map">
        <div class="toolbar">
          <el-date-picker
            v-model="mapDate"
            type="date"
            value-format="YYYY-MM-DD"
            placeholder="选择日期"
            style="width: 160px"
          />
          <el-select v-model="startSlot" style="width: 110px">
            <el-option v-for="o in slotOptions.slice(0, 48)" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
          <span class="muted">至</span>
          <el-select v-model="endSlot" style="width: 110px">
            <el-option v-for="o in slotOptions.slice(1)" :key="o.value" :label="o.label" :value="o.value" />
          </el-select>
          <el-button type="primary" @click="loadMap">查询座位图</el-button>
          <div class="legend">
            <span class="live" :class="{ on: wsConnected }">
              <i></i>{{ wsConnected ? '实时' : '连接中' }}
            </span>
            <span><i class="dot free"></i>可预约</span>
            <span><i class="dot busy"></i>已占用</span>
            <span><i class="dot off"></i>停用</span>
          </div>
        </div>

        <div v-loading="mapLoading" class="map-wrap">
          <div v-if="!groupedMap.length" class="muted empty">暂无座位数据</div>
          <div v-for="group in groupedMap" :key="group.name" class="area-block">
            <div class="area-title">{{ group.name }}</div>
            <div class="seat-grid">
              <div v-for="seat in group.seats" :key="seat.id" class="seat" :class="seatClass(seat)">
                <span class="seat-no">{{ seat.seatNo }}</span>
                <span class="seat-price">¥{{ seat.price }}/h</span>
              </div>
            </div>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="batchVisible" title="批量生成座位" width="440px">
      <el-form :model="batchForm" label-width="90px">
        <el-form-item label="区域">
          <el-select v-model="batchForm.areaId" placeholder="选择区域" style="width: 100%">
            <el-option v-for="a in areas" :key="a.id" :label="a.name" :value="a.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="行数">
          <el-input-number v-model="batchForm.rows" :min="1" :max="20" />
        </el-form-item>
        <el-form-item label="列数">
          <el-input-number v-model="batchForm.cols" :min="1" :max="20" />
        </el-form-item>
        <el-form-item label="座位前缀">
          <el-input v-model="batchForm.prefix" maxlength="8" />
        </el-form-item>
        <div class="muted">
          将生成 {{ batchForm.rows * batchForm.cols }} 个座位，编号如 {{ batchForm.prefix }}01
        </div>
      </el-form>
      <template #footer>
        <el-button @click="batchVisible = false">取消</el-button>
        <el-button type="primary" @click="submitBatch">确定生成</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  batchCreateSeats,
  deleteSeat,
  getAreas,
  getSeatMap,
  getSeats,
  getStores,
  updateSeatStatus
} from '../../api'

const stores = ref([])
const areas = ref([])
const seats = ref([])
const storeId = ref(null)
const areaId = ref(null)
const loading = ref(false)
const activeTab = ref('list')

const areaMap = computed(() =>
  Object.fromEntries(areas.value.map(a => [a.id, a.name]))
)

const loadStores = async () => {
  const res = await getStores()
  stores.value = res.data || []
  if (stores.value.length) {
    storeId.value = stores.value[0].id
    await loadAreas()
    await loadSeats()
  }
}

const loadAreas = async () => {
  if (!storeId.value) return
  const res = await getAreas(storeId.value)
  areas.value = res.data || []
}

const loadSeats = async () => {
  if (!storeId.value) return
  loading.value = true
  try {
    const res = await getSeats({ storeId: storeId.value, areaId: areaId.value || undefined })
    seats.value = res.data || []
  } finally {
    loading.value = false
  }
}

const onStoreChange = async () => {
  areaId.value = null
  await loadAreas()
  await loadSeats()
  await loadMap()
  connectSocket()
}

const toggleSeat = async row => {
  const target = row.status === 1 ? 0 : 1
  await updateSeatStatus(row.id, target)
  ElMessage.success('状态已更新')
  loadSeats()
}

const removeSeat = row => {
  ElMessageBox.confirm(`确定删除座位 ${row.seatNo} 吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await deleteSeat(row.id)
      ElMessage.success('已删除')
      loadSeats()
    })
    .catch(() => {})
}

/* ---------- 批量生成 ---------- */
const batchVisible = ref(false)
const batchForm = reactive({ storeId: null, areaId: null, rows: 4, cols: 4, prefix: 'C' })

const openBatch = () => {
  Object.assign(batchForm, {
    storeId: storeId.value,
    areaId: areaId.value || (areas.value[0] ? areas.value[0].id : null),
    rows: 4,
    cols: 4,
    prefix: 'C'
  })
  batchVisible.value = true
}

const submitBatch = async () => {
  if (!batchForm.areaId) {
    ElMessage.warning('请先选择区域')
    return
  }
  const res = await batchCreateSeats(batchForm)
  ElMessage.success(`已生成 ${res.data} 个座位`)
  batchVisible.value = false
  await loadSeats()
}

/* ---------- 座位图 ---------- */
const mapDate = ref(tomorrow())
const startSlot = ref(16)
const endSlot = ref(24)
const seatMap = ref([])
const mapLoading = ref(false)

const slotOptions = Array.from({ length: 49 }, (_, i) => ({ value: i, label: formatSlot(i) }))

function formatSlot(i) {
  const h = Math.floor(i / 2)
  const m = i % 2 ? '30' : '00'
  return `${String(h).padStart(2, '0')}:${m}`
}

function tomorrow() {
  const d = new Date()
  d.setDate(d.getDate() + 1)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(
    d.getDate()
  ).padStart(2, '0')}`
}

const groupedMap = computed(() => {
  const groups = {}
  seatMap.value.forEach(seat => {
    if (!groups[seat.areaId]) {
      groups[seat.areaId] = { name: seat.areaName || '未分区', seats: [] }
    }
    groups[seat.areaId].seats.push(seat)
  })
  return Object.values(groups)
})

const seatClass = seat => {
  if (seat.status === 2) return 'busy'
  if (seat.status === 0) return 'off'
  return 'free'
}

const loadMap = async () => {
  if (!storeId.value) return
  if (startSlot.value >= endSlot.value) {
    ElMessage.warning('结束时段必须大于开始时段')
    return
  }
  mapLoading.value = true
  try {
    const res = await getSeatMap({
      storeId: storeId.value,
      date: mapDate.value,
      startSlot: startSlot.value,
      endSlot: endSlot.value
    })
    seatMap.value = res.data || []
  } finally {
    mapLoading.value = false
  }
}

let socket = null
let reconnectTimer = null
const wsConnected = ref(false)

const connectSocket = () => {
  if (!storeId.value) return
  if (socket) {
    socket.onclose = null
    socket.close()
    socket = null
  }
  const protocol = location.protocol === 'https:' ? 'wss' : 'ws'
  const base = import.meta.env.VITE_WS_BASE || `${protocol}://${location.host}`
  socket = new WebSocket(`${base}/ws/${storeId.value}`)
  socket.onopen = () => {
    wsConnected.value = true
  }
  socket.onmessage = event => {
    try {
      const message = JSON.parse(event.data)
      if (message.type === 'SEAT_CHANGED') {
        loadMap()
      }
    } catch (e) {
      /* 忽略非 JSON 消息 */
    }
  }
  socket.onclose = () => {
    wsConnected.value = false
    clearTimeout(reconnectTimer)
    reconnectTimer = setTimeout(connectSocket, 3000)
  }
  socket.onerror = () => {
    if (socket) socket.close()
  }
}

onMounted(async () => {
  await loadStores()
  await loadMap()
  connectSocket()
})

onUnmounted(() => {
  clearTimeout(reconnectTimer)
  if (socket) {
    socket.onclose = null
    socket.close()
  }
})
</script>

<style scoped>
.legend {
  display: flex;
  gap: 16px;
  margin-left: auto;
  font-size: 13px;
  color: #5a716d;
}

.dot {
  display: inline-block;
  width: 10px;
  height: 10px;
  border-radius: 3px;
  margin-right: 6px;
}

.dot.free {
  background: #9fe3d9;
}

.dot.busy {
  background: #f3b3c0;
}

.dot.off {
  background: #dcdfe6;
}

.map-wrap {
  min-height: 200px;
}

.empty {
  padding: 40px;
  text-align: center;
}

.area-block {
  margin-bottom: 22px;
}

.area-title {
  font-size: 14px;
  font-weight: 600;
  color: #2a4a45;
  margin-bottom: 12px;
  padding-left: 4px;
  border-left: 3px solid #2f9e8f;
}

.seat-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.seat {
  width: 86px;
  height: 66px;
  border-radius: 10px;
  border: 1px solid transparent;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 2px;
  transition: transform 0.15s;
}

.seat:hover {
  transform: translateY(-2px);
}

.seat.free {
  background: #e6f6f3;
  border-color: #9fe3d9;
  color: #1f6b60;
}

.seat.busy {
  background: #fdecef;
  border-color: #f3b3c0;
  color: #b23a55;
}

.seat.off {
  background: #f2f3f5;
  border-color: #dcdfe6;
  color: #a8abb2;
}

.seat-no {
  font-size: 14px;
  font-weight: 600;
}

.seat-price {
  font-size: 11px;
  opacity: 0.75;
}

.live {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #a8abb2;
}

.live i {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #c8c9cc;
}

.live.on {
  color: #2f9e8f;
}

.live.on i {
  background: #2f9e8f;
  box-shadow: 0 0 0 3px rgba(47, 158, 143, 0.15);
}
</style>
