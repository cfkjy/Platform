<template>
  <div class="page orders-page">
    <van-nav-bar title="我的预约" fixed placeholder />

    <van-tabs v-model:active="active" sticky offset-top="46" @change="load">
      <van-tab v-for="tab in tabs" :key="tab.name" :title="tab.name" />
    </van-tabs>

    <div class="page-body">
      <van-loading v-if="loading" class="loading" size="24" />

      <div v-for="item in records" :key="item.id" class="card order-card">
        <div class="order-head">
          <span class="order-no">{{ item.reservationNo }}</span>
          <van-tag :type="statusMap[item.status].type">
            {{ statusMap[item.status].text }}
          </van-tag>
        </div>

        <div class="order-main">
          <div class="seat">{{ item.seatNo }} · {{ item.areaName }}</div>
          <div class="muted">
            {{ item.bizDate }} {{ shortTime(item.startTime) }} - {{ shortTime(item.endTime) }}
          </div>
        </div>

        <div class="order-foot">
          <span class="amount">¥{{ item.amount }}</span>
          <div class="actions">
            <van-button
              v-if="item.status === 0"
              size="small"
              type="primary"
              round
              @click="openPay(item)"
            >
              去支付
            </van-button>
            <van-button
              v-if="item.status === 0 || item.status === 1"
              size="small"
              plain
              round
              @click="cancel(item)"
            >
              取消
            </van-button>
            <van-button
              v-if="item.status === 1 || item.status === 2"
              size="small"
              plain
              round
              @click="showCode(item)"
            >
              核销码
            </van-button>
          </div>
        </div>
      </div>

      <van-empty v-if="!loading && !records.length" description="暂无预约" />
    </div>

    <van-action-sheet
      v-model:show="payVisible"
      title="选择支付方式"
      :actions="payActions"
      cancel-text="取消"
      @select="onPaySelect"
    />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { showConfirmDialog, showDialog, showToast } from 'vant'
import { cancelReservation, getMyReservations, payReservation } from '../../api'

const tabs = [
  { name: '全部', value: null },
  { name: '待支付', value: 0 },
  { name: '已预约', value: 1 },
  { name: '使用中', value: 2 },
  { name: '已完成', value: 3 }
]

const active = ref(0)
const records = ref([])
const loading = ref(false)
const payVisible = ref(false)
const currentOrder = ref(null)

const payActions = [
  { name: '微信支付（模拟）', value: 1 },
  { name: '会员次卡（扣 1 次）', value: 2 }
]

const statusMap = {
  0: { text: '待支付', type: 'warning' },
  1: { text: '已预约', type: 'primary' },
  2: { text: '使用中', type: 'success' },
  3: { text: '已完成', type: 'default' },
  4: { text: '已取消', type: 'danger' },
  5: { text: '已过期', type: 'default' }
}

const shortTime = time => (time ? time.slice(11, 16) : '-')

const load = async () => {
  loading.value = true
  try {
    const res = await getMyReservations({
      page: 1,
      pageSize: 50,
      status: tabs[active.value].value
    })
    records.value = res.data.records || []
  } finally {
    loading.value = false
  }
}

const openPay = item => {
  currentOrder.value = item
  payVisible.value = true
}

const onPaySelect = async action => {
  try {
    await payReservation(currentOrder.value.id, action.value)
    payVisible.value = false
    showToast('支付成功')
    load()
  } catch (e) {
    /* 错误已提示 */
  }
}

const cancel = async item => {
  try {
    await showConfirmDialog({ title: '取消预约', message: '确定取消该预约吗？' })
    await cancelReservation(item.id, '用户取消')
    showToast('已取消')
    load()
  } catch (e) {
    /* 用户取消或接口失败 */
  }
}

const showCode = item => {
  showDialog({ title: '到店出示核销码', message: item.verifyCode })
}

onMounted(load)
</script>

<style scoped>
.orders-page {
  padding-bottom: 76px;
}

.loading {
  display: flex;
  justify-content: center;
  padding: 30px 0;
}

.order-card {
  padding: 14px;
  margin-bottom: 12px;
}

.order-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 10px;
  border-bottom: 1px dashed #eef2f1;
}

.order-no {
  font-size: 12px;
  color: #6b807c;
}

.order-main {
  padding: 12px 0;
}

.seat {
  font-size: 16px;
  font-weight: 600;
  color: #12302c;
  margin-bottom: 4px;
}

.order-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.actions {
  display: flex;
  gap: 8px;
}
</style>
