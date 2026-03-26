<template>
  <a-config-provider :locale="zhCN">
    <div id="app">
      <router-view />
    </div>
  </a-config-provider>
</template>

<script setup lang="ts">
// 👇 引入 Ant Design Vue 的中文语言包
import zhCN from 'ant-design-vue/es/locale/zh_CN'
// 👇 引入 dayjs 及其对应的中文包（确保所有日期组件底层逻辑也是中文）
import dayjs from 'dayjs'
import 'dayjs/locale/zh-cn'

import BasicLayout from './layouts/BasicLayout.vue'
import { useLoginUserStore } from './stores/useLoginUserStore'

// 设置 dayjs 全局默认语言为中文
dayjs.locale('zh-cn')

const loginUserStore = useLoginUserStore()
loginUserStore.fetchLoginUser()
</script>

<style>
#app {
  width: 100%;
}
</style>
