<template>
  <div class="app-shell">
    <router-view />
    <van-tabbar route active-color="#2f9e8f" inactive-color="#8a9b98" fixed safe-area-inset-bottom>
      <van-tabbar-item replace to="/home" icon="shop-o">首页</van-tabbar-item>
      <van-tabbar-item replace to="/orders" icon="orders-o">我的预约</van-tabbar-item>
      <van-tabbar-item replace to="/mine" icon="user-o">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<style scoped>
.app-shell {
  min-height: 100%;
}
</style>
