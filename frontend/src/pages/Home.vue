<template>
  <div class="home-page">
    <!-- 全局导航栏 -->
    <nav class="navbar">
      <div class="nav-container">
        <div class="logo">跃健定制</div>
        <div class="nav-links">
          <router-link to="/" class="nav-link">首页</router-link>
          <router-link to="/courses" class="nav-link">课程列表</router-link>
          <router-link to="/profile" class="nav-link" v-if="isLogin">个人中心</router-link>
          <!-- 登录状态展示 -->
          <template v-if="isLogin">
            <span class="user-name-tag">{{ username }}</span>
            <a @click.prevent="handleLogout" class="logout-btn">退出登录</a>
          </template>
          <template v-else>
            <router-link to="/login" class="nav-link login-btn">登录</router-link>
            <router-link to="/register" class="nav-link register-btn">注册</router-link>
          </template>
        </div>
      </div>
    </nav>

    <!-- 欢迎区 -->
    <header class="hero">
      <div class="hero-content">
        <h1>欢迎来到跃健定制</h1>
        <p>发现适合你的运动，开启健康生活</p>
        <button class="btn-primary" @click="goToCourses">开始训练</button>
      </div>
    </header>

    <!-- 推荐健身计划模块 -->
    <section class="recommend-section">
      <h2 class="section-title">推荐健身计划</h2>
      <div class="plan-grid">
        <div 
          class="plan-card" 
          v-for="item in recommendPlans" 
          :key="item.id"
          @click="openPreview('plan', item)"
        >
          <div class="plan-card-header">
            <span class="plan-tag">{{ item.type }}</span>
          </div>
          <div class="plan-card-body">
            <h3>{{ item.title }}</h3>
            <p>{{ item.shortDesc }}</p>
          </div>
          <div class="plan-card-footer">
            <span class="cycle">{{ item.cycle }}</span>
            <span class="level">{{ item.level }}</span>
          </div>
        </div>
      </div>
      <button class="more-btn" @click="goToLogin">查看更多计划</button>
    </section>

    <!-- 动作库模块 -->
    <section class="recommend-section">
      <h2 class="section-title">精选动作库</h2>
      <div class="action-grid">
        <div 
          class="action-card" 
          v-for="item in recommendActions" 
          :key="item.id"
          @click="openPreview('action', item)"
        >
          <div class="action-card-body">
            <h3>{{ item.title }}</h3>
            <p>{{ item.part }} | {{ item.difficulty }}</p>
          </div>
        </div>
      </div>
      <button class="more-btn" @click="goToLogin">查看更多动作</button>
    </section>

    <!-- 饮食库模块 -->
    <section class="recommend-section">
      <h2 class="section-title">健康饮食库</h2>
      <div class="diet-grid">
        <div 
          class="diet-card" 
          v-for="item in recommendDiets" 
          :key="item.id"
          @click="openPreview('diet', item)"
        >
          <div class="diet-card-body">
            <h3>{{ item.title }}</h3>
            <p>{{ item.calorie }} | {{ item.type }}</p>
          </div>
        </div>
      </div>
      <button class="more-btn" @click="goToLogin">查看更多食谱</button>
    </section>

    <!-- 通用预览弹窗 -->
    <el-dialog 
      v-model="previewVisible" 
      :title="previewTitle" 
      width="700px"
      center
    >
      <div class="preview-content" v-if="previewType === 'plan' && currentItem">
        <div class="preview-row">
          <div class="preview-img">
            <img :src="currentItem.imageUrl" alt="plan-img">
          </div>
          <div class="preview-info">
            <p><strong>计划类型：</strong>{{ currentItem.type }}</p>
            <p><strong>训练周期：</strong>{{ currentItem.cycle }}</p>
            <p><strong>难度等级：</strong>{{ currentItem.level }}</p>
            <p><strong>核心作用：</strong>{{ currentItem.effect }}</p>
            <p><strong>训练肌群：</strong>{{ currentItem.muscles }}</p>
            <p><strong>所需器材：</strong>{{ currentItem.equipment }}</p>
          </div>
        </div>
        <div class="preview-desc">
          <h4>计划介绍</h4>
          <p>{{ currentItem.fullDesc }}</p>
        </div>
      </div>

      <div class="preview-content" v-if="previewType === 'action' && currentItem">
        <div class="preview-row">
          <div class="preview-img">
            <img :src="currentItem.imageUrl" alt="action-img">
          </div>
          <div class="preview-info">
            <p><strong>动作名称：</strong>{{ currentItem.title }}</p>
            <p><strong>训练肌群：</strong>{{ currentItem.part }}</p>
            <p><strong>难度等级：</strong>{{ currentItem.difficulty }}</p>
            <p><strong>核心作用：</strong>{{ currentItem.effect }}</p>
            <p><strong>所需器材：</strong>{{ currentItem.equipment }}</p>
            <p><strong>动作要点：</strong>{{ currentItem.points }}</p>
          </div>
        </div>
      </div>

      <div class="preview-content" v-if="previewType === 'diet' && currentItem">
        <div class="preview-row">
          <div class="preview-img">
            <img :src="currentItem.imageUrl" alt="diet-img">
          </div>
          <div class="preview-info">
            <p><strong>食谱名称：</strong>{{ currentItem.title }}</p>
            <p><strong>热量：</strong>{{ currentItem.calorie }}</p>
            <p><strong>适用类型：</strong>{{ currentItem.type }}</p>
            <p><strong>核心作用：</strong>{{ currentItem.effect }}</p>
            <p><strong>主要食材：</strong>{{ currentItem.ingredients }}</p>
            <p><strong>营养配比：</strong>{{ currentItem.nutrition }}</p>
          </div>
        </div>
        <div class="preview-desc">
          <h4>制作方法</h4>
          <p>{{ currentItem.cookMethod }}</p>
        </div>
      </div>

      <template #footer>
        <el-button @click="previewVisible = false">关闭预览</el-button>
        <el-button type="primary" @click="goToLogin">登录查看完整内容</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

