<template>
  <div class="course-detail">
    <h1>{{ course.title }}</h1>
    <p>{{ course.desc }}</p>
    <div class="video-player">
      <p>[ 这里是视频播放区域 ]</p>
    </div>
    <div class="plan">
      <h3>训练计划</h3>
      <ul>
        <li v-for="(step, idx) in course.plan" :key="idx">{{ step }}</li>
      </ul>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const courseId = route.params.id

// 这里可以替换为从 API 获取数据
const course = ref({
  id: courseId,
  title: '7天燃脂计划',
  desc: '每天20分钟，高效燃脂',
  plan: [
    '第1天：全身激活',
    '第2天：核心训练',
    '第3天：下肢燃脂'
  ]
})
</script>

<style scoped>
.course-detail { padding: 2rem; }
.video-player { background: #f5f5f5; padding: 2rem; text-align: center; margin: 1rem 0; }
.plan { margin-top: 2rem; }
</style>