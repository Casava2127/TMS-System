<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const title = computed(() => (route.meta?.title as string) || 'Module')
</script>

<template>
  <el-card shadow="never">
    <el-empty :description="`Module '${title}' — đang phát triển`">
      <template #image>
        <el-icon :size="64" color="#c0c4cc"><Tools /></el-icon>
      </template>
      <p style="color: #909399; max-width: 520px; text-align: center">
        Backend của module này đã sẵn sàng (Controller + Service + Stored Procedure).
        Giao diện sẽ được xây theo đúng khuôn mẫu của <b>Danh mục</b> và <b>Học viên</b>.
      </p>
    </el-empty>
  </el-card>
</template>