// 登录状态判断
const isLogin = ref(false)
const username = ref('')

// 预览弹窗相关
const previewVisible = ref(false)
const previewType = ref('') // plan/action/diet
const currentItem = ref(null)

// 预览标题计算属性
const previewTitle = computed(() => {
  if (!currentItem.value) return ''
  switch (previewType.value) {
    case 'plan': return `${currentItem.value.title} - 详细信息`
    case 'action': return `${currentItem.value.title} - 动作详解`
    case 'diet': return `${currentItem.value.title} - 食谱详情`
    default: return '详情预览'
  }
})

// 推荐健身计划数据（纯前端展示）
const recommendPlans = ref([
  {
    id: 1,
    title: '4周减脂计划',
    shortDesc: '科学燃脂，塑造线条',
    fullDesc: '本计划通过4周循序渐进的有氧+力量训练，配合热量缺口饮食建议，帮助你安全减脂3-5kg，同时保留肌肉量，避免反弹。每周训练5天，包含2天休息日，适合零基础或初级健身者。',
    type: '减脂',
    cycle: '4周',
    level: '入门',
    effect: '燃脂塑形、提升代谢、改善体态',
    muscles: '全身肌群（侧重核心、腿部、背部）',
    equipment: '瑜伽垫、哑铃（可选）、跳绳（可选）',
    imageUrl: 'src/assets/images/减脂运动.png' // 占位图，可替换为实际图片
  },
  {
    id: 2,
    title: '增肌塑形计划',
    shortDesc: '强化肌肉，提升力量',
    fullDesc: '6周分化训练，聚焦胸、背、腿、肩四大肌群，每周4次力量训练+2次核心训练，配合高蛋白饮食，帮助你增加2-3kg瘦体重，提升基础代谢，塑造饱满肌肉线条，适合有一定训练基础的人群。',
    type: '增肌',
    cycle: '6周',
    level: '中级',
    effect: '增肌增重、提升力量、塑造肌肉线条',
    muscles: '胸肌、背阔肌、腿部肌群、肩部肌群、手臂',
    equipment: '杠铃、哑铃、卧推凳、龙门架',
    imageUrl: 'src/assets/images/增肌塑形.png'
  },
  {
    id: 3,
    title: '康复训练计划',
    shortDesc: '缓解疼痛，恢复功能',
    fullDesc: '8周低强度康复训练，针对久坐人群常见的腰颈肩问题，通过拉伸、核心稳定训练和姿势矫正，缓解慢性疼痛，恢复关节活动度，提升身体姿态，适合办公族和康复期人群。',
    type: '康复',
    cycle: '8周',
    level: '新手',
    effect: '缓解疼痛、改善体态、恢复关节功能',
    muscles: '核心肌群、肩颈肌群、腰背肌群',
    equipment: '瑜伽垫、泡沫轴、筋膜球',
    imageUrl: 'https://picsum.photos/id/3/600/400'
  }
])

