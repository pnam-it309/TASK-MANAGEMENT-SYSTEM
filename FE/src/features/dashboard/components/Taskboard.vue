<script setup lang="ts">
import { ref, computed, h } from 'vue'
import { NCard, NSkeleton, NSelect, NSpace, NButton, NTag, NAvatar, NDropdown, NIcon, NDataTable } from 'naive-ui'
import { Filter, LayoutGrid, List, MoreVertical, Clock, Edit, Trash2 } from 'lucide-vue-next'
import type { DataTableColumns } from 'naive-ui'

interface Task {
    id: string
    title: string
    priority: 'high' | 'medium' | 'low'
    status: 'todo' | 'inprogress' | 'done'
    assignee: {
        name: string
        avatar: string
    }
    deadline: string
}

const loading = ref(false)
const viewMode = ref<'kanban' | 'list'>('kanban')
const selectedAssignee = ref<string | null>(null)
const selectedPriority = ref<string | null>(null)
const selectedStatus = ref<string | null>(null)

const tasks = ref<Task[]>([
    {
        id: '1',
        title: 'Design new landing page',
        priority: 'high',
        status: 'inprogress',
        assignee: { name: 'John Doe', avatar: 'https://07akioni.oss-cn-beijing.aliyuncs.com/07akioni.jpeg' },
        deadline: '2025-01-15'
    },
    {
        id: '2',
        title: 'Fix authentication bug',
        priority: 'high',
        status: 'todo',
        assignee: { name: 'Jane Smith', avatar: 'https://07akioni.oss-cn-beijing.aliyuncs.com/demo-avatar.jpg' },
        deadline: '2025-01-12'
    },
    {
        id: '3',
        title: 'Update documentation',
        priority: 'low',
        status: 'done',
        assignee: { name: 'Bob Johnson', avatar: 'https://07akioni.oss-cn-beijing.aliyuncs.com/07akioni.jpeg' },
        deadline: '2025-01-10'
    },
    {
        id: '4',
        title: 'Implement dark mode',
        priority: 'medium',
        status: 'inprogress',
        assignee: { name: 'Alice Brown', avatar: 'https://07akioni.oss-cn-beijing.aliyuncs.com/demo-avatar.jpg' },
        deadline: '2025-01-18'
    },
    {
        id: '5',
        title: 'Code review PR #123',
        priority: 'medium',
        status: 'todo',
        assignee: { name: 'John Doe', avatar: 'https://07akioni.oss-cn-beijing.aliyuncs.com/07akioni.jpeg' },
        deadline: '2025-01-13'
    }
])

const assigneeOptions = [
    { label: 'All', value: null },
    { label: 'John Doe', value: 'John Doe' },
    { label: 'Jane Smith', value: 'Jane Smith' },
    { label: 'Bob Johnson', value: 'Bob Johnson' },
    { label: 'Alice Brown', value: 'Alice Brown' }
]

const priorityOptions = [
    { label: 'All', value: null },
    { label: 'High', value: 'high' },
    { label: 'Medium', value: 'medium' },
    { label: 'Low', value: 'low' }
]

const statusOptions = [
    { label: 'All', value: null },
    { label: 'To Do', value: 'todo' },
    { label: 'In Progress', value: 'inprogress' },
    { label: 'Done', value: 'done' }
]

const filteredTasks = computed(() => {
    return tasks.value.filter(task => {
        const matchAssignee = !selectedAssignee.value || task.assignee.name === selectedAssignee.value
        const matchPriority = !selectedPriority.value || task.priority === selectedPriority.value
        const matchStatus = !selectedStatus.value || task.status === selectedStatus.value
        return matchAssignee && matchPriority && matchStatus
    })
})

const todoTasks = computed(() => filteredTasks.value.filter(t => t.status === 'todo'))
const inProgressTasks = computed(() => filteredTasks.value.filter(t => t.status === 'inprogress'))
const doneTasks = computed(() => filteredTasks.value.filter(t => t.status === 'done'))

const getPriorityColor = (priority: string) => {
    const colors = {
        high: 'error',
        medium: 'warning',
        low: 'success'
    }
    return colors[priority as keyof typeof colors]
}

