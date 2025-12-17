<template>
    <div class="h-full flex flex-col gap-6">
        <!-- Toolbar -->
        <div
            class="flex flex-wrap items-center justify-between gap-4 bg-white p-4 rounded-lg shadow-sm border border-gray-100">
            <div class="flex items-center gap-3">
                <n-input placeholder="Filter by name..." class="w-48">
                    <template #prefix><n-icon :component="Search" /></template>
                </n-input>

                <n-select v-model:value="filterAssignee" placeholder="Assignee" :options="assigneeOptions"
                    class="w-40" />
                <n-select v-model:value="filterPriority" placeholder="Priority" :options="priorityOptions"
                    class="w-40" />
            </div>

            <div class="flex items-center gap-2">
                <n-radio-group v-model:value="viewMode" size="medium">
                    <n-radio-button value="list">
                        <template #default><n-icon :component="List" class="mr-1" /> List</template>
                    </n-radio-button>
                    <n-radio-button value="kanban">
                        <template #default><n-icon :component="LayoutTemplate" class="mr-1" /> Kanban</template>
                    </n-radio-button>
                </n-radio-group>
            </div>
        </div>

        <!-- Loading State -->
        <div v-if="isLoading">
            <n-grid :cols="viewMode === 'kanban' ? 3 : 1" :x-gap="12" :y-gap="12">
                <n-grid-item v-for="i in 6" :key="i">
                    <n-skeleton height="150px" width="100%" :sharp="false" />
                </n-grid-item>
            </n-grid>
        </div>

        <!-- Kanban View -->
        <div v-else-if="viewMode === 'kanban'" class="flex-1 overflow-x-auto">
            <div class="flex gap-6 h-full min-w-[1000px]">
                <div v-for="col in columns" :key="col.id" class="flex-1 flex flex-col bg-gray-100/50 rounded-xl p-4">
                    <!-- Column Header -->
                    <div class="flex items-center justify-between mb-4 px-2">
                        <div class="flex items-center gap-2">
                            <div :class="`w-2 h-2 rounded-full ${col.dotColor}`"></div>
                            <h3 class="font-semibold text-slate-700">{{ col.title }}</h3>
                            <n-tag round size="small" :bordered="false" class="bg-gray-200 text-gray-600 font-medium">
                                {{ getTasksByStatus(col.id).length }}
                            </n-tag>
                        </div>
                        <n-button quaternary circle size="small"><template #icon><n-icon
                                    :component="MoreHorizontal" /></template></n-button>
                    </div>

                    <!-- Cards Container -->
                    <div class="flex-1 flex flex-col gap-3 overflow-y-auto pr-2 custom-scrollbar">
                        <TaskCard v-for="task in getTasksByStatus(col.id)" :key="task.id" :task="task"
                            @delete="handleDelete" @view="handleView"
                            class="cursor-move hover:-translate-y-1 transition-transform duration-200" />
                        <!-- Add Button Placeholder -->
                        <n-button dashed block class="mt-2 text-gray-500 hover:text-indigo-600">
                            <template #icon><n-icon :component="Plus" /></template>
                            Add Task
                        </n-button>
                    </div>
                </div>
            </div>
        </div>

        <!-- List View -->
        <div v-else class="bg-white rounded-lg shadow-sm border border-gray-100 overflow-hidden">
            <n-data-table :columns="tableColumns" :data="filteredTasks" :pagination="{ pageSize: 10 }"
                :bordered="false" />
        </div>
    </div>
</template>

<script setup lang="ts">
import { ref, computed, h } from 'vue';
import { NTag, NAvatar, NAvatarGroup, NButton, useMessage } from 'naive-ui';
import { Search, List, LayoutTemplate, MoreHorizontal, Plus } from 'lucide-vue-next';
import TaskCard from '../components/TaskCard.vue';
import { useTasks, type Task } from '../composables/useTaskQuery';

// Init Logic
const { tasks, isLoading, error } = useTasks();
const viewMode = ref<'list' | 'kanban'>('kanban');
const filterAssignee = ref(null);
const filterPriority = ref(null);
const message = useMessage();

// Options
const assigneeOptions = [
    { label: 'Alice', value: 'alice' },
    { label: 'Bob', value: 'bob' }
];
const priorityOptions = [
    { label: 'High', value: 'HIGH' },
    { label: 'Medium', value: 'MEDIUM' },
    { label: 'Low', value: 'LOW' }
];

// Kanban Config
const columns = [
    { id: 'TODO', title: 'To Do', dotColor: 'bg-slate-400' },
    { id: 'IN_PROGRESS', title: 'In Progress', dotColor: 'bg-indigo-500' },
    { id: 'DONE', title: 'Done', dotColor: 'bg-emerald-500' }
];

// Helper Function
const getTasksByStatus = (status: string) => {
    return tasks.value?.filter((t: any) => t.status === status) || [];
};

const filteredTasks = computed(() => {
    if (!tasks.value) return [];
    return tasks.value; // Implement client filtering here if needed
});

// Table Config
const tableColumns = [
    { title: 'Task Name', key: 'title', width: 300 },
    {
        title: 'Status',
        key: 'status',
        render(row: any) {
            const type = row.status === 'DONE' ? 'success' : row.status === 'IN_PROGRESS' ? 'info' : 'default';
            return h(NTag, { type, bordered: false, round: true, size: 'small' }, { default: () => row.status });
        }
    },
    {
        title: 'Assignee',
        key: 'assignee',
        render() {
            return h(NAvatarGroup, { size: 'small', max: 3 }, {
                default: () => [
                    h(NAvatar, { src: 'https://i.pravatar.cc/150?u=1' }),
                    h(NAvatar, { src: 'https://i.pravatar.cc/150?u=2' })
                ]
            });
        }
    },
    {
        title: 'Actions',
        key: 'actions',
        render(row: any) {
            return h(NButton, { size: 'small', quaternary: true, onClick: () => handleView(row.id) }, { default: () => 'View' });
        }
    }
];

// Local Handlers
const handleDelete = (id: string) => message.success(`Deleted task ${id}`);
const handleView = (id: string) => message.info(`Viewing task ${id}`);

</script>

<style scoped>
.custom-scrollbar::-webkit-scrollbar {
    width: 6px;
}

.custom-scrollbar::-webkit-scrollbar-track {
    background: transparent;
}

.custom-scrollbar::-webkit-scrollbar-thumb {
    background-color: #e2e8f0;
    border-radius: 20px;
}
</style>
