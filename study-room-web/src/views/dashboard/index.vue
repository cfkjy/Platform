<template>
  <div>
    <div class="welcome">
      <div>
        <h2>你好，{{ adminName }} 👋</h2>
        <p class="muted">今天也一起把自习室运营得井井有条吧。</p>
      </div>
      <div class="welcome-tag">实时座位 · 实时预约</div>
    </div>

    <div class="stat-grid" v-loading="loading">
      <div class="stat-card">
        <div class="stat-label">门店数量</div>
        <div class="stat-value">{{ stats.stores }}</div>
        <div class="stat-icon" style="background: #4fd1c5"><el-icon><Shop /></el-icon></div>
      </div>
      <div class="stat-card">
        <div class="stat-label">区域数量</div>
        <div class="stat-value">{{ stats.areas }}</div>
        <div class="stat-icon" style="background: #6c8cff"><el-icon><Grid /></el-icon></div>
      </div>
      <div class="stat-card">
        <div class="stat-label">座位总数</div>
        <div class="stat-value">{{ stats.seats }}</div>
        <div class="stat-icon" style="background: #f6a35c"><el-icon><Coordinate /></el-icon></div>
      </div>
      <div class="stat-card">
        <div class="stat-label">今日预约</div>
        <div class="stat-value">{{ stats.todayReservations }}</div>
        <div class="stat-icon" style="background: #e46b8a"><el-icon><Tickets /></el-icon></div>
      </div>
    </div>

    <div class="page-card" style="margin-top: 16px" v-loading="trendLoading">
      <div class="page-header" style="margin-bottom: 8px">
        <div class="page-title">营业趋势</div>
        <el-radio-group v-model="trendDays" size="small" @change="loadTrend">
          <el-radio-button :value="7">近 7 天</el-radio-button>
          <el-radio-button :value="14">近 14 天</el-radio-button>
          <el-radio-button :value="30">近 30 天</el-radio-button>
        </el-radio-group>
      </div>

      <div class="trend-summary">
        <div class="trend-item">
          <span class="muted">总营业额</span>
          <strong>¥{{ summary.turnover }}</strong>
        </div>
        <div class="trend-item">
          <span class="muted">有效订单</span>
          <strong>{{ summary.validCount }}</strong>
        </div>
        <div class="trend-item">
          <span class="muted">订单完成率</span>
          <strong>{{ summary.completionRate }}%</strong>
        </div>
        <div class="trend-item">
          <span class="muted">客单价</span>
          <strong>¥{{ summary.avgAmount }}</strong>
        </div>
      </div>

      <TrendChart
        :date-list="trend.dateList"
        :turnover-list="trend.turnoverList"
        :order-count-list="trend.orderCountList"
      />
    </div>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="14">
        <div class="page-card">
          <div class="page-header">
            <div class="page-title">功能导览</div>
          </div>
          <div class="quick-links">
            <router-link to="/store" class="quick-link">
              <el-icon><Shop /></el-icon>
              <span>配置门店营业时间</span>
            </router-link>
            <router-link to="/area" class="quick-link">
              <el-icon><Grid /></el-icon>
              <span>维护区域与单价</span>
            </router-link>
            <router-link to="/seat" class="quick-link">
              <el-icon><Coordinate /></el-icon>
              <span>批量生成座位 / 查看座位图</span>
            </router-link>
            <router-link to="/reservation" class="quick-link">
              <el-icon><Tickets /></el-icon>
              <span>预约查询与扫码核销</span>
            </router-link>
          </div>
        </div>
      </el-col>
      <el-col :span="10">
        <div class="page-card">
          <div class="page-header">
            <div class="page-title">系统信息</div>
          </div>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="后端">Spring Boot 3.2.5</el-descriptions-item>
            <el-descriptions-item label="数据库">MySQL + MyBatis-Plus</el-descriptions-item>
            <el-descriptions-item label="缓存">Redis（分布式锁 / 延时队列）</el-descriptions-item>
            <el-descriptions-item label="实时">WebSocket 座位广播</el-descriptions-item>
          </el-descriptions>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getAreas, getReportSummary, getReportTrend, getReservations, getSeats, getStores } from '../../api'
import TrendChart from '../../components/TrendChart.vue'

const adminName = localStorage.getItem('admin_name') || '管理员'
const loading = ref(false)
const stats = reactive({ stores: 0, areas: 0, seats: 0, todayReservations: 0 })

const trendDays = ref(7)
const trendLoading = ref(false)
const trend = ref({ dateList: [], turnoverList: [], orderCountList: [] })
const summary = ref({
  turnover: 0,
  orderCount: 0,
  validCount: 0,
  completionRate: 0,
  avgAmount: 0
})

const today = () => {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(
    d.getDate()
  ).padStart(2, '0')}`
}

const load = async () => {
  loading.value = true
  try {
    const storeRes = await getStores()
    const stores = storeRes.data || []
    stats.stores = stores.length
    if (stores.length) {
      const storeId = stores[0].id
      const [areaRes, seatRes] = await Promise.all([getAreas(storeId), getSeats({ storeId })])
      stats.areas = (areaRes.data || []).length
      stats.seats = (seatRes.data || []).length
    }
    const resRes = await getReservations({ page: 1, pageSize: 1, bizDate: today() })
    stats.todayReservations = resRes.data.total
  } finally {
    loading.value = false
  }
}

const loadTrend = async (days = trendDays.value) => {
  trendLoading.value = true
  try {
    const [trendRes, summaryRes] = await Promise.all([
      getReportTrend({ days }),
      getReportSummary({ days })
    ])
    trend.value = trendRes.data || { dateList: [], turnoverList: [], orderCountList: [] }
    summary.value = summaryRes.data || {
      turnover: 0,
      orderCount: 0,
      validCount: 0,
      completionRate: 0,
      avgAmount: 0
    }
  } finally {
    trendLoading.value = false
  }
}

onMounted(() => {
  load()
  loadTrend()
})
</script>

<style scoped>
.welcome {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(120deg, #173b36, #24564f);
  color: #fff;
  border-radius: 16px;
  padding: 26px 30px;
  margin-bottom: 18px;
}

.welcome h2 {
  margin: 0 0 6px;
  font-size: 22px;
}

.welcome .muted {
  color: #a8c9c3;
  margin: 0;
}

.welcome-tag {
  border: 1px solid rgba(79, 209, 197, 0.4);
  color: #4fd1c5;
  border-radius: 999px;
  padding: 8px 16px;
  font-size: 13px;
}

.quick-links {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.quick-link {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 16px;
  border-radius: 12px;
  background: #f5faf9;
  color: #2a4a45;
  text-decoration: none;
  font-size: 14px;
  transition: all 0.2s;
}

.quick-link:hover {
  background: #e6f6f3;
  color: #2f9e8f;
  transform: translateY(-2px);
}

.trend-summary {
  display: flex;
  flex-wrap: wrap;
  gap: 32px;
  padding: 6px 4px 14px;
  border-bottom: 1px solid #eef4f2;
  margin-bottom: 8px;
}

.trend-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.trend-item strong {
  font-size: 20px;
  color: #12302c;
}
</style>
