<template>
  <div class="page">
    <div class="hero">
      <h1>静舍自习室</h1>
      <p>安静的空间，专注的时光</p>
    </div>

    <div class="page-body">
      <div class="section-title">附近门店</div>

      <van-loading v-if="loading" class="loading" size="24" />
      <div
        v-for="store in stores"
        :key="store.id"
        class="card store-card"
        @click="goBooking(store)"
      >
        <div class="store-head">
          <div class="store-name">{{ store.name }}</div>
          <van-tag :type="store.status === 1 ? 'success' : 'default'">
            {{ store.status === 1 ? '营业中' : '打烊' }}
          </van-tag>
        </div>
        <div class="store-address">{{ store.address }}</div>
        <div class="store-meta">
          <span>营业时间 {{ shortTime(store.openTime) }} - {{ shortTime(store.closeTime) }}</span>
          <van-icon name="arrow" />
        </div>
      </div>

      <van-empty v-if="!loading && !stores.length" description="暂无门店" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getStores } from '../../api'

const router = useRouter()
const stores = ref([])
const loading = ref(false)

const shortTime = time => (time ? time.slice(0, 5) : '--:--')

const load = async () => {
  loading.value = true
  try {
    const res = await getStores()
    stores.value = res.data || []
  } finally {
    loading.value = false
  }
}

const goBooking = store => {
  if (store.status !== 1) {
    showToast('门店当前未营业')
    return
  }
  router.push({ path: '/booking', query: { storeId: store.id } })
}

onMounted(load)
</script>

<style scoped>
.loading {
  display: flex;
  justify-content: center;
  padding: 30px 0;
}

.store-card {
  padding: 16px;
  margin-bottom: 12px;
}

.store-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.store-name {
  font-size: 16px;
  font-weight: 600;
  color: #12302c;
}

.store-address {
  font-size: 13px;
  color: #6b807c;
  margin-bottom: 10px;
}

.store-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 12px;
  color: #8a9b98;
}
</style>
