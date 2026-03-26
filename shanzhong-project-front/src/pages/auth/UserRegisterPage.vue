<template>
  <div id="userRegisterPage">
    <div class="userRegisterPageContainer">
      <div class="left">
        <img src="@/assets/login/login-logo.png" alt="电掣核对单系统" class="logo-text" />
        <img src="@/assets/login/login-leftImg.png" alt="插画" class="illustration" />
      </div>

      <div class="right">
        <h2 class="title">注册</h2>
        <a-form
          :model="formState"
          name="basic"
          autocomplete="off"
          :rules="formRules"
          @finish="handleSubmit"
        >
          <!-- 手机号 -->
          <a-form-item name="userPhone" :rules="phoneRules">
            <a-input v-model:value="formState.userPhone" placeholder="请输入手机号" size="large">
              <template #prefix>
                <PhoneOutlined style="color: rgba(0, 0, 0, 0.25)" />
              </template>
            </a-input>
          </a-form-item>

          <!-- 姓名 -->
          <a-form-item name="userName" :rules="nameRules">
            <a-input v-model:value="formState.userName" placeholder="请输入姓名" size="large">
              <template #prefix>
                <UserOutlined style="color: rgba(0, 0, 0, 0.25)" />
              </template>
            </a-input>
          </a-form-item>

          <!-- 网点（下拉选择） -->
          <a-form-item name="outletId" :rules="[{ required: true, message: '请选择绑定的网点' }]">
            <a-select
              v-model:value="formState.outletId"
              placeholder="请选择绑定的网点"
              size="large"
              show-search
              option-filter-prop="label"
              @search="handleOutletSearch"
              :filter-option="false"
              @dropdown-open="handleDropdownOpen"
            >
              <a-select-option
                v-for="outlet in outletList"
                :key="outlet.id"
                :value="outlet.id"
                :label="outlet.outletName"
              >
                {{ outlet.outletName }}
              </a-select-option>
            </a-select>
            <template #prefix>
              <ShopOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-form-item>

          <!-- 密码 -->
          <a-form-item
            name="userPassword"
            :rules="[
              { required: true, message: '请输入密码' },
              { min: 8, message: '密码不能小于 8 位' },
            ]"
          >
            <a-input-password
              v-model:value="formState.userPassword"
              placeholder="请输入密码"
              size="large"
            >
              <template #prefix>
                <LockOutlined style="color: rgba(0, 0, 0, 0.25)" />
              </template>
            </a-input-password>
          </a-form-item>

          <!-- 确认密码 -->
          <a-form-item
            name="checkPassword"
            :rules="[
              { required: true, message: '请输入确认密码' },
              { min: 8, message: '确认密码不能小于 8 位' },
            ]"
          >
            <a-input-password
              v-model:value="formState.checkPassword"
              placeholder="请输入确认密码"
              size="large"
            >
              <template #prefix>
                <LockOutlined style="color: rgba(0, 0, 0, 0.25)" />
              </template>
            </a-input-password>
          </a-form-item>

          <div class="tips">
            已有账号？
            <RouterLink to="/user/login">去登录</RouterLink>
          </div>

          <a-form-item>
            <a-button type="primary" html-type="submit" style="width: 100%" size="large"
              >注册</a-button
            >
          </a-form-item>
        </a-form>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { userRegisterUsingPost } from '@/api/userController'
