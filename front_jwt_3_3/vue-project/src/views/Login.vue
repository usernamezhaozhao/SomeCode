<template>
  <div class="container">
    <h2>登录</h2>
    <form @submit.prevent="handleLogin">
      <div>
        <label>用户名：</label>
        <input v-model="form.username" required />
      </div>
      <div>
        <label>密码：</label>
        <input type="password" v-model="form.password" required />
      </div>
      <button type="submit" :disabled="loading">登录</button>
    </form>
    <p>没有账号？<router-link to="/register">注册</router-link></p>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import type { LoginForm, AuthResponse } from '@/types/auth'

const router = useRouter()
const form = reactive<LoginForm>({
  username: '',
  password: ''
})
const loading = ref(false)

const handleLogin = async () => {
  loading.value = true
  try {
    const res = await request.post<AuthResponse>('/auth/login', form)
    localStorage.setItem('token', res.data.token)
    router.push('/home')
  } catch (err: any) {
    alert('登录失败：' + (err.response?.data || err.message))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.container { max-width: 400px; margin: 50px auto; }
div { margin-bottom: 15px; }
label { display: inline-block; width: 60px; }
input { width: 200px; }
button { margin-top: 10px; }
</style>