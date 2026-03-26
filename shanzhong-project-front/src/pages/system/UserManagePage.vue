<template>
  <div id="userManagePage">
    <!-- 搜索区域 -->
    <a-card :bordered="false" style="margin-bottom: 8px">
      <div style="padding-top: 8px; padding-bottom: 8px">
        <!-- 快速搜索区域 -->
        <div
          style="
            display: flex;
            align-items: center;
            gap: 12px;
            margin-bottom: 16px;
            flex-wrap: wrap;
          "
        >
          <a-form layout="inline" :model="searchParams" @finish="doSearch">
            <a-form-item label="手机号">
              <a-input v-model:value="searchParams.userPhone" placeholder="输入手机号" allow-clear>
                <template #suffix>
                  <SearchOutlined style="color: #999" />
                </template>
              </a-input>
            </a-form-item>
            <a-form-item label="用户名">
              <a-input v-model:value="searchParams.userName" placeholder="输入用户名" allow-clear>
                <template #suffix>
                  <UserOutlined style="color: #999" />
                </template>
              </a-input>
            </a-form-item>
          </a-form>
        </div>

        <!-- 筛选条件 -->
        <div
          style="display: flex; align-items: center; gap: 12px; flex-wrap: wrap; margin-bottom: 8px"
        >
          <a-form layout="inline" :model="searchParams" @finish="doSearch" style="flex: 1">
            <a-form-item label="网点名称">
              <a-select
                v-model:value="searchParams.outletId"
                placeholder="请选择网点名称"
                style="width: 200px"
                allow-clear
                :show-search="true"
                :filter-option="false"
                :not-found-content="outletSearchLoading ? undefined : null"
                :loading="outletSearchLoading"
                @search="handleOutletSearch"
              >
                <a-select-option
                  v-for="outlet in filteredOutletList"
                  :key="outlet.id"
                  :value="outlet.id"
                >
                  {{ outlet.outletName }}
                </a-select-option>
              </a-select>
            </a-form-item>
            <a-form-item label="角色">
              <a-select
                v-model:value="searchParams.userRole"
                placeholder="请选择角色"
                style="width: 150px"
                allow-clear
              >
                <a-select-option :value="UserRoleEnum.OUTLET">
                  {{ getUserRoleLabel(UserRoleEnum.OUTLET) }}
                </a-select-option>
                <a-select-option :value="UserRoleEnum.ADMIN">
                  {{ getUserRoleLabel(UserRoleEnum.ADMIN) }}
                </a-select-option>
                <a-select-option :value="UserRoleEnum.FINANCE">
                  {{ getUserRoleLabel(UserRoleEnum.FINANCE) }}
                </a-select-option>
              </a-select>
            </a-form-item>
            <a-form-item label="状态">
              <a-select
                v-model:value="searchParams.status"
                placeholder="请选择状态"
                style="width: 150px"
                allow-clear
              >
                <a-select-option :value="UserStatusEnum.ENABLED">
                  {{ getUserStatusLabel(UserStatusEnum.ENABLED) }}
                </a-select-option>
                <a-select-option :value="UserStatusEnum.DISABLED">
                  {{ getUserStatusLabel(UserStatusEnum.DISABLED) }}
                </a-select-option>
              </a-select>
            </a-form-item>
            <a-form-item style="margin-left: auto">
              <a-button type="primary" html-type="submit">
                <template #icon>
                  <SearchOutlined />
                </template>
                查询
              </a-button>
              <a-button style="margin-left: 8px" @click="handleResetSearch">
                <template #icon>
                  <ReloadOutlined />
                </template>
                重置
              </a-button>
            </a-form-item>
          </a-form>
        </div>
      </div>
    </a-card>

    <!-- 操作按钮区域 -->
    <div
      style="
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16px;
      "
    >
      <a-button type="primary" @click="handleAddUser">
        <template #icon>
          <PlusOutlined />
        </template>
        新增用户
      </a-button>
      <a-button type="default" @click="handleRefresh" :loading="refreshLoading" :icon="refreshIcon">
        刷新
      </a-button>
    </div>

    <div style="margin-top: 16px"></div>

    <a-table
      :columns="columns"
      :data-source="dataList"
      :pagination="pagination"
      @change="doTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.dataIndex === 'userRole'">
          <a-tag :color="getUserRoleColor(record.userRole)">
            {{ getUserRoleLabel(record.userRole) }}
          </a-tag>
        </template>
        <template v-else-if="column.dataIndex === 'status'">
          <div v-if="record.status === UserStatusEnum.ENABLED">
            <a-tag :color="getUserStatusColor(record.status)">启用</a-tag>
          </div>
          <div v-else-if="record.status === UserStatusEnum.DISABLED">
            <a-tag :color="getUserStatusColor(record.status)">冻结/禁用</a-tag>
          </div>
          <div v-else>
            <a-tag color="gray">未知</a-tag>
          </div>
        </template>
        <template v-else-if="column.dataIndex === 'createTime'">
          {{ dayjs(record.createTime).format('YYYY-MM-DD HH:mm:ss') }}
        </template>
        <template v-else-if="column.dataIndex === 'updateTime'">
          {{ dayjs(record.updateTime).format('YYYY-MM-DD HH:mm:ss') }}
        </template>
        <template v-else-if="column.dataIndex === 'outletName'">
          {{ record.outletName || '-' }}
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="primary" @click="handleEdit(record)">编辑</a-button>
            <a-button type="primary" @click="handleResetPassword(record)">重置密码</a-button>
            <a-button
              v-if="record.status === UserStatusEnum.DISABLED"
              type="primary"
              @click="doEnable(record.id)"
              >启用</a-button
            >
            <a-button
              v-else-if="record.status === UserStatusEnum.ENABLED"
              class="ant-btn-gray"
              @click="doDisable(record.id)"
              >禁用</a-button
            >
            <a-button class="ant-btn-dangerous" @click="doDelete(record.id)">删除</a-button>
          </a-space>
        </template>
      </template>
    </a-table>

    <!-- 新增用户弹框 -->
    <a-modal
      v-model:open="addUserModalVisible"
      title="新增用户"
      width="600px"
      :footer="null"
      @cancel="handleAddUserCancel"
    >
      <a-form
        :model="addUserForm"
        name="addUserForm"
        autocomplete="off"
        :rules="addUserFormRules"
        @finish="handleAddUserSubmit"
      >
        <!-- 手机号 -->
        <a-form-item name="userPhone" :rules="addUserFormRules.userPhone">
          <a-input v-model:value="addUserForm.userPhone" placeholder="请输入手机号">
            <template #prefix>
              <PhoneOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input>
        </a-form-item>

        <!-- 姓名 -->
        <a-form-item name="userName" :rules="addUserFormRules.userName">
          <a-input v-model:value="addUserForm.userName" placeholder="请输入姓名">
            <template #prefix>
              <UserOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input>
        </a-form-item>

        <!-- 网点（下拉选择） -->
        <a-form-item name="outletId" :rules="addUserFormRules.outletId">
          <a-select v-model:value="addUserForm.outletId" placeholder="请选择绑定的网点">
            <a-select-option v-for="outlet in outletList" :key="outlet.id" :value="outlet.id">
              {{ outlet.outletName }}
            </a-select-option>
          </a-select>
        </a-form-item>

        <!-- 用户角色 -->
        <a-form-item name="userRole" :rules="addUserFormRules.userRole">
          <a-select v-model:value="addUserForm.userRole" placeholder="请选择用户角色">
            <a-select-option :value="UserRoleEnum.OUTLET">
              {{ getUserRoleLabel(UserRoleEnum.OUTLET) }}
            </a-select-option>
            <a-select-option :value="UserRoleEnum.ADMIN">
              {{ getUserRoleLabel(UserRoleEnum.ADMIN) }}
            </a-select-option>
            <a-select-option :value="UserRoleEnum.FINANCE">
              {{ getUserRoleLabel(UserRoleEnum.FINANCE) }}
            </a-select-option>
          </a-select>
        </a-form-item>

        <!-- 密码 -->
        <a-form-item name="userPassword" :rules="addUserFormRules.userPassword">
          <a-input-password v-model:value="addUserForm.userPassword" placeholder="请输入密码">
            <template #prefix>
              <LockOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input-password>
        </a-form-item>

        <!-- 确认密码 -->
        <a-form-item name="checkPassword" :rules="addUserFormRules.checkPassword">
          <a-input-password v-model:value="addUserForm.checkPassword" placeholder="请输入确认密码">
            <template #prefix>
              <LockOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input-password>
        </a-form-item>

        <div style="text-align: right; margin-top: 16px">
          <a-button style="margin-right: 8px" @click="handleAddUserCancel">取消</a-button>
          <a-button type="primary" html-type="submit">提交</a-button>
        </div>
      </a-form>
    </a-modal>

    <!-- 编辑用户弹框 -->
    <a-modal
      v-model:open="editUserModalVisible"
      title="编辑用户"
      width="600px"
      :footer="null"
      @cancel="handleEditUserCancel"
    >
      <a-form
        :model="editUserForm"
        name="editUserForm"
        autocomplete="off"
        :rules="editUserFormRules"
        @finish="handleEditUserSubmit"
      >
        <!-- 手机号 -->
        <a-form-item name="userPhone" :rules="editUserFormRules.userPhone">
          <a-input v-model:value="editUserForm.userPhone" placeholder="请输入手机号">
            <template #prefix>
              <PhoneOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input>
        </a-form-item>

        <!-- 姓名 -->
        <a-form-item name="userName" :rules="editUserFormRules.userName">
          <a-input v-model:value="editUserForm.userName" placeholder="请输入姓名">
            <template #prefix>
              <UserOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input>
        </a-form-item>

        <!-- 网点（下拉选择） -->
        <a-form-item name="outletId" :rules="editUserFormRules.outletId">
          <a-select v-model:value="editUserForm.outletId" placeholder="请选择绑定的网点">
            <a-select-option v-for="outlet in outletList" :key="outlet.id" :value="outlet.id">
              {{ outlet.outletName }}
            </a-select-option>
          </a-select>
        </a-form-item>

        <!-- 用户角色 -->
        <a-form-item name="userRole" :rules="editUserFormRules.userRole">
          <a-select v-model:value="editUserForm.userRole" placeholder="请选择用户角色">
            <a-select-option :value="UserRoleEnum.OUTLET">
              {{ getUserRoleLabel(UserRoleEnum.OUTLET) }}
            </a-select-option>
            <a-select-option :value="UserRoleEnum.ADMIN">
              {{ getUserRoleLabel(UserRoleEnum.ADMIN) }}
            </a-select-option>
            <a-select-option :value="UserRoleEnum.FINANCE">
              {{ getUserRoleLabel(UserRoleEnum.FINANCE) }}
            </a-select-option>
          </a-select>
        </a-form-item>

        <div style="text-align: right; margin-top: 16px">
          <a-button style="margin-right: 8px" @click="handleEditUserCancel">取消</a-button>
          <a-button type="primary" html-type="submit">提交</a-button>
        </div>
      </a-form>
    </a-modal>

    <!-- 重置密码弹框 -->
    <a-modal
      v-model:open="resetPasswordModalVisible"
      title="重置密码"
      width="500px"
      :footer="null"
      @cancel="handleResetPasswordCancel"
    >
      <a-form
        :model="resetPasswordForm"
        name="resetPasswordForm"
        autocomplete="off"
        :rules="resetPasswordFormRules"
        @finish="handleResetPasswordSubmit"
      >
        <!-- 新密码 -->
        <a-form-item name="newPassword" :rules="resetPasswordFormRules.newPassword">
          <a-input-password
            v-model:value="resetPasswordForm.newPassword"
            placeholder="请输入新密码"
          >
            <template #prefix>
              <LockOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input-password>
        </a-form-item>

        <!-- 确认新密码 -->
        <a-form-item name="checkNewPassword" :rules="resetPasswordFormRules.checkNewPassword">
          <a-input-password
            v-model:value="resetPasswordForm.checkNewPassword"
            placeholder="请输入确认新密码"
          >
            <template #prefix>
              <LockOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input-password>
        </a-form-item>

        <div style="text-align: right; margin-top: 16px">
          <a-button style="margin-right: 8px" @click="handleResetPasswordCancel">取消</a-button>
          <a-button type="primary" html-type="submit">提交</a-button>
        </div>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import {
  deleteUserUsingPost,
  listUserVoByPageUsingPost,
  disableUserUsingPost,
  enableUserUsingPost,
  addUserUsingPost,
  getUserVoByIdUsingGet,
  updateUserUsingPost,
  resetPasswordUsingPost,
} from '@/api/userController'
import { message } from 'ant-design-vue'
import { listAllOutletsUsingPost, listLikeOutletsUsingPost } from '@/api/outletController'
import dayjs from 'dayjs'
import { UserStatusEnum, getUserStatusLabel, getUserStatusColor } from '@/enums/status.enum'
import { UserRoleEnum, getUserRoleLabel, getUserRoleColor } from '@/enums/user.enum'
import {
  PlusOutlined,
  PhoneOutlined,
  UserOutlined,
  LockOutlined,
  CloseOutlined,
  ReloadOutlined,
  SearchOutlined,
  SettingOutlined,
} from '@ant-design/icons-vue'

