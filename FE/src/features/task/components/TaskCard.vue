<template>
    <n-card :title="task.title" size="small" hoverable>
        <template #header-extra>
            <n-tag :type="statusColor(task.status)">
                {{ task.status }}
            </n-tag>
        </template>

        <div v-clean-html="task.description || 'No description'" class="mb-4"></div>

        <template #footer>
            <n-space justify="end">
                <n-button v-permission="['ADMIN', 'MANAGER']" size="tiny" type="error" @click="emit('delete', task.id)">
                    Delete
                </n-button>
                <n-button size="tiny" secondary @click="emit('view', task.id)">
                    View Details
                </n-button>
            </n-space>
        </template>
    </n-card>
</template>

<script setup lang="ts">
import { NCard, NTag, NSpace, NButton } from 'naive-ui'; // Explicit import to be safe, auto-import handles it often but sometimes types need help
import { cleanHtml as vCleanHtml } from '@/shared/directives/clean-html';
import { permission as vPermission } from '@/shared/directives/permission';

// Assuming Task type is generated or defined here for now
interface Task {
    id: string;
    title: string;
    description?: string;
    status: 'TODO' | 'IN_PROGRESS' | 'DONE';
}

const props = defineProps<{
    task: Task
}>();

const emit = defineEmits<{
    (e: 'delete', id: string): void;
    (e: 'view', id: string): void;
}>();

const statusColor = (status: string) => {
    switch (status) {
        case 'DONE': return 'success';
        case 'IN_PROGRESS': return 'info';
        default: return 'default';
    }
};
</script>
