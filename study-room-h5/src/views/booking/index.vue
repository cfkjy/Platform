<template>
  <div class="booking-page">
    <van-nav-bar
      :title="store.name || '选择座位'"
      left-arrow
      fixed
      placeholder
      @click-left="router.back()"
    />

    <div class="page-body booking-body">
      <div class="section-title">选择日期</div>
      <div class="date-row">
        <div
          v-for="item in days"
          :key="item.value"
          class="date-chip"
          :class="{ active: date === item.value }"
          @click="onDateChange(item.value)"
        >
          <span class="date-label">{{ item.label }}</span>
          <span class="date-value">{{ item.short }}</span>
        </div>
      </div>

      <div class="section-title">选择时段</div>
      <van-dropdown-menu class="slot-menu">
        <van-dropdown-item v-model="startSlot" :options="startOptions" @change="() => loadSeats(false)" />
        <van-dropdown-item v-model="endSlot" :options="endOptions" @change="() => loadSeats(false)" />
      </van-dropdown-menu>

      <div class="section-title seats-head">
        <span>选择座位</span>
        <span class="legend">
          <span class="live" :class="{ on: wsConnected }">
            <i></i>{{ wsConnected ? '实时' : '连接中' }}
          </span>
          <span><i class="dot free"></i>可预约</span>
          <span><i class="dot busy"></i>已占用</span>
          <span><i class="dot off"></i>停用</span>
        </span>
      </div>

      <van-loading v-if="loading" class="loading" size="24" />
      <div v-else class="map">
        <div v-if="!groups.length" class="muted empty">暂无座位数据</div>
        <div v-for="group in groups" :key="group.name" class="area-block">
          <div class="area-title">{{ group.name }}</div>
          <div class="seat-grid">
            <div
              v-for="seat in group.seats"
              :key="seat.id"
              class="seat"
              :class="[seatClass(seat), { selected: selectedSeat && selectedSeat.id === seat.id }]"
              @click="selectSeat(seat)"
            >
              {{ seat.seatNo }}
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="bottom-bar">
      <div class="price">
        合计 <strong>¥{{ amount }}</strong>
        <span class="muted">{{ hours }} 小时</span>
      </div>
      <van-button type="primary" round :loading="creating" @click="createOrder">
        立即预约
      </van-button>
    </div>

    <van-action-sheet
      v-model:show="payVisible"
      title="选择支付方式"
      :actions="payActions"
      cancel-text="稍后支付"
      @select="onPaySelect"
      @cancel="onPayCancel"
    />
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { createReservation, getSeatMap, getStore, payReservation } from '../../api'

const route = useRoute()
const router = useRouter()
const storeId = Number(route.query.storeId || 1)

const pad = n => String(n).padStart(2, '0')