const columns = [
  {
    title: '手机号',
    dataIndex: 'userPhone',
  },
  {
    title: '用户名',
    dataIndex: 'userName',
  },
  {
    title: '用户角色',
    dataIndex: 'userRole',
  },
  {
    title: '网点',
    dataIndex: 'outletName',
  },
  {
    title: '状态',
    dataIndex: 'status',
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
  },
  {
    title: '更新时间',
    dataIndex: 'updateTime',
  },
  {
    title: '操作',
    key: 'action',
  },
]
// 数据
const dataList = ref<API.UserVO[]>([])
const total = ref(0)

// 搜索条件
const searchParams = reactive<API.UserQueryRequest>({
  current: 1,
  pageSize: 10,
})

// 刷新 loading 状态
const refreshLoading = ref(false)

// 刷新图标
const refreshIcon = ref<any>(null)

// 新增用户弹框相关
const addUserModalVisible = ref(false)
// 编辑用户弹框相关
const editUserModalVisible = ref(false)
// 重置密码弹框相关
const resetPasswordModalVisible = ref(false)
// 网点列表
const outletList = ref<API.OutletVO[]>([])
// 网点搜索相关
const outletSearchLoading = ref(false)
const filteredOutletList = ref<API.OutletVO[]>([])
// 折叠面板
const activeCollapseKeys = ref<string[]>([])

