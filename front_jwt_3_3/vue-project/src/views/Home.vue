<template>
  <div>
    <h2>主页</h2>
    <p>欢迎！你已成功登录。</p>
    <button @click="fetchData" :disabled="loading">获取受保护的数据</button>
    <p v-if="message">{{ message }}</p>
    <button @click="logout">退出登录</button>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'

const router = useRouter()
const message = ref('')
const loading = ref(false)

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request.get('/api/hello')
    message.value = res.data
  } catch (err) {
    alert('获取数据失败')
  } finally {
    loading.value = false
  }
}

const logout = () => {
  localStorage.removeItem('token')
  router.push('/login')
}
</script>