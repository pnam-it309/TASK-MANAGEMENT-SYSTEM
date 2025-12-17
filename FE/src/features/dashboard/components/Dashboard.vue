<script setup lang="ts">
import { h } from 'vue'
import { NCard, NStatistic, NIcon, NSpace, NGrid, NGridItem } from 'naive-ui'
import { CheckCircle2, Clock, AlertCircle, TrendingUp, TrendingDown } from 'lucide-vue-next'

const stats = [
    {
        title: 'Total Tasks',
        value: 156,
        trend: 12,
        trendUp: true,
        icon: CheckCircle2,
        color: 'text-indigo-600',
        bgColor: 'bg-indigo-50'
    },
    {
        title: 'Completed',
        value: 89,
        trend: 8,
        trendUp: true,
        icon: CheckCircle2,
        color: 'text-green-600',
        bgColor: 'bg-green-50'
    },
    {
        title: 'Overdue',
        value: 12,
        trend: 3,
        trendUp: false,
        icon: AlertCircle,
        color: 'text-red-600',
        bgColor: 'bg-red-50'
    },
    {
        title: 'Efficiency',
        value: '87%',
        trend: 5,
        trendUp: true,
        icon: TrendingUp,
        color: 'text-blue-600',
        bgColor: 'bg-blue-50'
    }
]
</script>

<template>
    <div class="space-y-6">
        <!-- Stat Cards -->
        <n-grid :cols="4" :x-gap="24" responsive="screen">
            <n-grid-item v-for="stat in stats" :key="stat.title">
                <n-card :bordered="false" class="shadow-sm hover:shadow-md transition-shadow">
                    <div class="flex items-start justify-between">
                        <div class="space-y-2">
                            <p class="text-sm font-medium text-gray-600">{{ stat.title }}</p>
                            <n-statistic :value="typeof stat.value === 'number' ? stat.value : stat.value">
                                <template v-if="typeof stat.value === 'string'" #default>
                                    <span class="text-3xl font-bold text-slate-800">{{ stat.value }}</span>
                                </template>
                            </n-statistic>

                            <!-- Trend Indicator -->
                            <div class="flex items-center gap-1">
                                <n-icon :component="stat.trendUp ? TrendingUp : TrendingDown" :size="16"
                                    :class="stat.trendUp ? 'text-green-600' : 'text-red-600'" />
                                <span :class="[
                                    'text-sm font-medium',
                                    stat.trendUp ? 'text-green-600' : 'text-red-600'
                                ]">
                                    {{ stat.trend }}%
                                </span>
                                <span class="text-sm text-gray-500">vs last week</span>
                            </div>
                        </div>

                        <!-- Icon -->
                        <div :class="['p-3 rounded-xl', stat.bgColor]">
                            <n-icon :component="stat.icon" :size="24" :class="stat.color" />
                        </div>
                    </div>
                </n-card>
            </n-grid-item>
        </n-grid>

        <!-- Chart Section -->
        <n-grid :cols="2" :x-gap="24" responsive="screen">
            <!-- Task Completion Rate Chart -->
            <n-grid-item>
                <n-card :bordered="false" class="shadow-sm" title="Task Completion Rate">
                    <template #header-extra>
                        <span class="text-sm text-gray-500">Last 7 days</span>
                    </template>
                    <div
                        class="h-80 flex items-center justify-center bg-gradient-to-br from-indigo-50 to-violet-50 rounded-lg">
                        <div class="text-center space-y-2">
                            <n-icon :component="TrendingUp" :size="48" class="text-indigo-600" />
                            <p class="text-lg font-medium text-slate-800">Line Chart Placeholder</p>
                            <p class="text-sm text-gray-500">Integrate Chart.js or ECharts here</p>
                        </div>
                    </div>
                </n-card>
            </n-grid-item>

            <!-- Task Distribution Chart -->
            <n-grid-item>
                <n-card :bordered="false" class="shadow-sm" title="Task Distribution">
                    <template #header-extra>
                        <span class="text-sm text-gray-500">By Priority</span>
                    </template>
                    <div
                        class="h-80 flex items-center justify-center bg-gradient-to-br from-violet-50 to-purple-50 rounded-lg">
                        <div class="text-center space-y-2">
                            <div class="flex items-center justify-center gap-4">
                                <div class="w-16 h-16 rounded-full bg-red-200"></div>
                                <div class="w-20 h-20 rounded-full bg-yellow-200"></div>
                                <div class="w-16 h-16 rounded-full bg-green-200"></div>
                            </div>
                            <p class="text-lg font-medium text-slate-800">Pie Chart Placeholder</p>
                            <p class="text-sm text-gray-500">Integrate Chart.js or ECharts here</p>
                        </div>
                    </div>
                </n-card>
            </n-grid-item>
        </n-grid>
    </div>
</template>

<style scoped>
.space-y-2>*+* {
    margin-top: 0.5rem;
}

.space-y-6>*+* {
    margin-top: 1.5rem;
}
</style>