// 新增用户表单
const addUserForm = reactive<API.UserAddRequest>({
  userPhone: '',
  userName: '',
  outletId: undefined,
  userRole: undefined,
  userPassword: '',
  checkPassword: '',
  userAvatar: '',
  userProfile: '',
  status: 1,
})

// 编辑用户表单
const editUserForm = reactive<API.UserUpdateRequest>({
  id: undefined,
  userPhone: '',
  userName: '',
  outletId: undefined,
  userRole: undefined,
  userAvatar: '',
  userProfile: '',
  status: 1,
})

// 重置密码表单
const resetPasswordForm = reactive<API.UserResetPasswordRequest>({
  id: undefined,
  newPassword: '',
  checkNewPassword: '',
})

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
const addUserFormRules = reactive({
  userPhone: phoneRules,
  userName: nameRules,
  outletId: [{ required: true, message: '请选择绑定的网点' }],
  userRole: [{ required: true, message: '请选择用户角色' }],
  userPassword: [
    { required: true, message: '请输入密码' },
    { min: 8, message: '密码不能小于 8 位' },
  ],
  checkPassword: [
    { required: true, message: '请输入确认密码' },
    { min: 8, message: '确认密码不能小于 8 位' },
  ],
})
const editUserFormRules = reactive({
  userPhone: phoneRules,
  userName: nameRules,
  outletId: [{ required: true, message: '请选择绑定的网点' }],
  userRole: [{ required: true, message: '请选择用户角色' }],
})
const resetPasswordFormRules = reactive({
  newPassword: [
    { required: true, message: '请输入新密码' },
    { min: 8, message: '新密码不能小于 8 位' },
  ],
  checkNewPassword: [
    { required: true, message: '请输入确认新密码' },
    { min: 8, message: '确认新密码不能小于 8 位' },
  ],
})