const taskActionOptions = [
    {
        label: 'Edit',
        key: 'edit',
        icon: () => h(NIcon, null, { default: () => h(Edit, { size: 16 }) })
    },
    {
        label: 'Delete',
        key: 'delete',
        icon: () => h(NIcon, null, { default: () => h(Trash2, { size: 16 }) })
    }
]

const handleTaskAction = (key: string, taskId: string) => {
    console.log(`Action ${key} on task ${taskId}`)
}

const columns: DataTableColumns<Task> = [
    {
        title: 'Title',
        key: 'title'
    },
    {
        title: 'Priority',
        key: 'priority',
        render: (row) => h(NTag, { type: getPriorityColor(row.priority) }, { default: () => row.priority.toUpperCase() })
    },
    {
        title: 'Status',
        key: 'status',
        render: (row) => row.status.replace('inprogress', 'In Progress').replace('todo', 'To Do').replace('done', 'Done')
    },
    {
        title: 'Assignee',
        key: 'assignee',
        render: (row) => h(NSpace, { align: 'center' }, {
            default: () => [
                h(NAvatar, { size: 'small', src: row.assignee.avatar }),
                row.assignee.name
            ]
        })
    },
    {
        title: 'Deadline',
        key: 'deadline'
    },
    {
        title: 'Actions',
        key: 'actions',
        render: (row) => h(
            NDropdown,
            { options: taskActionOptions, onSelect: (key: string) => handleTaskAction(key, row.id) },
            {
                default: () => h(NButton, { text: true, size: 'small' }, {
                    icon: () => h(NIcon, { component: MoreVertical, size: 18 })
                })
            }
        )
    }
]
</script>

