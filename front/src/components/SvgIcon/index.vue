<template>
    <svg :style="{ width, height }">
        <use :xlink:href="icon + name" :fill="Color" />
    </svg>
</template>
<script lang="ts" setup>
defineProps({
    icon: {
        type: String,
        default: '#icon-',
    },
    name: String,
    Color: {
        type: String,
        default: '',
    },
    width: {
        type: String,
        default: '16px',
    },
    height: {
        type: String,
        default: '16px',
    }
})
</script>

<style scoped></style>