// 刷新数据
const handleRefresh = async () => {
  refreshLoading.value = true
  try {
    await fetchData()
    message.success('刷新成功')
  } catch (error) {
    message.error('刷新失败')
  } finally {
    refreshLoading.value = false
  }
}

// 获取数据
const fetchData = async () => {
  const res = await listUserVoByPageUsingPost({
    ...searchParams,
  })
  if (res.data.data) {
    dataList.value = res.data.data.records ?? []
    total.value = Number(res.data.data.total) ?? 0
  } else {
    message.error('获取数据失败，' + res.data.message)
  }
}

// 分页参数
const pagination = computed(() => {
  return {
    current: searchParams.current ?? 1,
    pageSize: searchParams.pageSize ?? 10,
    total: total.value,
    showSizeChanger: true,
    showTotal: (total: number) => `共 ${total} 条`,
  }
})

// 表格变化处理
const doTableChange = (page: any) => {
  searchParams.current = page.current
  searchParams.pageSize = page.pageSize
  fetchData()
}

// 获取数据
const doSearch = () => {
  // 重置页码
  searchParams.current = 1
  fetchData()
}

// 删除数据
const doDelete = async (id: number) => {
  if (!id) {
    return
  }
  const res = await deleteUserUsingPost({ id })
  if (res.data.code === 0) {
    message.success('删除成功')
    // 刷新数据
    fetchData()
  } else {
    message.error('删除失败')
  }
}

