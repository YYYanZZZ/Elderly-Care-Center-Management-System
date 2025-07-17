<script setup lang="ts">
import { useRouter } from 'vue-router';

const router = useRouter();

const goHome = () => {
  router.push('/');
};
</script>
  
<template>
  <div class="not-found-container-v2">
    <div class="stars"></div>
    <div class="twinkling"></div>
    <div class="not-found-content-v2">
      <!-- 可以添加一个 404 相关的图片 -->
      <!-- <img src="@/assets/404.png" alt="404 Not Found" class="not-found-image-v2"> -->
      <div class="error-code">404</div>
      <div class="error-message">LOST IN SPACE</div>
      <p class="description">抱歉，您要找的页面似乎已经飞向了遥远的星系。</p>
      <el-button type="primary" size="large" @click="goHome" class="home-button-v2">返回地球 (首页)</el-button>
    </div>
  </div>
</template>

<style scoped>
/* 基础容器 */
.not-found-container-v2 {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #1a1a2e; /* 深色背景 */
  color: #fff; /* 白色文字 */
  text-align: center;
  overflow: hidden; /* 防止星星溢出 */
  position: relative; /* 用于定位星星 */
}

/* 星空效果 - 基础星星 */
.stars {
  width: 1px;
  height: 1px;
  background: transparent;
  box-shadow: 924px -155px #FFF, 655px -193px #FFF, 386px -110px #FFF, 288px -23px #FFF, 182px -148px #FFF, 332px -178px #FFF, 900px -146px #FFF, 523px -24px #FFF, 730px -211px #FFF, 977px -194px #FFF, 138px -147px #FFF, 439px -53px #FFF, 174px -235px #FFF, 394px -201px #FFF, 457px -96px #FFF, 774px -206px #FFF, 703px -218px #FFF, 902px -129px #FFF, 670px -215px #FFF, 826px -120px #FFF, 102px -94px #FFF, 179px -208px #FFF, 815px -166px #FFF, 478px -178px #FFF, 759px -214px #FFF, 148px -185px #FFF, 673px -220px #FFF, 724px -139px #FFF, 595px -130px #FFF, 685px -149px #FFF, 945px -202px #FFF, 814px -129px #FFF, 722px -227px #FFF, 873px -98px #FFF, 759px -120px #FFF, 217px -238px #FFF, 439px -234px #FFF, 870px -51px #FFF, 585px -146px #FFF, 459px -181px #FFF, 531px -108px #FFF, 194px -54px #FFF, 578px -160px #FFF, 629px -158px #FFF, 447px -206px #FFF, 837px -205px #FFF, 911px -145px #FFF, 913px -167px #FFF, 984px -81px #FFF, 737px -209px #FFF;
  animation: zoom 10s infinite;
}

/* 星空效果 - 闪烁和移动 */
.twinkling {
  width: 10000px; /* 大于屏幕宽度，用于移动 */
  height: 100vh;
  background: transparent url('./twinkling.png') repeat top center; /* 添加闪烁效果图片 */
  background-size: cover;
  position: absolute;
  left: 0;
  top: 0;
  animation: move-twink-back 20s linear infinite;
}

@keyframes move-twink-back {
    from {background-position:0 0;}
    to {background-position:-10000px 5000px;}
}

/* 内容居中 */
.not-found-content-v2 {
  max-width: 700px;
  position: relative; /* 内容在星空之上 */
  z-index: 1; /* 确保内容在星星之上 */
  background-color: rgba(0, 0, 0, 0.3); /* 内容背景半透明 */
  padding: 40px;
  border-radius: 10px;
  backdrop-filter: blur(5px); /* 毛玻璃效果 */
}

/* 404 数字 */
.error-code {
  font-family: 'Arial Black', Gadget, sans-serif; /* 醒目的字体 */
  font-size: 10em; /* 更大的标题 */
  margin: 0;
  color: #ff6b6b; /* 红色调 */
  text-shadow: 4px 4px 8px rgba(0, 0, 0, 0.4);
  animation: pulse 2s infinite; /* 添加脉冲动画 */
}

/* 错误信息文字 */
.error-message {
  font-size: 2.5em;
  margin-top: -20px; /* 与 404 数字重叠一部分 */
  color: #4ecdc4; /* 对比色 */
  font-weight: bold;
  letter-spacing: 5px; /* 增加字间距 */
}

/* 描述文字 */
.description {
  font-size: 1.3em;
  margin-top: 20px;
  margin-bottom: 40px;
  color: #bdc3c7; /* 柔和的颜色 */
  font-style: italic;
}

/* 返回首页按钮 */
.home-button-v2 {
  padding: 15px 30px;
  font-size: 1.2em;
  border-radius: 5px;
  background-color: #3498db; /* 蓝色按钮 */
  border: none;
  transition: background-color 0.3s ease;
}

.home-button-v2:hover {
  background-color: #2980b9; /* 悬停变色 */
}

/* 动画效果 */
@keyframes pulse {
  0% { transform: scale(1); }
  50% { transform: scale(1.05); }
  100% { transform: scale(1); }
}

@keyframes zoom {
  0% { transform: scale(1); }
  100% { transform: scale(1.5); } /* 星星缓慢放大 */
}


/* 响应式设计 */
@media (max-width: 768px) {
  .error-code {
    font-size: 8em;
  }

  .error-message {
    font-size: 2em;
  }

  .description {
    font-size: 1em;
  }

  .not-found-content-v2 {
      padding: 20px;
  }
}
</style>