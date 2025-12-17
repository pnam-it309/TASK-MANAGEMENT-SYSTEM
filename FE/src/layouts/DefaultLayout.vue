<template>
    <div class="default-layout">
        <header>Default Layout Header</header>
        <main>
            <slot />
        </main>
        <footer>Default Footer</footer>
    </div>
</template>

<script setup lang="ts">
</script>

<style scoped>
.default-layout {
    display: flex;
    flex-direction: column;
    min-height: 100vh;
}

main {
    flex: 1;
    padding: 20px;
}
</style>