// 启用用户
const doEnable = async (id: number) => {
  if (!id) {
    return
  }
  const res = await enableUserUsingPost({ id })
  if (res.data.code === 0) {
    message.success('用户已启用')
    // 刷新数据
    fetchData()
  } else {
    message.error('操作失败')
  }
}

// 禁用用户
const doDisable = async (id: number) => {
  if (!id) {
    return
  }
  const res = await disableUserUsingPost({ id })
  if (res.data.code === 0) {
    message.success('用户已禁用')
    // 刷新数据
    fetchData()
  } else {
    message.error('操作失败')
  }
}

// 获取网点列表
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

// 新增用户相关方法
const handleAddUser = () => {
  addUserModalVisible.value = true
  // 获取网点列表
  fetchOutlets()
}

const handleAddUserCancel = () => {
  addUserModalVisible.value = false
  // 重置表单
  addUserForm.userPhone = ''
  addUserForm.userName = ''
  addUserForm.outletId = undefined
  addUserForm.userRole = undefined
  addUserForm.userPassword = ''
  addUserForm.checkPassword = ''
}

const handleEdit = async (record: API.UserVO) => {
  editUserModalVisible.value = true
  // 获取网点列表
  fetchOutlets()
  // 获取用户详情
  const res = await getUserVoByIdUsingGet({ id: record.id })
  if (res.data.code === 0 && res.data.data) {
    editUserForm.id = res.data.data.id
    editUserForm.userPhone = res.data.data.userPhone
    editUserForm.userName = res.data.data.userName
    editUserForm.outletId = res.data.data.outletId
    editUserForm.userRole = res.data.data.userRole
    editUserForm.userAvatar = res.data.data.userAvatar
    editUserForm.userProfile = res.data.data.userProfile
  }
}

const handleEditUserCancel = () => {
  editUserModalVisible.value = false
  // 重置表单
  editUserForm.id = undefined
  editUserForm.userPhone = ''
  editUserForm.userName = ''
  editUserForm.outletId = undefined
  editUserForm.userRole = undefined
  editUserForm.userAvatar = ''
  editUserForm.userProfile = ''
}

const handleEditUserSubmit = async (values: any) => {
  const res = await updateUserUsingPost({
    id: editUserForm.id,
    userPhone: editUserForm.userPhone,
    userName: editUserForm.userName,
    outletId: editUserForm.outletId,
    userRole: editUserForm.userRole,
    userAvatar: editUserForm.userAvatar,
    userProfile: editUserForm.userProfile,
  })
  if (res.data.code === 0 && res.data.data) {
    message.success('用户信息更新成功')
    editUserModalVisible.value = false
    // 刷新数据
    fetchData()
  } else {
    message.error('更新失败，' + res.data.message)
  }
}

