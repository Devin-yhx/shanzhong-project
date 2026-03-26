<template>
  <div id="userLoginPage">
    <div class="userLoginPageContainer">
      <div class="left">
        <img src="@/assets/login/login-logo.png" alt="电掣云工单" class="logo-text" />
        <img src="@/assets/login/login-leftImg.png" alt="插画" class="illustration" />
      </div>

      <div class="right">
        <h2 class="title">登录</h2>
        <a-form :model="formState" name="basic" autocomplete="off" @finish="handleSubmit">
          <!-- 手机号 -->
          <a-form-item
            name="userPhone"
            :rules="[
              { required: true, message: '请输入手机号' },
              { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' },
            ]"
          >
            <a-input v-model:value="formState.userPhone" placeholder="请输入手机号" size="large">
              <template #prefix>
                <PhoneOutlined style="color: rgba(0, 0, 0, 0.25)" />
              </template>
            </a-input>
          </a-form-item>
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

          <div class="tips">
            没有账号？
            <a href="javascript:void(0)" @click="handleToRegister">去注册</a>
          </div>

          <a-form-item>
            <a-button type="primary" html-type="submit" style="width: 100%" size="large">
              登录
            </a-button>
          </a-form-item>
        </a-form>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { userLoginUsingPost } from '@/api/userController'
import { useLoginUserStore } from '@/stores/useLoginUserStore'
import { message } from 'ant-design-vue'
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { PhoneOutlined, LockOutlined } from '@ant-design/icons-vue'

const formState = reactive<API.UserLoginRequest>({
  userPhone: '',
  userPassword: '',
})

const router = useRouter()
const loginUserStore = useLoginUserStore()

/**
 * 跳转到注册页面
 */
const handleToRegister = () => {
  router.push('/user/register')
}

/**
 * 提交表单
 * @param values
 */
const handleSubmit = async (values: any) => {
  const res = await userLoginUsingPost(values)
  // 登录成功，把登录态保存到全局状态中
  if (res.data.code === 0 && res.data.data) {
    await loginUserStore.fetchLoginUser()
    message.success('登录成功')
    router.push({
      path: '/',
      replace: true,
    })
  } else {
    message.error('登录失败，' + res.data.message)
  }
}
</script>

<style scoped>
/* 外层：全屏背景与居中控制 */
#userLoginPage {
  height: 100vh;
  width: 100vw;
  display: flex;
  align-items: center;
  justify-content: center;
  background-image: url('@/assets/login/login-back.png');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  background-color: #f4f7f9; /* 添加一个兜底背景色 */
}

/* 内层：白底登录框卡片 (使用 Flex 布局实现左右分栏) */
.userLoginPageContainer {
  width: 100%;
  max-width: 850px; /* 宽度拉伸以适应左右两块内容 */
  min-height: 450px; /* 给一个最小高度让版面显得大气 */
  background-color: #ffffff;
  border-radius: 12px; /* 圆角稍微加大一点更现代 */
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.05); /* 阴影调柔和 */
  display: flex; /* 关键：开启弹性布局 */
  overflow: hidden; /* 保证内部元素不会超出圆角边界 */
}

/* 左侧样式 */
.left {
  flex: 1; /* 占据一半宽度 */
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background-color: #fafbfc; /* 左侧可以稍微给一点极浅的灰底，或者直接用 #fff */
}

.left .logo-text {
  width: 160px; /* 根据你的实际 logo 比例调整 */
  margin-bottom: 40px;
}

.left .illustration {
  width: 100%;
  max-width: 280px; /* 控制插画的最大宽度 */
}

/* 右侧表单样式 */
.right {
  flex: 1; /* 占据另一半宽度 */
  padding: 60px 60px; /* 给表单足够的内边距 */
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.right .title {
  font-size: 22px;
  font-weight: bold;
  color: #333;
  margin-bottom: 30px;
  text-align: left; /* 匹配图片中的左对齐 */
}

.tips {
  margin-bottom: 20px;
  color: #888;
  font-size: 14px;
  text-align: right;
}

/* 覆盖 ant-design 的默认输入框高度，使其更贴合大屏登录页 */
:deep(.ant-input-affix-wrapper-lg),
:deep(.ant-input-lg),
:deep(.ant-btn-lg) {
  border-radius: 4px; /* 稍微柔和的边框 */
}
</style>
