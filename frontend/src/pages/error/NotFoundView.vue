<template>
  <div class="not-found-page">
    <div class="not-found-box">
      <h1>404</h1>
      <p>抱歉，您访问的页面不存在</p>
      <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
    </div>
  </div>
</template>

<script setup>
// 空脚本即可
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