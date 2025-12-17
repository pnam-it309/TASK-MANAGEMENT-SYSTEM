<template>
    <n-layout class="h-screen bg-gray-50">
        <!-- Top App Header -->
        <n-layout-header bordered class="z-20 relative">
            <AppHeader />
        </n-layout-header>

        <!-- Main Workspace -->
        <n-layout has-sider style="height: calc(100vh - 56px)">
            <!-- Sidebar -->
            <n-layout-sider bordered collapse-mode="width" :collapsed-width="64" :width="240" :collapsed="collapsed"
                show-trigger @collapse="collapsed = true" @expand="collapsed = false" class="shadow-sm z-10 bg-white">

                <!-- Menu -->
                <n-menu :collapsed="collapsed" :collapsed-width="64" :collapsed-icon-size="22" :options="menuOptions"
                    :value="activeKey" @update:value="handleMenuUpdate" class="pt-2" />
            </n-layout-sider>

            <!-- Content Area -->
            <n-layout-content content-class="bg-gray-50 h-full flex flex-col">
                <!-- Breadcrumb Bar (Optional, keeps context) -->
                <div class="px-6 py-3 bg-white border-b border-gray-100 flex items-center justify-between">
                    <n-breadcrumb>
                        <n-breadcrumb-item>TaskFlow</n-breadcrumb-item>
                        <n-breadcrumb-item>{{ currentRouteName }}</n-breadcrumb-item>
                    </n-breadcrumb>
                </div>

                <!-- Router View -->
                <div class="p-6 flex-1 overflow-auto">
                    <router-view v-slot="{ Component }">
                        <transition name="fade-slide" mode="out-in">
                            <component :is="Component" />
                        </transition>
                    </router-view>
                </div>
            </n-layout-content>
        </n-layout>
    </n-layout>
</template>

<script setup lang="ts">
import { ref, h, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { NIcon } from 'naive-ui';
import AppHeader from '@/shared/components/AppHeader.vue';
import {
    LayoutDashboard,
    ListTodo,
    Users,
    Settings as SettingsIcon,
    LogOut,
    User
} from 'lucide-vue-next';

const router = useRouter();
const route = useRoute();
const collapsed = ref(false);

const activeKey = computed(() => route.name as string);
const currentRouteName = computed(() => route.name?.toString() || 'Dashboard');

// Menu Icon Helper
function renderIcon(icon: any) {
    return () => h(NIcon, null, { default: () => h(icon) });
}

const menuOptions = [
    {
        label: 'Dashboard',
        key: 'Dashboard',
        icon: renderIcon(LayoutDashboard),
    },
    {
        label: 'My Tasks',
        key: 'Tasks',
        icon: renderIcon(ListTodo),
    },
    {
        label: 'Team',
        key: 'Team',
        icon: renderIcon(Users),
    },
    {
        label: 'Settings',
        key: 'Settings',
        icon: renderIcon(SettingsIcon),
    },
];

const handleMenuUpdate = (key: string) => {
    router.push({ name: key });
};
</script>

<style scoped>
.fade-slide-enter-active,
.fade-slide-leave-active {
    transition: all 0.3s ease;
}

.fade-slide-enter-from,
.fade-slide-leave-to {
    opacity: 0;
    transform: translateY(10px);
}
</style>
