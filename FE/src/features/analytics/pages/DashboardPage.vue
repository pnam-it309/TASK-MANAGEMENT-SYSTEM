<template>
    <div class="flex flex-col gap-6">
        <!-- Stat Cards Section -->
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
            <n-card :bordered="false" class="shadow-sm hover:shadow-md transition-shadow cursor-pointer">
                <n-statistic label="Total Tasks" :value="128">
                    <template #prefix>
                        <n-icon color="#6366f1">
                            <LayoutList />
                        </n-icon>
                    </template>
                    <template #suffix>
                        <span class="text-xs text-emerald-500 font-bold flex items-center ml-2">
                            <n-icon size="14">
                                <TrendingUp />
                            </n-icon> 12%
                        </span>
                    </template>
                </n-statistic>
            </n-card>

            <n-card :bordered="false" class="shadow-sm hover:shadow-md transition-shadow cursor-pointer">
                <n-statistic label="Completed" :value="84">
                    <template #prefix>
                        <n-icon color="#10b981">
                            <CheckCircle2 />
                        </n-icon>
                    </template>
                    <template #suffix>
                        <span class="text-xs text-emerald-500 font-bold flex items-center ml-2">
                            <n-icon size="14">
                                <TrendingUp />
                            </n-icon> 5%
                        </span>
                    </template>
                </n-statistic>
            </n-card>

            <n-card :bordered="false" class="shadow-sm hover:shadow-md transition-shadow cursor-pointer">
                <n-statistic label="Overdue" :value="6">
                    <template #prefix>
                        <n-icon color="#ef4444">
                            <AlertCircle />
                        </n-icon>
                    </template>
                    <template #suffix>
                        <span class="text-xs text-rose-500 font-bold flex items-center ml-2">
                            <n-icon size="14">
                                <TrendingDown />
                            </n-icon> 2%
                        </span>
                    </template>
                </n-statistic>
            </n-card>

            <n-card :bordered="false" class="shadow-sm hover:shadow-md transition-shadow cursor-pointer">
                <n-statistic label="Efficiency" value="92%">
                    <template #prefix>
                        <n-icon color="#f59e0b">
                            <Zap />
                        </n-icon>
                    </template>
                    <template #suffix>
                        <span class="text-xs text-emerald-500 font-bold flex items-center ml-2">
                            Stable
                        </span>
                    </template>
                </n-statistic>
            </n-card>
        </div>

        <!-- Charts Section -->
        <div class="grid grid-cols-1 lg:grid-cols-3 gap-6 h-[400px]">
            <!-- Line Chart Container -->
            <n-card title="Task Completion Rate" :bordered="false" class="lg:col-span-2 shadow-sm">
                <template #header-extra>
                    <n-button quaternary size="small">Last 7 Days</n-button>
                </template>
                <div
                    class="h-full flex items-center justify-center bg-gray-50 rounded-lg border border-dashed border-gray-200">
                    <span class="text-gray-400 flex flex-col items-center">
                        <n-icon size="48" class="mb-2">
                            <LineChart />
                        </n-icon>
                        Line Chart Visualization Integration Needed
                    </span>
                </div>
            </n-card>

            <!-- Pie Chart Container -->
            <n-card title="Task Distribution" :bordered="false" class="shadow-sm">
                <div
                    class="h-full flex items-center justify-center bg-gray-50 rounded-lg border border-dashed border-gray-200">
                    <span class="text-gray-400 flex flex-col items-center">
                        <n-icon size="48" class="mb-2">
                            <PieChart />
                        </n-icon>
                        Pie Chart Integration Needed
                    </span>
                </div>
            </n-card>
        </div>

        <!-- Recent Activity Placeholder -->
        <n-card title="Recent Activity" :bordered="false" class="shadow-sm">
            <n-list>
                <n-list-item>
                    <template #prefix><n-avatar size="small" src="https://i.pravatar.cc/150?u=1" /></template>
                    <template #suffix><span class="text-gray-400 text-xs">2 mins ago</span></template>
                    <div class="text-sm"><b>Alice</b> moved <b>Homepage Redesign</b> to <n-tag type="success"
                            size="tiny" :bordered="false">DONE</n-tag></div>
                </n-list-item>
            </n-list>
        </n-card>
    </div>
</template>

<script setup lang="ts">
import {
    LayoutList,
    CheckCircle2,
    AlertCircle,
    Zap,
    TrendingUp,
    TrendingDown,
    LineChart,
    PieChart
} from 'lucide-vue-next';
</script>
