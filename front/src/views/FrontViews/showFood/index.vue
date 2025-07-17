<template>
  <div class="show-food-page">
    <!-- 顶部Banner -->
    <div class="banner">
      <img class="logo" src="https://img.icons8.com/color/96/000000/health-checkup.png" alt="logo" />
      <div class="banner-text">
        <h1>颐养中心精准配餐</h1>
        <p>科学营养 · 健康颐养 · 关爱每一餐</p>
      </div>
    </div>

    <!-- 今日菜品展示 -->
    <section class="today-food-section">
      <h2 class="section-title">
        今日菜品
        <span class="pro-tag">精准配餐</span>
      </h2>
      <div class="nutrition-tip">
        <span class="tip-icon">💡</span>
        <span>{{ nutritionTip }}</span>
      </div>
      <el-row :gutter="24">
        <el-col :span="8" v-for="meal in mealList" :key="meal.key">
          <div class="meal-block" :style="{ background: meal.bg }">
            <div class="meal-title">
              <span class="meal-icon">{{ meal.icon }}</span>
              {{ meal.label }}
            </div>
            <div class="meal-list">
              <el-tag v-for="item in todayFoods[meal.key]" :key="item.id" :type="meal.tagType" effect="plain">
                {{ item.foodName }}
              </el-tag>
            </div>
            <div class="meal-nutrition">
              <span v-for="nut in meal.nutrition" :key="nut" class="nutri-label">{{ nut }}</span>
            </div>
          </div>
        </el-col>
      </el-row>
    </section>

    <!-- 综合菜品图片展示 -->
    <section class="all-food-section">
      <h2 class="section-title">菜品欣赏 <span class="pro-tag">健康美味</span></h2>
      <el-row :gutter="24">
        <el-col :span="6" v-for="dish in allDishes" :key="dish.name">
          <el-card shadow="hover" class="food-card">
            <el-image :src="dish.img" fit="cover" class="food-img" />
            <div class="food-name">{{ dish.name }}</div>
            <div class="food-desc">{{ dish.desc }}</div>
            <div class="food-tags">
              <el-tag v-for="tag in dish.tags" :key="tag" type="info" size="small" effect="plain" class="dish-tag">{{ tag }}</el-tag>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </section>

    <!-- 底部标语 -->
    <footer class="footer">
      <span class="footer-icon">🏅</span>
      <span>科学配餐 · 健康每一天 · 颐养中心关爱您的每一餐</span>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const nutritionTips = [
  '均衡膳食，蛋白质摄入充足，适量蔬菜水果，低盐低油。',
  '多喝水，适量运动，保持良好作息。',
  '多吃新鲜蔬菜水果，补充维生素和矿物质。',
  '主食粗细搭配，荤素合理，营养均衡。',
  '少油少盐，远离高糖高脂肪食品。',
  '适量摄入优质蛋白，增强免疫力。',
  '多吃豆制品和奶类，补钙益健康。',
  '三餐定时定量，避免暴饮暴食。',
  '多晒太阳，促进钙吸收，预防骨质疏松。',
  '保持心情愉快，健康每一天。'
]
const nutritionTip = ref(nutritionTips[Math.floor(Math.random() * nutritionTips.length)])

const todayFoods = ref({
  breakfast: [],
  lunch: [],
  dinner: []
})

const mealList = [
  {
    key: 'breakfast',
    label: '早餐',
    icon: '☀️',
    tagType: 'success',
    bg: 'linear-gradient(120deg, #e0f7fa 0%, #fffde4 100%)',
    nutrition: ['高蛋白', '易消化']
  },
  {
    key: 'lunch',
    label: '午餐',
    icon: '🍱',
    tagType: 'warning',
    bg: 'linear-gradient(120deg, #fffde4 0%, #ffe0e0 100%)',
    nutrition: ['能量足', '均衡膳食']
  },
  {
    key: 'dinner',
    label: '晚餐',
    icon: '🌙',
    tagType: 'primary',
    bg: 'linear-gradient(120deg, #e0f7fa 0%, #e0e7ef 100%)',
    nutrition: ['低脂肪', '清淡']
  }
]

onMounted(async () => {
  try {
    const res = await request.get('/foodservice/today-diet')
    if (res && res.code === 200 && res.result && res.result.meals) {
      todayFoods.value.breakfast = res.result.meals.breakfast || []
      todayFoods.value.lunch = res.result.meals.lunch || []
      todayFoods.value.dinner = res.result.meals.dinner || []
    }
  } catch (e) {
    // 可选：错误处理
  }
})

