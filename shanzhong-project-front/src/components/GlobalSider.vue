<template>
  <a-layout-sider class="sider">
    <a-menu
      v-model:selectedKeys="currentSelectedKeys"
      v-model:openKeys="currentOpenKeys"
      mode="inline"
      :style="{ height: '100%', borderRight: 0 }"
      @click="doMenuClick"
    >
      <a-menu-item key="/">
        <home-outlined />
        首页
      </a-menu-item>

      <a-sub-menu key="sub-base">
        <template #title>
          <span><user-outlined /> 基础信息管理</span>
        </template>
        <a-menu-item key="/system/userManage">用户管理</a-menu-item>
        <a-menu-item key="/system/siteManage">网点管理</a-menu-item>
        <a-menu-item key="/system/brandManage">品牌管理</a-menu-item>
        <a-menu-item key="/system/productManage">商品管理</a-menu-item>
      </a-sub-menu>

      <a-sub-menu key="sub-price">
        <template #title>
          <span><DollarOutlined /> 价格策略管理</span>
        </template>
        <a-menu-item key="/system/priceTemplate">价格模版库</a-menu-item>
        <a-menu-item key="/system/outletPriceAuth">网点授权管理</a-menu-item>
      </a-sub-menu>

      <a-sub-menu key="sub-order">
        <template #title>
          <span><SnippetsOutlined /> 订单管理</span>
        </template>
        <a-menu-item key="/system/orderManage">订单总览</a-menu-item>
      </a-sub-menu>

      <a-sub-menu key="sub-settle">
        <template #title>
          <span><PayCircleOutlined /> 结算管理</span>
        </template>
        <a-menu-item key="/settle/reconciliation">对账管理</a-menu-item>
      </a-sub-menu>
    </a-menu>
  </a-layout-sider>
</template>

<script lang="ts" setup>
import { ref, watchEffect } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  UserOutlined,
  HomeOutlined,
  PayCircleOutlined,
  SnippetsOutlined,
  DollarOutlined,
} from '@ant-design/icons-vue'

const router = useRouter()
const route = useRoute()

// 选中的菜单项
const currentSelectedKeys = ref<string[]>([])
// 展开的父菜单
const currentOpenKeys = ref<string[]>(['sub-base', 'sub-price', 'sub-order', 'sub-settle']) // 默认全部展开

// 1. 监听菜单点击事件，直接拿 key（也就是 path）去跳转
const doMenuClick = ({ key }: { key: string }) => {
  router.push(key)
}

// 2. 监听当前路由的变化，让菜单自动高亮当前所在的页面
// watchEffect 会在页面加载和路由变化时自动执行
watchEffect(() => {
  if (route.path) {
    currentSelectedKeys.value = [route.path]
  }
})
</script>

<style scoped>
/* 样式保持原样即可 */
.sider {
  background-color: #fff;
  width: 217px;
  height: calc(100vh - 60px);
}

:deep(.ant-menu-item) {
  transition: font-weight 0.2s;
}

:deep(.ant-menu-item-selected) {
  font-weight: bold !important;
  font-size: 15px;
}

:deep(.ant-menu-item .anticon),
:deep(.ant-menu-submenu-title .anticon) {
  font-size: 18px;
  margin-right: 5px !important;
  vertical-align: -0.125em !important;
}
</style>
