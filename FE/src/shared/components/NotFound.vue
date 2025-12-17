<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
    <div class="not-found-page">
        <n-result status="404" title="404 Not Found" description="The page you are looking for does not exist.">
            <template #footer>
                <n-button type="primary" @click="router.push('/')">Go Home</n-button>
            </template>
        </n-result>
    </div>
</template>

<style scoped>
.not-found-page {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 100vh;
}
</style>
