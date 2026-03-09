<template>
  <div class="course-list-page">
    <h1>全部课程</h1>
    <div class="filter">
      <button @click="filterByType('all')">全部</button>
      <button @click="filterByType('cardio')">有氧</button>
      <button @click="filterByType('strength')">力量</button>
    </div>
    <div class="course-grid">
      <div class="course-card" v-for="course in filteredCourses" :key="course.id">
        <h3>{{ course.title }}</h3>
        <p>类型: {{ course.type }}</p>
        <p>时长: {{ course.duration }} 分钟</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

const allCourses = ref([
  { id: 1, title: 'HIIT 高强度间歇', type: 'cardio', duration: 20 },
  { id: 2, title: '哑铃力量训练', type: 'strength', duration: 30 },
  { id: 3, title: '瑜伽拉伸', type: 'cardio', duration: 45 }
])

const currentFilter = ref('all')

const filteredCourses = computed(() => {
  if (currentFilter.value === 'all') return allCourses.value
  return allCourses.value.filter(c => c.type === currentFilter.value)
})

const filterByType = (type) => {
  currentFilter.value = type
}
</script>

<style scoped>
.course-list-page { padding: 2rem; }
.filter { margin: 1rem 0; }
.filter button { margin-right: 0.5rem; padding: 0.5rem 1rem; }
.course-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: 1rem; }
.course-card { padding: 1rem; border: 1px solid #eee; border-radius: 8px; }
</style>