const allDishes = ref([
  { name: '红烧肉', img: '/img/redmeat.png', desc: '色香味俱佳的红烧肉', tags: ['高能量', '适合体力劳动'] },
  { name: '小米粥', img: '/img/littlerice.png', desc: '养胃健康的小米粥', tags: ['易消化', '养胃'] },
  { name: '包子', img: '/img/baozi.png', desc: '松软可口的包子', tags: ['主食', '能量补充'] },
  { name: '咸鸭蛋', img: '/img/saltduckegg.png', desc: '流油的咸鸭蛋', tags: ['高蛋白', '适合老人'] },
  { name: '青菜', img: '/img/vegetable.png', desc: '新鲜爽口的青菜', tags: ['高纤维', '低脂肪'] },
  { name: '米饭', img: '/img/rice.png', desc: '香喷喷的米饭', tags: ['主食', '能量补充'] },
  { name: '西红柿炒蛋', img: '/img/tomatoegg.png', desc: '经典家常西红柿炒蛋', tags: ['高蛋白', '维生素丰富'] },
  { name: '馒头', img: '/img/chinesebread.png', desc: '松软的馒头', tags: ['主食', '易消化'] },
  { name: '紫菜汤', img: '/img/purplevegetable.png', desc: '鲜美的紫菜汤', tags: ['低脂肪', '富含矿物质'] },
])
</script>

<style scoped>
.show-food-page {
  background: linear-gradient(135deg, #f8fafc 0%, #e0e7ef 100%);
  min-height: 100vh;
  padding: 0 0 48px 0;
}
.banner {
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(90deg, #e0f7fa 0%, #fffde4 100%);
  border-radius: 0 0 32px 32px;
  padding: 32px 0 18px 0;
  margin-bottom: 24px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.04);
}
.logo {
  width: 64px;
  height: 64px;
  margin-right: 24px;
}
.banner-text h1 {
  font-size: 2.2rem;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 6px;
  letter-spacing: 2px;
}
.banner-text p {
  font-size: 1.1rem;
  color: #888;
  letter-spacing: 1px;
}
.section-title {
  font-size: 1.5rem;
  font-weight: bold;
  margin-bottom: 18px;
  color: #333;
  letter-spacing: 2px;
  display: flex;
  align-items: center;
  gap: 12px;
}
.pro-tag {
  margin-left: 8px;
  background: #e0f7fa;
  color: #26a69a;
  border-radius: 6px;
  font-size: 0.95rem;
  padding: 2px 8px;
}
.nutrition-tip {
  display: flex;
  align-items: center;
  background: #e0f7fa;
  border-radius: 8px;
  padding: 8px 16px;
  color: #409eff;
  font-size: 1rem;
  margin-bottom: 18px;
  gap: 8px;
}
.tip-icon {
  font-size: 1.2rem;
}
.today-food-section {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.06);
  padding: 32px 24px 24px 24px;
  margin-bottom: 36px;
}
.meal-block {
  border-radius: 12px;
  padding: 18px 12px 12px 12px;
  min-height: 140px;
  box-shadow: 0 1px 6px rgba(0,0,0,0.04);
  margin-bottom: 8px;
  background: #f6faff;
  position: relative;
  transition: box-shadow 0.2s;
}
.meal-block:hover {
  box-shadow: 0 4px 16px rgba(64,158,255,0.10);
}
.meal-title {
  font-size: 1.1rem;
  font-weight: 600;
  margin-bottom: 10px;
  color: #409eff;
  display: flex;
  align-items: center;
  gap: 6px;
}
.meal-icon {
  font-size: 1.2rem;
}
.meal-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 8px;
}
.meal-nutrition {
  margin-top: 6px;
}
.nutri-label {
  display: inline-block;
  background: #e0f7fa;
  color: #26a69a;
  border-radius: 6px;
  font-size: 0.85rem;
  padding: 2px 8px;
  margin-right: 6px;
}
.all-food-section {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px 0 rgba(0,0,0,0.06);
  padding: 32px 24px 24px 24px;
}
.food-card {
  border-radius: 12px;
  overflow: hidden;
  margin-bottom: 24px;
  transition: box-shadow 0.2s;
  box-shadow: 0 1px 8px rgba(0,0,0,0.04);
  text-align: center;
  background: linear-gradient(120deg, #f8fafc 0%, #e0e7ef 100%);
}
.food-card:hover {
  box-shadow: 0 4px 24px rgba(64,158,255,0.15);
  transform: translateY(-2px) scale(1.03);
}
.food-img {
  width: 100%;
  height: 140px;
  object-fit: cover;
  border-radius: 8px;
  margin-bottom: 10px;
}
.food-name {
  font-size: 1.1rem;
  font-weight: 600;
  margin: 8px 0 4px 0;
  color: #222;
}
.food-desc {
  font-size: 0.95rem;
  color: #888;
  margin-bottom: 6px;
}
.food-tags {
  margin-top: 4px;
}
.dish-tag {
  margin: 0 4px 4px 0;
}
.footer {
  margin-top: 36px;
  text-align: center;
  color: #409eff;
  font-size: 1.1rem;
  letter-spacing: 1px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}
.footer-icon {
  font-size: 1.2rem;
}
@media (max-width: 900px) {
  .food-card { margin-bottom: 18px; }
  .food-img { height: 100px; }
}
@media (max-width: 600px) {
  .show-food-page { padding: 8px; }
  .today-food-section, .all-food-section { padding: 12px 4px; }
  .section-title { font-size: 1.1rem; }
  .food-img { height: 70px; }
  .banner-text h1 { font-size: 1.2rem; }
  .logo { width: 40px; height: 40px; }
}
</style>
