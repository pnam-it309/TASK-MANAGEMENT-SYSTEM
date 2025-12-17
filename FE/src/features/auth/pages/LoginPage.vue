<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth.store'
import { useMessage } from 'naive-ui'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const message = useMessage()

const formValue = ref({
    username: '',
    password: ''
})

const handleLogin = async (e: MouseEvent) => {
    e.preventDefault()
    try {
        await authStore.login(formValue.value)
        message.success('Login successful')

        // Redirect to intended page or dashboard
        const redirectPath = (route.query.redirect as string) || '/dashboard'
        router.push(redirectPath)
    } catch (error) {
        message.error('Login failed')
        console.error(error)
    }
}
</script>

<template>
    <div class="login-page">
        <n-card title="Login" class="login-card">
            <n-form ref="formRef" :model="formValue">
                <n-form-item label="Username" path="username">
                    <n-input v-model:value="formValue.username" placeholder="Enter username" />
                </n-form-item>
                <n-form-item label="Password" path="password">
                    <n-input v-model:value="formValue.password" type="password" show-password-on="click"
                        placeholder="Enter password" />
                </n-form-item>
                <div class="actions">
                    <n-button type="primary" block @click="handleLogin">
                        Login
                    </n-button>
                </div>
            </n-form>
        </n-card>
    </div>
</template>

<style scoped>
.login-page {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 100vh;
    background-color: #f0f2f5;
}

.login-card {
    width: 100%;
    max-width: 400px;
}

.actions {
    margin-top: 1rem;
}
</style>
