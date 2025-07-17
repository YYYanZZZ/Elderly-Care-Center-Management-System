<script setup lang="ts">
import { onMounted, onUnmounted } from 'vue';
import { ElMessage } from 'element-plus';

type MessageType = 'success' | 'warning' | 'info' | 'error';

// 消息处理函数
const handleMessage = (event: CustomEvent<{ message: string; type: MessageType }>) => {
  const { message, type } = event.detail;
  if (type in ElMessage) {
    (ElMessage[type] as (message: string) => void)(message);
  }
};

onMounted(() => {
  // 添加消息监听
  window.addEventListener('show-message', handleMessage as EventListener);
  console.log('App mounted');
  ElMessage.success('页面加载成功');
});

onUnmounted(() => {
  // 移除消息监听
  window.removeEventListener('show-message', handleMessage as EventListener);
});

createAiChat({
       appId:"1935220732359385090",
       // 支持top-left左上, top-right右上, bottom-left左下, bottom-right右下
       iconPosition:"bottom-right"
    });
</script>
  
<template>
 
    <router-view />

</template>

<style>
html, body {
  margin: 0;
  padding: 0;
  width: 100%;
  height: 100%;
}

#app {
  width: 100%;
  height: 100%;
}
</style>