const handleResetPassword = (record: API.UserVO) => {
  resetPasswordModalVisible.value = true
  resetPasswordForm.id = record.id
}

const handleResetPasswordCancel = () => {
  resetPasswordModalVisible.value = false
  resetPasswordForm.newPassword = ''
  resetPasswordForm.checkNewPassword = ''
}

const handleResetPasswordSubmit = async (values: any) => {
  // 判断两次输入的新密码是否一致
  if (resetPasswordForm.newPassword !== resetPasswordForm.checkNewPassword) {
    message.error('两次输入的新密码不一致')
    return
  }
  const res = await resetPasswordUsingPost({
    id: resetPasswordForm.id,
    newPassword: resetPasswordForm.newPassword,
    checkNewPassword: resetPasswordForm.checkNewPassword,
  })
  if (res.data.code === 0 && res.data.data) {
    message.success('密码重置成功')
    resetPasswordModalVisible.value = false
    // 刷新数据
    fetchData()
  } else {
    message.error('重置失败，' + res.data.message)
  }
}

const clearSearchField = (field: keyof API.UserQueryRequest) => {
  searchParams[field] = undefined
}

const handleOutletSearch = async (value: string) => {
  if (!value) {
    filteredOutletList.value = []
    outletSearchLoading.value = false
    return
  }
  outletSearchLoading.value = true
  try {
    const res = await listLikeOutletsUsingPost({
      outletName: value,
      pageSize: 20,
    })
    if (res.data.code === 0 && res.data.data) {
      filteredOutletList.value = res.data.data
    } else {
      filteredOutletList.value = []
    }
  } catch (error) {
    console.error('搜索网点失败', error)
    message.error('搜索网点失败')
    filteredOutletList.value = []
  } finally {
    outletSearchLoading.value = false
  }
}

const handleResetSearch = () => {
  searchParams.userPhone = undefined
  searchParams.userName = undefined
  searchParams.outletId = undefined
  searchParams.userRole = undefined
  searchParams.status = undefined
  searchParams.current = 1
  fetchData()
}

const handleAddUserSubmit = async (values: any) => {
  // 判断两次输入的密码是否一致
  if (addUserForm.userPassword !== addUserForm.checkPassword) {
    message.error('两次输入的密码不一致')
    return
  }
  const res = await addUserUsingPost({
    userPhone: addUserForm.userPhone,
    userName: addUserForm.userName,
    outletId: addUserForm.outletId,
    userRole: addUserForm.userRole,
    userPassword: addUserForm.userPassword,
    checkPassword: addUserForm.checkPassword,
    userAvatar: addUserForm.userAvatar,
    userProfile: addUserForm.userProfile,
    status: addUserForm.status,
  })
  if (res.data.code === 0 && res.data.data) {
    message.success('用户添加成功')
    addUserModalVisible.value = false
    // 重置表单
    addUserForm.userPhone = ''
    addUserForm.userName = ''
    addUserForm.outletId = undefined
    addUserForm.userRole = undefined
    addUserForm.userPassword = ''
    addUserForm.checkPassword = ''
    // 刷新数据
    fetchData()
  } else {
    message.error('添加失败，' + res.data.message)
  }
}

// 页面加载时请求一次
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
#userManagePage {
}

/* 调整ant-card-body的上下padding */
:deep(.ant-card-body) {
  padding: 2px 12px !important;
}

/* 删除按钮样式 - 降低饱和度的红色 */
.ant-btn-dangerous {
  background-color: #e74c3c;
  border-color: #e74c3c;
  color: white;
}

.ant-btn-dangerous:hover {
  background-color: #c0392b;
  border-color: #c0392b;
  color: white;
}

/* 下线按钮样式 - 灰色背景（与商品管理页面保持一致） */
.ant-btn-gray {
  background-color: #7a7a7a;
  border-color: #7a7a7a;
  color: white;
}

.ant-btn-gray:hover {
  background-color: #666666;
  border-color: #666666;
  color: white;
}
</style>