<template>
    <div class="space-y-6">
        <!-- Toolbar -->
        <n-card :bordered="false" class="shadow-sm">
            <div class="flex items-center justify-between">
                <!-- Filter Section -->
                <n-space :size="12">
                    <n-icon :component="Filter" :size="20" class="text-gray-500" />
                    <n-select v-model:value="selectedAssignee" :options="assigneeOptions" placeholder="Assignee"
                        class="w-40" />
                    <n-select v-model:value="selectedPriority" :options="priorityOptions" placeholder="Priority"
                        class="w-40" />
                    <n-select v-model:value="selectedStatus" :options="statusOptions" placeholder="Status"
                        class="w-40" />
                </n-space>

                <!-- View Toggle -->
                <n-space :size="8">
                    <n-button :type="viewMode === 'kanban' ? 'primary' : 'default'" @click="viewMode = 'kanban'" circle>
                        <template #icon>
                            <n-icon :component="LayoutGrid" :size="18" />
                        </template>
                    </n-button>
                    <n-button :type="viewMode === 'list' ? 'primary' : 'default'" @click="viewMode = 'list'" circle>
                        <template #icon>
                            <n-icon :component="List" :size="18" />
                        </template>
                    </n-button>
                </n-space>
            </div>
        </n-card>

        <!-- Kanban Board View -->
        <div v-if="viewMode === 'kanban'" class="grid grid-cols-3 gap-6">
            <!-- To Do Column -->
            <div class="space-y-4">
                <div class="flex items-center justify-between">
                    <h3 class="text-lg font-semibold text-slate-800">To Do</h3>
                    <n-tag :bordered="false" type="default">{{ todoTasks.length }}</n-tag>
                </div>

                <div v-if="loading" class="space-y-4">
                    <n-card v-for="i in 3" :key="i">
                        <n-skeleton height="120px" />
                    </n-card>
                </div>

                <div v-else class="space-y-4">
                    <n-card v-for="task in todoTasks" :key="task.id" :bordered="false"
                        class="shadow-sm hover:shadow-lg transition-shadow cursor-pointer">
                        <div class="space-y-3">
                            <div class="flex items-start justify-between">
                                <h4 class="font-medium text-slate-800">{{ task.title }}</h4>
                                <n-dropdown :options="taskActionOptions"
                                    @select="(key: string) => handleTaskAction(key, task.id)">
                                    <n-button text size="small">
                                        <template #icon>
                                            <n-icon :component="MoreVertical" :size="16" />
                                        </template>
                                    </n-button>
                                </n-dropdown>
                            </div>

                            <n-tag :type="getPriorityColor(task.priority)" size="small">
                                {{ task.priority.toUpperCase() }}
                            </n-tag>

                            <div class="flex items-center justify-between pt-2 border-t border-gray-100">
                                <n-avatar size="small" :src="task.assignee.avatar" />
                                <div class="flex items-center gap-1 text-sm text-gray-500">
                                    <n-icon :component="Clock" :size="14" />
                                    {{ task.deadline }}
                                </div>
                            </div>
                        </div>
                    </n-card>
                </div>
            </div>

            <!-- In Progress Column -->
            <div class="space-y-4">
                <div class="flex items-center justify-between">
                    <h3 class="text-lg font-semibold text-slate-800">In Progress</h3>
                    <n-tag :bordered="false" type="info">{{ inProgressTasks.length }}</n-tag>
                </div>

                <div v-if="loading" class="space-y-4">
                    <n-card v-for="i in 3" :key="i">
                        <n-skeleton height="120px" />
                    </n-card>
                </div>

                <div v-else class="space-y-4">
                    <n-card v-for="task in inProgressTasks" :key="task.id" :bordered="false"
                        class="shadow-sm hover:shadow-lg transition-shadow cursor-pointer">
                        <div class="space-y-3">
                            <div class="flex items-start justify-between">
                                <h4 class="font-medium text-slate-800">{{ task.title }}</h4>
                                <n-dropdown :options="taskActionOptions"
                                    @select="(key: string) => handleTaskAction(key, task.id)">
                                    <n-button text size="small">
                                        <template #icon>
                                            <n-icon :component="MoreVertical" :size="16" />
                                        </template>
                                    </n-button>
                                </n-dropdown>
                            </div>

                            <n-tag :type="getPriorityColor(task.priority)" size="small">
                                {{ task.priority.toUpperCase() }}
                            </n-tag>

                            <div class="flex items-center justify-between pt-2 border-t border-gray-100">
                                <n-avatar size="small" :src="task.assignee.avatar" />
                                <div class="flex items-center gap-1 text-sm text-gray-500">
                                    <n-icon :component="Clock" :size="14" />
                                    {{ task.deadline }}
                                </div>
                            </div>
                        </div>
                    </n-card>
                </div>
            </div>

            <!-- Done Column -->
            <div class="space-y-4">
                <div class="flex items-center justify-between">
                    <h3 class="text-lg font-semibold text-slate-800">Done</h3>
                    <n-tag :bordered="false" type="success">{{ doneTasks.length }}</n-tag>
                </div>

                <div v-if="loading" class="space-y-4">
                    <n-card v-for="i in 3" :key="i">
                        <n-skeleton height="120px" />
                    </n-card>
                </div>

                <div v-else class="space-y-4">
                    <n-card v-for="task in doneTasks" :key="task.id" :bordered="false"
                        class="shadow-sm hover:shadow-lg transition-shadow cursor-pointer">
                        <div class="space-y-3">
                            <div class="flex items-start justify-between">
                                <h4 class="font-medium text-slate-800">{{ task.title }}</h4>
                                <n-dropdown :options="taskActionOptions"
                                    @select="(key: string) => handleTaskAction(key, task.id)">
                                    <n-button text size="small">
                                        <template #icon>
                                            <n-icon :component="MoreVertical" :size="16" />
                                        </template>
                                    </n-button>
                                </n-dropdown>
                            </div>

                            <n-tag :type="getPriorityColor(task.priority)" size="small">
                                {{ task.priority.toUpperCase() }}
                            </n-tag>

                            <div class="flex items-center justify-between pt-2 border-t border-gray-100">
                                <n-avatar size="small" :src="task.assignee.avatar" />
                                <div class="flex items-center gap-1 text-sm text-gray-500">
                                    <n-icon :component="Clock" :size="14" />
                                    {{ task.deadline }}
                                </div>
                            </div>
                        </div>
                    </n-card>
                </div>
            </div>
        </div>

        <!-- List View -->
        <n-card v-else :bordered="false" class="shadow-sm">
            <n-data-table :columns="columns" :data="filteredTasks" :bordered="false" :single-line="false" />
        </n-card>
    </div>
</template>

<style scoped>
.space-y-3>*+* {
    margin-top: 0.75rem;
}

.space-y-4>*+* {
    margin-top: 1rem;
}

.space-y-6>*+* {
    margin-top: 1.5rem;
}
</style>