// 推荐动作库数据（纯前端展示）
const recommendActions = ref([
  {
    id: 1,
    title: '标准俯卧撑',
    part: '胸肌/肱三头肌',
    difficulty: '入门',
    effect: '强化胸肌、手臂力量，提升核心稳定性',
    equipment: '无（或俯卧撑支架）',
    points: '双手与肩同宽，身体呈直线，下降时胸部接近地面，推起时手臂伸直',
    imageUrl: 'src/assets/images/标准俯卧撑.png'
  },
  {
    id: 2,
    title: '深蹲',
    part: '腿部/臀部',
    difficulty: '入门',
    effect: '强化大腿、臀部肌群，提升下肢力量和稳定性',
    equipment: '无（或杠铃/哑铃）',
    points: '双脚与肩同宽，臀部向后坐，膝盖不超过脚尖，下蹲至大腿与地面平行',
    imageUrl: 'src/assets/images/深蹲.png'
  },
  {
    id: 3,
    title: '平板支撑',
    part: '核心',
    difficulty: '中级',
    effect: '强化核心肌群，改善体态，预防腰背痛',
    equipment: '瑜伽垫',
    points: '前臂和脚尖支撑身体，身体呈直线，核心收紧，保持呼吸均匀',
    imageUrl: 'src/assets/images/平板支撑.png'
  }
])

// 推荐饮食库数据（纯前端展示）
const recommendDiets = ref([
  {
    id: 1,
    title: '鸡胸肉沙拉',
    calorie: '280kcal',
    type: '减脂餐',
    effect: '低卡高蛋白，补充优质蛋白，促进肌肉恢复',
    ingredients: '鸡胸肉、生菜、番茄、黄瓜、橄榄油、黑胡椒',
    nutrition: '蛋白质30g、碳水10g、脂肪8g',
    cookMethod: '1. 鸡胸肉用盐、黑胡椒腌制15分钟，水煮15分钟至熟透；2. 生菜、番茄、黄瓜洗净切块；3. 混合食材，淋上少量橄榄油和黑胡椒调味即可。',
    imageUrl: 'src/assets/images/鸡胸肉沙拉.png'
  },
  {
    id: 2,
    title: '增肌牛肉饭',
    calorie: '550kcal',
    type: '增肌餐',
    effect: '高蛋白高碳水，补充能量和蛋白质，促进肌肉合成',
    ingredients: '牛里脊、糙米、西兰花、胡萝卜、鸡蛋、生抽、蚝油',
    nutrition: '蛋白质40g、碳水60g、脂肪15g',
    cookMethod: '1. 糙米提前煮熟；2. 牛里脊切条，用生抽、蚝油腌制后炒熟；3. 西兰花、胡萝卜焯水，鸡蛋煎熟；4. 所有食材摆盘，淋上少量酱汁即可。',
    imageUrl: 'src/assets/images/增肌牛肉饭.png'
  },
  {
    id: 3,
    title: '燕麦水果碗',
    calorie: '320kcal',
    type: '早餐',
    effect: '慢碳早餐，提供持久能量，补充膳食纤维和维生素',
    ingredients: '即食燕麦、牛奶、香蕉、蓝莓、坚果、蜂蜜',
    nutrition: '蛋白质10g、碳水45g、脂肪10g',
    cookMethod: '1. 燕麦用温牛奶冲泡5分钟；2. 香蕉切片，蓝莓洗净，坚果切碎；3. 将水果和坚果铺在燕麦上，淋少量蜂蜜调味即可。',
    imageUrl: 'src/assets/images/燕麦水果碗.png'
  }
])

