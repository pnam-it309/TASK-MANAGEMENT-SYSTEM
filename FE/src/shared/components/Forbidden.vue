<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
    <div class="forbidden-page">
        <n-result status="403" title="403 Forbidden" description="You do not have permission to access this page.">
            <template #footer>
                <n-button type="primary" @click="router.push('/')">Go Home</n-button>
            </template>
        </n-result>
    </div>
</template>

<style scoped>
.forbidden-page {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 100vh;
}
</style>
