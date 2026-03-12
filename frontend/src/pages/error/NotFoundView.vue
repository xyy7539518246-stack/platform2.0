<template>
  <div class="not-found-page">
    <div class="not-found-box">
      <h1>404</h1>
      <p>抱歉，您访问的页面不存在</p>
      <el-button type="primary" @click="handleBackToHome">返回首页</el-button>
    </div>
  </div>
</template>

<script setup>import { useRouter } from 'vue-router'

const router = useRouter()

const handleBackToHome = () => {
  // 获取用户角色
  const role = localStorage.getItem('role') || sessionStorage.getItem('role')
  
  console.log('当前用户角色:', role)
  
  // 根据角色跳转到对应的首页
  if (role === 'ADMIN') {
    router.push('/admin/dashboard')
  } else {
    router.push('/')
  }
}
</script>

<style scoped>
.not-found-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
}

.not-found-box {
  text-align: center;
}

.not-found-box h1 {
  font-size: 80px;
  color: #667eea;
  margin-bottom: 20px;
}

.not-found-box p {
  font-size: 18px;
  color: #666;
  margin-bottom: 30px;
}
</style>