// 初始化登录状态
onMounted(() => {
  const token = localStorage.getItem('token') || sessionStorage.getItem('token')
  const storedUsername = localStorage.getItem('username') || sessionStorage.getItem('username')
  
  isLogin.value = !!token
  username.value = storedUsername || '用户'
})

// 打开预览弹窗
const openPreview = (type, item) => {
  previewType.value = type
  currentItem.value = item
  previewVisible.value = true
}

// 跳转课程列表
const goToCourses = () => {
  router.push('/courses')
}

// 跳转登录页
const goToLogin = () => {
  previewVisible.value = false // 先关闭弹窗
  ElMessage.info('请先登录，解锁完整内容')
  router.push('/login')
}

// 退出登录逻辑
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
      closeOnClickModal: false
    })
    
    // 清空登录信息
    const clearStorage = (storage) => {
      storage.removeItem('token')
      storage.removeItem('userId')
      storage.removeItem('username')
      storage.removeItem('role')
      storage.removeItem('expirationTime')
    }
    clearStorage(localStorage)
    clearStorage(sessionStorage)
    
    // 更新状态
    isLogin.value = false
    username.value = ''
    ElMessage.success('已安全退出登录')
    router.push('/login')
  } catch {
    // 取消退出
  }
}
</script>

<style scoped>
/* 全局样式 */
.home-page {
  min-height: 100vh;
  background-color: #f5f7fa;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

/* 导航栏样式 */
.navbar {
  background-color: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  padding: 1rem 0;
  position: sticky;
  top: 0;
  z-index: 100;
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
  font-weight: 700;
  color: #646cff;
  letter-spacing: 0.5px;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 1.5rem;
}

.nav-link {
  text-decoration: none;
  color: #333;
  font-weight: 500;
  font-size: 14px;
  padding: 0.5rem 0;
  position: relative;
  transition: color 0.2s ease;
}

.nav-link:hover {
  color: #646cff;
}

.nav-link.router-link-active {
  color: #646cff;
}

.nav-link.router-link-active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 2px;
  background-color: #646cff;
  border-radius: 1px;
}

.user-name-tag {
  color: #646cff;
  font-weight: 500;
  background-color: #f0f0ff;
  padding: 0.3rem 0.8rem;
  border-radius: 12px;
  font-size: 13px;
}

.login-btn {
  color: #646cff;
  border: 1px solid #646cff;
  padding: 0.5rem 1rem;
  border-radius: 6px;
}

.login-btn:hover {
  background-color: #f0f0ff;
}

.register-btn {
  color: #fff;
  background-color: #646cff;
  padding: 0.5rem 1rem;
  border-radius: 6px;
}

.register-btn:hover {
  background-color: #535bf2;
}

.logout-btn {
  color: #e74c3c;
  cursor: pointer;
  font-size: 14px;
  padding: 0.5rem 1rem;
  border: 1px solid #e74c3c;
  border-radius: 6px;
  transition: all 0.2s ease;
}

.logout-btn:hover {
  color: #fff;
  background-color: #e74c3c;
}

/* 欢迎区样式 */
.hero {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 5rem 2rem;
  text-align: center;
  position: relative;
  overflow: hidden;
}

.hero::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle at 20% 80%, rgba(255,255,255,0.1) 0%, transparent 40%);
}

.hero-content {
  position: relative;
  z-index: 1;
  max-width: 800px;
  margin: 0 auto;
}

.hero-content h1 {
  font-size: 2.5rem;
  margin-bottom: 1rem;
  font-weight: 600;
  letter-spacing: 1px;
}

.hero-content p {
  font-size: 1.2rem;
  margin-bottom: 2rem;
  opacity: 0.9;
}

.btn-primary {
  background: #fff;
  color: #646cff;
  border: none;
  padding: 0.9rem 2.5rem;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(100, 108, 255, 0.2);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(100, 108, 255, 0.3);
  color: #535bf2;
}

/* 通用模块样式 */
.recommend-section {
  max-width: 1200px;
  margin: 4rem auto;
  padding: 0 2rem;
}

