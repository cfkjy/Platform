<template>
  <div class="page">
    <div class="mine-hero">
      <div class="avatar">{{ initial }}</div>
      <div>
        <h1>{{ name }}</h1>
        <p>欢迎来到静舍自习室</p>
      </div>
    </div>

    <div class="page-body">
      <div class="section-title">我的会员卡</div>

      <div v-if="card" class="card member-card">
        <div class="member-top">
          <span class="member-type">{{ card.type === 1 ? '次卡' : '储值卡' }}</span>
          <span class="muted">卡号 {{ card.cardNo }}</span>
        </div>
        <div class="member-value">
          <template v-if="card.type === 1">
            <strong>{{ card.remainCount }}</strong><span> 次</span>
          </template>
          <template v-else>
            <strong>¥{{ card.balance }}</strong>
          </template>
        </div>
        <div class="muted">有效期至 {{ fmtDate(card.expireTime) }}</div>
      </div>

      <van-cell v-else title="暂无会员卡" label="可联系门店前台办理" icon="card" />

      <div class="section-title">账号</div>
      <van-cell-group inset>
        <van-cell title="昵称" :value="name" />
        <van-cell title="登录状态" value="已登录" />
      </van-cell-group>

      <div class="logout">
        <van-button block round plain type="danger" @click="logout">退出登录</van-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { getMemberCard } from '../../api'

const router = useRouter()
const name = ref(localStorage.getItem('h5_name') || '微信用户')
const initial = computed(() => name.value.slice(0, 1))
const card = ref(null)

const fmtDate = time => (time ? time.replace('T', ' ').slice(0, 10) : '-')

const loadCard = async () => {
  try {
    const res = await getMemberCard()
    card.value = res.data
  } catch (e) {
    card.value = null
  }
}

const logout = () => {
  localStorage.removeItem('h5_token')
  localStorage.removeItem('h5_name')
  showToast('已退出登录')
  router.replace('/login')
}

onMounted(loadCard)
</script>

<style scoped>
.mine-hero {
  background: linear-gradient(135deg, #173b36, #2f7e73);
  color: #fff;
  padding: 36px 22px 40px;
  border-radius: 0 0 24px 24px;
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar {
  width: 58px;
  height: 58px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.16);
  border: 1px solid rgba(255, 255, 255, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: 700;
}

.mine-hero h1 {
  margin: 0 0 4px;
  font-size: 20px;
}

.mine-hero p {
  margin: 0;
  color: #bfe0da;
  font-size: 13px;
}

.member-card {
  padding: 18px;
  background: linear-gradient(135deg, #1f4a44, #2f7e73);
  color: #fff;
}

.member-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.member-top .muted {
  color: #bfe0da;
}

.member-type {
  font-size: 13px;
  padding: 3px 10px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.16);
}

.member-value {
  margin: 18px 0 6px;
}

.member-value strong {
  font-size: 34px;
}

.member-card .muted {
  color: #bfe0da;
}

.logout {
  margin: 28px 4px 10px;
}
</style>
