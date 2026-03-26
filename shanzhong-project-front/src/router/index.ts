import { createRouter, createWebHistory, RouterView } from 'vue-router'
import HomePage from '../pages/HomePage.vue'
import UserLoginPage from '../pages/auth/UserLoginPage.vue'
import UserRegisterPage from '../pages/auth/UserRegisterPage.vue'
import BasicLayout from '../layouts/BasicLayout.vue'
import UserManagePage from '../pages/system/UserManagePage.vue'
// 👇 引入 store 和 message，路径请根据你的实际情况微调
import { useLoginUserStore } from '@/stores/useLoginUserStore'
import { message } from 'ant-design-vue'
import { h } from 'vue'
import SiteManagePage from '@/pages/system/SiteManagePage.vue'
import BrandManagePage from '@/pages/system/BrandManagePage.vue'
import ProductManagePage from '@/pages/system/ProductManagePage.vue'
import ReconciliationView from '@/pages/system/ReconciliationView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    // 1. 独立布局的页面（登录页）
    {
      path: '/user/login',
      name: '用户登陆',
      component: UserLoginPage,
    },
    // 可以把注册页也放在这里
    {
      path: '/user/register',
      name: '用户注册',
      component: UserRegisterPage,
    },

    // 2. 需要后台布局包裹的页面
    {
      path: '/',
      component: BasicLayout, // 根路径加载基础布局
      children: [
        {
          path: '', // 默认子路由
          name: '首页',
          meta: { title: '首页' },
          component: HomePage, // 你的首页组件
        },

        // =========== 系统管理组 ===========
        {
          path: '/system',
          name: '系统管理',
          meta: { title: '系统管理' },
          component: { render: () => h(RouterView) }, // 虚拟父级：透传路由
          children: [
            {
              path: 'userManage',
              name: '用户管理',
              component: UserManagePage,
              meta: { title: '用户管理' },
            },
            {
              path: 'siteManage', // 最终路径为
              name: '网点管理',
              component: SiteManagePage,
              meta: { title: '网点管理' },
            },
            {
              path: 'brandManage', // 最终路径为 /system/brandManage
              name: '品牌管理',
              component: BrandManagePage,
              meta: { title: '品牌管理' },
            },
            {
              path: 'productManage', // 最终路径为 /system/productManage
              name: '商品管理',
              component: ProductManagePage,
              meta: { title: '商品管理' },
            },
            {
              path: 'priceTemplate', // 最终路径为 /system/priceTemplate
              name: '价格模板库管理',
              component: () => import('@/pages/system/PriceTemplateView.vue'),
              meta: { title: '价格模板库管理' },
            },
            {
              path: 'outletPriceAuth', // 最终路径为 /system/outletPriceAuth
              name: '网点授权配置',
              component: () => import('@/pages/system/OutletPriceAuthView.vue'),
              meta: { title: '网点授权配置' },
            },
            {
              path: 'orderManage', // 最终路径为 /system/orderManage
              name: '订单管理',
              component: () => import('@/pages/system/OrderManagementView.vue'),
              meta: { title: '订单管理' },
            },
          ],
        },

        // =========== 对账与结算中心 ===========
        {
          path: '/settle',
          name: '对账与结算中心',
          meta: { title: '对账与结算中心' },
          component: { render: () => h(RouterView) }, // 虚拟父级：透传路由
          children: [
            {
              path: 'reconciliation', // 最终路径为 /settle/reconciliation
              name: '对账管理',
              component: ReconciliationView,
              meta: { title: '对账管理' },
            },
          ],
        },
        // ... 其他订单、结算等后台页面都写在 children 里
      ],
    },
  ],
})

// ================= 全局前置路由守卫 =================

// 定义免登录白名单（不需要登录就能访问的页面路径）
const whiteList = ['/user/login', '/user/register']

router.beforeEach(async (to, from, next) => {
  // 1. 如果访问的页面在白名单内，直接放行
  if (whiteList.includes(to.path)) {
    return next()
  }

  // 2. 获取用户状态 store
  const loginUserStore = useLoginUserStore()

  // 3. 检查用户是否已登录 (通过判断 loginUser 对象中有没有 id)
  if (!loginUserStore.loginUser.id) {
    // 考虑到用户可能是直接刷新页面，导致内存里的 store 被清空
    // 所以这里先尝试调用一下获取当前登录用户的接口
    await loginUserStore.fetchLoginUser()

    // 如果重新拉取后，还是没有获取到用户 id，说明是真的没登录 / 登录态失效
    if (!loginUserStore.loginUser.id) {
      message.warning('您尚未登录，请先登录')

      // 强制跳转到登录页，并把用户本来想去的页面路径作为参数传过去 (redirect)
      return next(`/user/login?redirect=${to.fullPath}`)
    }
  }

  // 4. 用户已登录，或者是正常访问，直接放行
  next()
})

export default router