import { listAllOutletsUsingPost, listLikeOutletsUsingPost } from '@/api/outletController'
import { message } from 'ant-design-vue'
import { reactive, ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { PhoneOutlined, UserOutlined, LockOutlined, ShopOutlined } from '@ant-design/icons-vue'

const formState = reactive<API.UserRegisterRequest>({
  userPhone: '',
  userName: '',
  outletId: undefined,
  userPassword: '',
  checkPassword: '',
})

const router = useRouter()
const outletList = ref<API.OutletVO[]>([])

// 表单验证规则
const phoneRules = [
  { required: true, message: '请输入手机号' },
  {
    pattern: /^1[3-9]\d{9}$/,
    message: '手机号格式不正确',
    trigger: 'blur',
  },
]
const nameRules = [{ required: true, message: '请输入姓名' }]
const formRules = {
  userPhone: phoneRules,
  userName: nameRules,
  outletId: [{ required: true, message: '请选择绑定的网点' }],
  userPassword: [
    { required: true, message: '请输入密码' },
    { min: 8, message: '密码不能小于 8 位' },
  ],
  checkPassword: [
    { required: true, message: '请输入确认密码' },
    { min: 8, message: '确认密码不能小于 8 位' },
  ],
}

// 获取所有网点列表
const fetchOutlets = async () => {
  try {
    const res = await listAllOutletsUsingPost({})
    if (res.data.code === 0 && res.data.data) {
      outletList.value = res.data.data
    }
  } catch (error) {
    console.error('获取网点列表失败', error)
    message.error('获取网点列表失败')
  }
}

/**
 * 提交表单
 * @param values
 */
const handleSubmit = async (values: any) => {
  // 判断两次输入的密码是否一致
  if (formState.userPassword !== formState.checkPassword) {
    message.error('二次输入的密码不一致')
    return
  }
  const res = await userRegisterUsingPost(values)
  // 注册成功，跳转到登录页面
  if (res.data.code === 0 && res.data.data) {
    message.success('注册成功')
    router.push({
      path: '/user/login',
      replace: true,
    })
  } else {
    message.error('注册失败，' + res.data.message)
  }
}

// 组件挂载时获取网点列表
onMounted(() => {
  fetchOutlets()
})

/**
 * 下拉框展开时获取网点列表
 */
const handleDropdownOpen = () => {
  if (outletList.value.length === 0) {
    fetchOutlets()
  }
}

/**
 * 网点模糊搜索
 * @param value
 */
const handleOutletSearch = async (value: string) => {
  if (!value || value.trim() === '') {
    // 如果搜索框为空，获取所有网点
    fetchOutlets()
    return
  }
  try {
    const res = await listLikeOutletsUsingPost({
      outletName: value,
    })
    if (res.data.code === 0 && res.data.data) {
      outletList.value = res.data.data
    }
  } catch (error) {
    console.error('模糊查询网点失败', error)
    message.error('模糊查询网点失败')
  }
}
</script>

<style scoped>
/* 外层：全屏背景与居中控制 */
#userRegisterPage {
  height: 100vh;
  width: 100vw;
  display: flex;
  align-items: center;
  justify-content: center;
  background-image: url('@/assets/login/login-back.png');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  background-color: #f4f7f9;
}

/* 内层：白底注册框卡片 (使用 Flex 布局实现左右分栏) */
.userRegisterPageContainer {
  width: 100%;
  max-width: 850px;
  min-height: 450px;
  background-color: #ffffff;
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.05);
  display: flex;
  overflow: hidden;
}

/* 左侧样式 */
.left {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background-color: #fafbfc;
}

.left .logo-text {
  width: 160px;
  margin-bottom: 40px;
}

.left .illustration {
  width: 100%;
  max-width: 280px;
}

/* 右侧表单样式 */
.right {
  flex: 1;
  /* 注册页多了一个输入框，所以上下 padding 稍微减小一点点以防内容溢出 */
  padding: 40px 60px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.right .title {
  font-size: 22px;
  font-weight: bold;
  color: #333;
  margin-bottom: 30px;
  text-align: left;
}

.tips {
  margin-bottom: 20px;
  color: #888;
  font-size: 14px;
  text-align: right;
}

/* 覆盖 ant-design 的默认输入框高度，使其更贴合大屏登录/注册页 */
:deep(.ant-input-affix-wrapper-lg),
:deep(.ant-input-lg),
:deep(.ant-btn-lg) {
  border-radius: 4px;
}
</style>
