<template>
  <div class="container">
    <h2>注册</h2>
    <form @submit.prevent="handleRegister">
      <div>
        <label>用户名：</label>
        <input v-model="form.username" required />
      </div>
      <div>
        <label>密码：</label>
        <input type="password" v-model="form.password" required />
      </div>
      <div>
        <label>邮箱：</label>
        <input type="email" v-model="form.email" />
      </div>
      <button type="submit" :disabled="loading">注册</button>
    </form>
    <p>已有账号？<router-link to="/login">登录</router-link></p>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '@/utils/request'
import type { RegisterForm } from '@/types/auth'

const router = useRouter()
const form = reactive<RegisterForm>({
  username: '',
  password: '',
  email: ''
})
const loading = ref(false)

const handleRegister = async () => {
  loading.value = true
  try {
    const res = await request.post<string>('/auth/register', form)
    alert(res.data)
    router.push('/login')
  } catch (err: any) {
    alert('注册失败：' + (err.response?.data || err.message))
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