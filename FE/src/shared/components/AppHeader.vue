<script setup lang="ts">
import { h } from 'vue'
import { useRouter } from 'vue-router'
import { NInput, NButton, NAvatar, NIcon, NBadge, NDropdown } from 'naive-ui'
import {
    LayoutGrid,
    Trello,
    Search,
    Plus,
    Megaphone,
    Bell,
    HelpCircle,
    LogOut,
    User,
    Settings
} from 'lucide-vue-next'

const router = useRouter()

const renderIcon = (icon: any) => {
    return () => h(NIcon, null, { default: () => h(icon) })
}

const userOptions = [
    {
        label: 'Profile',
        key: 'profile',
        icon: renderIcon(User)
    },
    {
        label: 'Settings',
        key: 'settings',
        icon: renderIcon(Settings)
    },
    {
        type: 'divider',
        key: 'divider'
    },
    {
        label: 'Logout',
        key: 'logout',
        icon: renderIcon(LogOut)
    }
]

const handleUserAction = (key: string) => {
    if (key === 'logout') {
        router.push('/login')
    }
}
</script>

<template>
    <header class="h-14 px-4 flex items-center justify-between bg-white border-b border-gray-200 w-full z-50">
        <!-- Left Section: Apps & Logo -->
        <div class="flex items-center gap-4">
            <n-icon size="20" class="text-gray-500 cursor-pointer hover:text-gray-700 transition-colors">
                <LayoutGrid />
            </n-icon>

            <div class="flex items-center gap-2 cursor-pointer">
                <n-icon size="24" class="text-blue-600">
                    <Trello />
                </n-icon>
                <span class="font-bold text-lg text-slate-700 hidden sm:block">TaskFlow</span>
            </div>
        </div>

        <!-- Center Section: Search -->
        <div class="flex-1 max-w-2xl px-8 hidden md:block">
            <n-input round placeholder="Tìm kiếm" class="bg-gray-50">
                <template #prefix>
                    <n-icon :component="Search" class="text-gray-400" />
                </template>
            </n-input>
        </div>

        <!-- Right Section: Actions & Profile -->
        <div class="flex items-center gap-3">
            <!-- Create Button -->
            <n-button type="primary" color="#0052cc" class="px-6 font-medium">
                Tạo mới
            </n-button>

            <!-- Icons -->
            <div class="flex items-center gap-4 mx-2">
                <n-button quaternary circle size="small" class="text-gray-500 hover:text-gray-700">
                    <template #icon>
                        <n-icon size="20" :component="Megaphone" />
                    </template>
                </n-button>

                <n-badge dot processing color="red" :offset="[-2, 2]">
                    <n-button quaternary circle size="small" class="text-gray-500 hover:text-gray-700">
                        <template #icon>
                            <n-icon size="20" :component="Bell" />
                        </template>
                    </n-button>
                </n-badge>

                <n-button quaternary circle size="small" class="text-gray-500 hover:text-gray-700">
                    <template #icon>
                        <n-icon size="20" :component="HelpCircle" />
                    </template>
                </n-button>
            </div>

            <!-- User Avatar -->
            <n-dropdown :options="userOptions" @select="handleUserAction">
                <n-avatar round size="medium" class="cursor-pointer font-bold text-sm bg-teal-600 text-white">
                    NH
                </n-avatar>
            </n-dropdown>
        </div>
    </header>
</template>

<style scoped>
/* Ensure consistent height and alignment */
:deep(.n-input .n-input__input-el) {
    height: 32px;
}
</style>