const buildDays = () =>
  Array.from({ length: 7 }, (_, i) => {
    const d = new Date()
    d.setDate(d.getDate() + i)
    const value = `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
    const week = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][d.getDay()]
    return {
      value,
      label: i === 0 ? '今天' : i === 1 ? '明天' : week,
      short: `${d.getMonth() + 1}/${d.getDate()}`
    }
  })

const days = buildDays()
const date = ref(days[1].value)

const formatSlot = i => `${pad(Math.floor(i / 2))}:${i % 2 ? '30' : '00'}`
const startOptions = []
for (let i = 16; i <= 43; i++) startOptions.push({ text: formatSlot(i), value: i })
const endOptions = []
for (let i = 17; i <= 44; i++) endOptions.push({ text: formatSlot(i), value: i })

const startSlot = ref(20)
const endSlot = ref(24)

const store = ref({})
const seats = ref([])
const loading = ref(false)
const creating = ref(false)
const selectedSeat = ref(null)
const currentOrder = ref(null)
const payVisible = ref(false)

const payActions = [
  { name: '微信支付（模拟）', value: 1 },
  { name: '会员次卡（扣 1 次）', value: 2 }
]

const hours = computed(() => Math.max(0, (endSlot.value - startSlot.value) * 0.5))
const amount = computed(() =>
  selectedSeat.value ? (Number(selectedSeat.value.price) * hours.value).toFixed(2) : '0.00'
)

const groups = computed(() => {
  const map = {}
  seats.value.forEach(seat => {
    if (!map[seat.areaId]) {
      map[seat.areaId] = { name: seat.areaName || '未分区', seats: [] }
    }
    map[seat.areaId].seats.push(seat)
  })
  return Object.values(map)
})

const seatClass = seat => {
  if (seat.status === 2) return 'busy'
  if (seat.status === 0) return 'off'
  return 'free'
}

const loadStore = async () => {
  const res = await getStore(storeId)
  store.value = res.data || {}
}

const loadSeats = async (preserveSelection = false) => {
  if (startSlot.value >= endSlot.value) {
    showToast('结束时段需大于开始时段')
    return
  }
  const selectedId = selectedSeat.value ? selectedSeat.value.id : null
  loading.value = true
  try {
    const res = await getSeatMap({
      storeId,
      date: date.value,
      startSlot: startSlot.value,
      endSlot: endSlot.value
    })
    seats.value = res.data || []
    if (preserveSelection && selectedId) {
      const still = seats.value.find(seat => seat.id === selectedId && seat.status === 1)
      if (still) {
        selectedSeat.value = still
      } else {
        selectedSeat.value = null
        showToast('你选择的座位状态已变化')
      }
    } else {
      selectedSeat.value = null
    }
  } finally {
    loading.value = false
  }
}

const onDateChange = value => {
  date.value = value
  loadSeats()
}

const selectSeat = seat => {
  if (seat.status === 2) {
    showToast('该座位已被预约')
    return
  }
  if (seat.status === 0) {
    showToast('该座位已停用')
    return
  }
  selectedSeat.value =
    selectedSeat.value && selectedSeat.value.id === seat.id ? null : seat
}

const createOrder = async () => {
  if (!selectedSeat.value) {
    showToast('请先选择座位')
    return
  }
  if (startSlot.value >= endSlot.value) {
    showToast('时段不合法')
    return
  }
  creating.value = true
  try {
    const res = await createReservation({
      seatId: selectedSeat.value.id,
      bizDate: date.value,
      slotStart: startSlot.value,
      slotEnd: endSlot.value
    })
    currentOrder.value = res.data
    payVisible.value = true
    await loadSeats()
  } finally {
    creating.value = false
  }
}

const onPaySelect = async action => {
  try {
    await payReservation(currentOrder.value.id, action.value)
    payVisible.value = false
    showToast('支付成功')
    router.replace('/orders')
  } catch (e) {
    /* 错误已由拦截器提示 */
  }
}

const onPayCancel = () => {
  showToast('订单已保留 15 分钟，可到「我的预约」继续支付')
}

let socket = null
let reconnectTimer = null
let reloadTimer = null
const wsConnected = ref(false)

const connectSocket = () => {
  if (!storeId) return
  const protocol = location.protocol === 'https:' ? 'wss' : 'ws'
  const base = import.meta.env.VITE_WS_BASE || `${protocol}://${location.host}`
  socket = new WebSocket(`${base}/ws/${storeId}`)
  socket.onopen = () => {
    wsConnected.value = true
  }
  socket.onmessage = event => {
    try {
      const message = JSON.parse(event.data)
      if (message.type === 'SEAT_CHANGED') {
        clearTimeout(reloadTimer)
        reloadTimer = setTimeout(() => loadSeats(true), 300)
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
  await loadStore()
  await loadSeats()
  connectSocket()
})

onUnmounted(() => {
  clearTimeout(reconnectTimer)
  clearTimeout(reloadTimer)
  if (socket) {
    socket.onclose = null
    socket.close()
  }
})
</script>

<style scoped>
.booking-page {
  min-height: 100%;
  padding-bottom: 92px;
}

.booking-body {
  padding-top: 6px;
}

.date-row {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding-bottom: 4px;
}

.date-chip {
  flex: 0 0 auto;
  width: 66px;
  padding: 8px 0;
  border-radius: 12px;
  background: #fff;
  text-align: center;
  border: 1px solid transparent;
  transition: all 0.15s;
}

.date-chip.active {
  background: #e6f6f3;
  border-color: #2f9e8f;
}

.date-label {
  display: block;
  font-size: 12px;
  color: #6b807c;
}

.date-chip.active .date-label {
  color: #2f9e8f;
}

.date-value {
  display: block;
  font-size: 13px;
  font-weight: 600;
  margin-top: 2px;
}

.slot-menu {
  border-radius: 12px;
  overflow: hidden;
}

.seats-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.legend {
  display: flex;
  gap: 10px;
  font-size: 11px;
  color: #6b807c;
  font-weight: 400;
}

.dot {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 2px;
  margin-right: 4px;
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

.loading {
  display: flex;
  justify-content: center;
  padding: 30px 0;
}

.empty {
  text-align: center;
  padding: 30px 0;
}

.area-block {
  margin-bottom: 16px;
}

.area-title {
  font-size: 13px;
  font-weight: 600;
  color: #2a4a45;
  margin: 8px 0;
  padding-left: 8px;
  border-left: 3px solid #2f9e8f;
}

.seat-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.seat {
  width: calc(20% - 7px);
  aspect-ratio: 1 / 0.82;
  border-radius: 10px;
  border: 1px solid transparent;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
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

.seat.selected {
  background: #2f9e8f;
  border-color: #2f9e8f;
  color: #fff;
  box-shadow: 0 6px 14px rgba(47, 158, 143, 0.35);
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
