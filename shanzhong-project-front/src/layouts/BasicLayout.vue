<template>
  <a-layout>
    <GlobalHeader />

    <a-layout>
      <GlobalSider />

      <a-layout style="padding: 0 24px 24px">
        <a-breadcrumb style="margin: 16px 0">
          <a-breadcrumb-item v-for="item in matchedRoutes" :key="item.path">
            <router-link v-if="item.path !== route.path && item.path !== ''" :to="item.path">
              {{ item.meta.title || item.name }}
            </router-link>
            <span v-else>
              {{ item.meta.title || item.name }}
            </span>
          </a-breadcrumb-item>
        </a-breadcrumb>

        <a-layout-content
          :style="{ background: '#fff', padding: '24px', margin: 0, minHeight: '280px' }"
        >
          <router-view />
        </a-layout-content>
      </a-layout>
    </a-layout>
  </a-layout>
</template>

<script lang="ts" setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import GlobalHeader from '@/components/GlobalHeader.vue'
import GlobalSider from '@/components/GlobalSider.vue'
import { healthUsingGet } from '@/api/mainController'

healthUsingGet()

const route = useRoute()

// 计算当前匹配的路由层级，过滤掉没有 title 的路由（防止出现空白面包屑）
const matchedRoutes = computed(() => {
  return route.matched.filter((item) => item.meta && item.meta.title)
})
</script>

<style scoped>
.site-layout-background {
  background: #fff;
}
</style>
