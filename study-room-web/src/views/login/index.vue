<template>
  <div class="login-page">
    <div class="brand-panel">
      <div class="brand-badge">STUDY SPACE</div>
      <h1>静舍自习室<br />预约与会员管理平台</h1>
      <p class="sub">座位时段可视化 · 并发预约防超卖 · 扫码核销 · 实时座位状态</p>
      <ul class="feature-list">
        <li>30 分钟粒度时段预约，座位图实时展示占用状态</li>
        <li>Redis 分布式锁 + 数据库唯一索引双层防超卖</li>
        <li>超时未支付自动取消，座位自动释放</li>
      </ul>
    </div>

    <div class="form-panel">
      <div class="form-card">
        <h2>管理端登录</h2>
        <p class="muted">默认账号 admin / 123456</p>
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          @keyup.enter="submit"
        >
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" size="large" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              size="large"
              type="password"
              show-password
              placeholder="请输入密码"
            />
          </el-form-item>
          <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="submit">
            登 录
          </el-button>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '../../api'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: 'admin', password: '123456' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const submit = () => {
  formRef.value.validate(async valid => {
    if (!valid) return
    loading.value = true
    try {
      const res = await login(form)
      localStorage.setItem('admin_token', res.data.token)
      localStorage.setItem('admin_name', res.data.name || res.data.username)
      ElMessage.success('登录成功')
      router.push('/')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.login-page {
  height: 100%;
  display: flex;
}

.brand-panel {
  flex: 1.2;
  background: radial-gradient(circle at 20% 20%, #1f4a44, #0d211e 70%);
  color: #fff;
  padding: 80px 72px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.brand-badge {
  display: inline-block;
  width: fit-content;
  padding: 6px 14px;
  border: 1px solid rgba(79, 209, 197, 0.5);
  border-radius: 999px;
  color: #4fd1c5;
  font-size: 12px;
  letter-spacing: 3px;
  margin-bottom: 28px;
}

.brand-panel h1 {
  font-size: 40px;
  line-height: 1.3;
  margin: 0 0 18px;
  font-weight: 700;
}

.sub {
  color: #9fc2bc;
  font-size: 15px;
  margin: 0 0 32px;
}

.feature-list {
  margin: 0;
  padding-left: 18px;
  color: #c7ded9;
  line-height: 2.1;
  font-size: 14px;
}

.form-panel {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f9f8;
  padding: 40px;
}

.form-card {
  width: 380px;
  background: #fff;
  border-radius: 18px;
  padding: 40px 36px;
  box-shadow: 0 20px 60px rgba(15, 46, 43, 0.12);
}

.form-card h2 {
  margin: 0 0 6px;
  font-size: 24px;
  color: #12302c;
}

.form-card .muted {
  margin: 0 0 24px;
}

.login-btn {
  width: 100%;
  margin-top: 8px;
  background: #2f9e8f;
  border-color: #2f9e8f;
}

.login-btn:hover {
  background: #27867a;
  border-color: #27867a;
}

@media (max-width: 900px) {
  .brand-panel {
    display: none;
  }
}
</style>
