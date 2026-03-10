<template>
  <div class="profile">
    <div class="user-info">
      <h2>我的信息</h2>
      <p>用户名: {{ user.name }}</p>
      <p>运动总时长: {{ user.totalDuration }} 分钟</p>
    </div>
    <div class="my-courses">
      <h3>我的课程</h3>
      <ul>
        <li v-for="item in myCourses" :key="item.id">{{ item.title }}</li>
      </ul>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const user = ref({
  name: '健身小白',
  totalDuration: 120
})

const myCourses = ref([
  { id: 1, title: '7天燃脂计划' },
  { id: 2, title: '核心力量训练' }
])
</script>

<style scoped>
.profile { padding: 2rem; }
.user-info, .my-courses { margin-bottom: 2rem; }
</style>