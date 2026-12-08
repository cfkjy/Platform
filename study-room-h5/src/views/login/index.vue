<template>
  <div class="login">
    <div class="login-hero">
      <div class="logo">静</div>
      <h1>静舍自习室</h1>
      <p>选好座位，专注当下</p>
    </div>

    <div class="login-card">
      <div class="section-title">微信一键登录（本地模拟）</div>
      <van-field
        v-model="code"
        label="登录码"
        placeholder="输入任意登录码"
        clearable
        @keyup.enter="submit"
      />
      <van-button
        type="primary"
        block
        round
        class="login-btn"
        :loading="loading"
        @click="submit"
      >
        登 录
      </van-button>
      <p class="muted tip">
        本地联调未配置微信 appid，输入任意登录码即可创建并进入账号。
      </p>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { login } from '../../api'

const route = useRoute()
const router = useRouter()
const code = ref('h5_demo')
const loading = ref(false)

const submit = async () => {
  if (!code.value.trim()) {
    showToast('请输入登录码')
    return
  }
  loading.value = true
  try {
    const res = await login(code.value.trim())
    localStorage.setItem('h5_token', res.data.token)
    localStorage.setItem('h5_name', res.data.nickname || '微信用户')
    showToast('登录成功')
    router.replace(route.query.redirect || '/home')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login {
  min-height: 100%;
  background: #f2f6f5;
}

.login-hero {
  background: radial-gradient(circle at 20% 10%, #2f7e73, #102a26 70%);
  color: #fff;
  padding: 70px 28px 90px;
  border-radius: 0 0 40px 40px;
}

.logo {
  width: 54px;
  height: 54px;
  border-radius: 16px;
  background: linear-gradient(135deg, #4fd1c5, #2f9e8f);
  color: #0b1f1c;
  font-size: 26px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 18px;
}

.login-hero h1 {
  margin: 0 0 6px;
  font-size: 28px;
}

.login-hero p {
  margin: 0;
  color: #a8c9c3;
  font-size: 14px;
}

.login-card {
  margin: -46px 18px 0;
  background: #fff;
  border-radius: 18px;
  padding: 22px 18px;
  box-shadow: 0 14px 40px rgba(15, 46, 43, 0.12);
}

.login-btn {
  margin-top: 18px;
  background: #2f9e8f;
  border-color: #2f9e8f;
}

.tip {
  margin: 14px 2px 0;
  line-height: 1.6;
}
</style>