.section-title {
  font-size: 1.8rem;
  margin-bottom: 2rem;
  color: #222;
  font-weight: 600;
  position: relative;
  padding-left: 1rem;
}

.section-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 1.5rem;
  background-color: #646cff;
  border-radius: 2px;
}

.more-btn {
  margin-top: 2rem;
  padding: 0.9rem 2.5rem;
  background-color: #646cff;
  color: #fff;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 1rem;
  font-weight: 500;
  transition: background-color 0.3s ease;
}

.more-btn:hover {
  background-color: #535bf2;
}

/* 健身计划卡片样式 */
.plan-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 2rem;
}

.plan-card {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 12px;
  padding: 0;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.plan-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1);
  border-color: #646cff;
}

.plan-card-header {
  padding: 1rem 1.5rem;
  background-color: #f8f9ff;
  border-bottom: 1px solid #eee;
}

.plan-tag {
  font-size: 12px;
  color: #646cff;
  background-color: #e0e7ff;
  padding: 0.2rem 0.6rem;
  border-radius: 4px;
}

.plan-card-body {
  padding: 1.5rem;
}

.plan-card-body h3 {
  font-size: 1.2rem;
  margin-bottom: 0.8rem;
  color: #333;
  font-weight: 600;
}

.plan-card-body p {
  color: #666;
  font-size: 0.9rem;
  line-height: 1.5;
}

.plan-card-footer {
  padding: 1rem 1.5rem;
  border-top: 1px solid #eee;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #999;
}

/* 动作库卡片样式 */
.action-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 1.5rem;
}

.action-card {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 12px;
  padding: 1.5rem;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.action-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
  border-color: #646cff;
}

.action-card-body h3 {
  font-size: 1.1rem;
  margin-bottom: 0.5rem;
  color: #333;
  font-weight: 600;
}

.action-card-body p {
  color: #666;
  font-size: 0.85rem;
}

/* 饮食库卡片样式 */
.diet-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 1.5rem;
}

.diet-card {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 12px;
  padding: 1.5rem;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.diet-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
  border-color: #646cff;
}

.diet-card-body h3 {
  font-size: 1.1rem;
  margin-bottom: 0.5rem;
  color: #333;
  font-weight: 600;
}

.diet-card-body p {
  color: #666;
  font-size: 0.85rem;
}

/* 预览弹窗样式 */
.preview-content {
  padding: 1rem 0;
}

.preview-row {
  display: flex;
  gap: 2rem;
  margin-bottom: 2rem;
}

.preview-img {
  flex: 1;
}

.preview-img img {
  width: 100%;
  height: 250px;
  object-fit: cover;
  border-radius: 8px;
}

.preview-info {
  flex: 1;
  line-height: 1.8;
}

.preview-info p {
  margin: 0.5rem 0;
  font-size: 14px;
}

.preview-desc {
  line-height: 1.8;
}

.preview-desc h4 {
  font-size: 16px;
  margin-bottom: 0.5rem;
  color: #333;
}

.preview-desc p {
  font-size: 14px;
  color: #666;
}

/* 响应式适配 */
@media (max-width: 768px) {
  .nav-container {
    flex-direction: column;
    gap: 1rem;
    padding: 1rem;
  }
  
  .nav-links {
    flex-wrap: wrap;
    justify-content: center;
    gap: 1rem;
  }
  
  .hero {
    padding: 3rem 1rem;
  }
  
  .hero-content h1 {
    font-size: 2rem;
  }
  
  .hero-content p {
    font-size: 1rem;
  }
  
  .recommend-section {
    margin: 2rem auto;
    padding: 0 1rem;
  }
  
  .plan-grid, .action-grid, .diet-grid {
    grid-template-columns: 1fr;
    gap: 1.5rem;
  }
  
  .preview-row {
    flex-direction: column;
    gap: 1rem;
  }
  
  .preview-img img {
    height: 200px;
  }
}

@media (max-width: 480px) {
  .logo {
    font-size: 1.2rem;
  }
  
  .hero-content h1 {
    font-size: 1.8rem;
  }
  
  .btn-primary, .more-btn {
    width: 100%;
    padding: 1rem;
  }
}
</style>