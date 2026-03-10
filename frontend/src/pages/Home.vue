<template>
  <div class="home-page">
    <!-- 全局导航栏 -->
    <nav class="navbar">
      <div class="nav-container">
        <div class="logo">健身平台</div>
        <div class="nav-links">
          <router-link to="/">首页</router-link>
          <router-link to="/courses">课程列表</router-link>
          <router-link to="/profile">个人中心</router-link>
          <router-link to="/login">登录</router-link>
        </div>
      </div>
    </nav>

    <!-- 欢迎区 -->
    <header class="hero">
      <div class="hero-content">
        <h1>欢迎来到健身平台</h1>
        <p>发现适合你的运动，开启健康生活</p>
        <button class="btn-primary" @click="goToCourses">开始训练</button>
      </div>
    </header>

    <!-- 推荐课程 -->
    <section class="recommend">
      <h2>推荐课程</h2>
      <div class="course-grid">
        <div 
          class="course-card" 
          v-for="item in recommendCourses" 
          :key="item.id"
          @click="goToCourseDetail(item.id)"
        >
          <h3>{{ item.title }}</h3>
          <p>{{ item.desc }}</p>
        </div>
      </div>
      <button class="more-btn" @click="goToCourses">查看全部课程</button>
    </section>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const recommendCourses = ref([
  { id: 1, title: '7天燃脂计划', desc: '高效燃脂，轻松瘦身' },
  { id: 2, title: '核心力量训练', desc: '强化核心，提升稳定性' }
])

const goToCourseDetail = (courseId) => {
  router.push(`/course/${courseId}`)
}

const goToCourses = () => {
  router.push('/courses')
}
</script>

<style scoped>
/* 全局导航栏 */
.navbar {
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 1rem 0;
}
.nav-container {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 2rem;
}
.logo {
  font-size: 1.5rem;
  font-weight: bold;
  color: #646cff;
}
.nav-links a {
  margin-left: 2rem;
  text-decoration: none;
  color: #333;
  font-weight: 500;
}
.nav-links a.router-link-active {
  color: #646cff;
}
.nav-links a:hover {
  color: #535bf2;
}

/* 欢迎区 */
.hero {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 4rem 2rem;
  text-align: center;
}
.hero h1 {
  font-size: 2.5rem;
  margin-bottom: 1rem;
}
.hero p {
  font-size: 1.2rem;
  margin-bottom: 2rem;
}
.btn-primary {
  background: #fff;
  color: #646cff;
  border: none;
  padding: 0.8rem 2rem;
  border-radius: 8px;
  font-size: 1rem;
  cursor: pointer;
  transition: all 0.3s ease;
}
.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(100, 108, 255, 0.3);
}

/* 推荐课程 */
.recommend {
  max-width: 1200px;
  margin: 3rem auto;
  padding: 0 2rem;
}
.recommend h2 {
  font-size: 1.8rem;
  margin-bottom: 2rem;
  color: #222;
}
.course-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 1.5rem;
}
.course-card {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 12px;
  padding: 1.5rem;
  cursor: pointer;
  transition: all 0.3s ease;
}
.course-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
  border-color: #646cff;
  background-color: #f8f9ff;
}
.course-card h3 {
  font-size: 1.2rem;
  margin-bottom: 0.5rem;
  color: #333;
}
.course-card p {
  color: #666;
  font-size: 0.9rem;
}
.more-btn {
  margin-top: 2rem;
  padding: 0.8rem 2rem;
  background-color: #646cff;
  color: #fff;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 1rem;
  transition: background-color 0.3s ease;
}
.more-btn:hover {
  background-color: #535bf2;
}
</style>