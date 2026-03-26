<template>
  <div id="outletManagePage">
    <!-- 搜索区域 -->
    <a-card :bordered="false" style="margin-bottom: 8px">
      <div style="padding-top: 8px; padding-bottom: 8px">
        <div style="display: flex; align-items: flex-start; gap: 12px; flex-wrap: wrap">
          <a-form layout="inline" :model="searchParams" @finish="doSearch" style="flex: 1">
            <a-form-item label="网点名称">
              <a-input
                v-model:value="searchParams.outletName"
                placeholder="输入网点名称"
                allow-clear
              >
                <template #suffix>
                  <SearchOutlined style="color: #999" />
                </template>
              </a-input>
            </a-form-item>
            <a-form-item label="城市">
              <a-input v-model:value="searchParams.city" placeholder="输入城市" allow-clear>
                <template #suffix>
                  <SearchOutlined style="color: #999" />
                </template>
              </a-input>
            </a-form-item>
            <a-form-item label="联系人">
              <a-input
                v-model:value="searchParams.contactPerson"
                placeholder="输入联系人"
                allow-clear
              />
            </a-form-item>
            <a-form-item label="联系电话">
              <a-input
                v-model:value="searchParams.contactPhone"
                placeholder="输入联系电话"
                allow-clear
              />
            </a-form-item>
            <a-form-item label="状态">
              <a-select
                v-model:value="searchParams.status"
                placeholder="请选择状态"
                style="width: 150px"
                allow-clear
              >
                <a-select-option :value="1">启用</a-select-option>
                <a-select-option :value="0">禁用</a-select-option>
              </a-select>
            </a-form-item>
            <a-form-item style="margin-left: auto">
              <a-space>
                <a-button type="primary" html-type="submit">
                  <template #icon>
                    <SearchOutlined />
                  </template>
                  查询
                </a-button>
                <a-button @click="handleResetSearch">
                  <template #icon>
                    <ReloadOutlined />
                  </template>
                  重置
                </a-button>
              </a-space>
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
      <a-button type="primary" @click="handleAddOutlet">
        <template #icon>
          <PlusOutlined />
        </template>
        新增网点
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
        <template v-if="column.dataIndex === 'status'">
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
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="primary" @click="handleEdit(record)">编辑</a-button>
            <a-button
              v-if="record.status === UserStatusEnum.DISABLED"
              type="primary"
              @click="doEnable(record)"
              >启用</a-button
            >
            <a-button
              v-else-if="record.status === UserStatusEnum.ENABLED"
              class="ant-btn-gray"
              @click="doDisable(record)"
              >禁用</a-button
            >
            <a-button class="ant-btn-dangerous" @click="doDelete(record.id)">删除</a-button>
          </a-space>
        </template>
      </template>
    </a-table>

    <!-- 新增网点弹框 -->
    <a-modal
      v-model:open="addOutletModalVisible"
      title="新增网点"
      width="600px"
      :footer="null"
      @cancel="handleAddOutletCancel"
    >
      <a-form
        :model="addOutletForm"
        name="addOutletForm"
        autocomplete="off"
        @finish="handleAddOutletSubmit"
      >
        <!-- 网点名称 -->
        <a-form-item name="outletName" :rules="[{ required: true, message: '请输入网点名称' }]">
          <a-input v-model:value="addOutletForm.outletName" placeholder="请输入网点名称">
            <template #prefix>
              <ShopOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input>
        </a-form-item>

        <!-- 城市 -->
        <a-form-item name="city" :rules="[{ required: true, message: '请输入城市' }]">
          <a-input v-model:value="addOutletForm.city" placeholder="请输入城市">
            <template #prefix>
              <EnvironmentOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input>
        </a-form-item>

        <!-- 联系人 -->
        <a-form-item name="contactPerson" :rules="[{ required: true, message: '请输入联系人' }]">
          <a-input v-model:value="addOutletForm.contactPerson" placeholder="请输入联系人">
            <template #prefix>
              <UserOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input>
        </a-form-item>

        <!-- 联系电话 -->
        <a-form-item name="contactPhone" :rules="[{ required: true, message: '请输入联系电话' }]">
          <a-input v-model:value="addOutletForm.contactPhone" placeholder="请输入联系电话">
            <template #prefix>
              <PhoneOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input>
        </a-form-item>

        <!-- 状态 -->
        <a-form-item name="status" :rules="[{ required: true, message: '请选择状态' }]">
          <a-select v-model:value="addOutletForm.status" placeholder="请选择状态">
            <a-select-option :value="1">启用</a-select-option>
            <a-select-option :value="0">禁用</a-select-option>
          </a-select>
        </a-form-item>

        <div style="text-align: right; margin-top: 16px">
          <a-button style="margin-right: 8px" @click="handleAddOutletCancel">取消</a-button>
          <a-button type="primary" html-type="submit">提交</a-button>
        </div>
      </a-form>
    </a-modal>

    <!-- 编辑网点弹框 -->
    <a-modal
      v-model:open="editOutletModalVisible"
      title="编辑网点"
      width="600px"
      :footer="null"
      @cancel="handleEditOutletCancel"
    >
      <a-form
        :model="editOutletForm"
        name="editOutletForm"
        autocomplete="off"
        @finish="handleEditOutletSubmit"
      >
        <!-- 网点名称 -->
        <a-form-item name="outletName" :rules="[{ required: true, message: '请输入网点名称' }]">
          <a-input v-model:value="editOutletForm.outletName" placeholder="请输入网点名称">
            <template #prefix>
              <ShopOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input>
        </a-form-item>

        <!-- 城市 -->
        <a-form-item name="city" :rules="[{ required: true, message: '请输入城市' }]">
          <a-input v-model:value="editOutletForm.city" placeholder="请输入城市">
            <template #prefix>
              <EnvironmentOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input>
        </a-form-item>

        <!-- 联系人 -->
        <a-form-item name="contactPerson" :rules="[{ required: true, message: '请输入联系人' }]">
          <a-input v-model:value="editOutletForm.contactPerson" placeholder="请输入联系人">
            <template #prefix>
              <UserOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input>
        </a-form-item>

        <!-- 联系电话 -->
        <a-form-item name="contactPhone" :rules="[{ required: true, message: '请输入联系电话' }]">
          <a-input v-model:value="editOutletForm.contactPhone" placeholder="请输入联系电话">
            <template #prefix>
              <PhoneOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input>
        </a-form-item>

        <!-- 状态 -->
        <a-form-item name="status" :rules="[{ required: true, message: '请选择状态' }]">
          <a-select v-model:value="editOutletForm.status" placeholder="请选择状态">
            <a-select-option :value="1">启用</a-select-option>
            <a-select-option :value="0">禁用</a-select-option>
          </a-select>
        </a-form-item>

        <div style="text-align: right; margin-top: 16px">
          <a-button style="margin-right: 8px" @click="handleEditOutletCancel">取消</a-button>
          <a-button type="primary" html-type="submit">提交</a-button>
        </div>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import {
  listOutletByPageUsingPost,
  disableOutletUsingPost,
  enableOutletUsingPost,
  disableOrDeleteOutletUsingPost,
  addOutletUsingPost,
  updateOutletUsingPost,
} from '@/api/outletController'
import { message } from 'ant-design-vue'
import {
  PlusOutlined,
  CloseOutlined,
  ReloadOutlined,
  SearchOutlined,
  UserOutlined,
  PhoneOutlined,
  ShopOutlined,
  EnvironmentOutlined,
} from '@ant-design/icons-vue'
import dayjs from 'dayjs'
import { UserStatusEnum, getUserStatusLabel, getUserStatusColor } from '@/enums/status.enum'

const columns = [
  {
    title: '网点名称',
    dataIndex: 'outletName',
  },
  {
    title: '城市',
    dataIndex: 'city',
  },
  {
    title: '联系人',
    dataIndex: 'contactPerson',
  },
  {
    title: '联系电话',
    dataIndex: 'contactPhone',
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
const dataList = ref<API.OutletVO[]>([])
const total = ref(0)

// 搜索条件
const searchParams = reactive<API.OutletQueryRequest>({
  current: 1,
  pageSize: 10,
})

// 刷新 loading 状态
const refreshLoading = ref(false)

// 刷新图标
const refreshIcon = ref<any>(null)

// 新增网点表单
const addOutletForm = reactive<API.OutletAddRequest>({
  outletName: '',
  city: '',
  contactPerson: '',
  contactPhone: '',
  status: 1,
})

// 编辑网点表单
const editOutletForm = reactive<API.OutletUpdateRequest>({
  id: undefined,
  outletName: '',
  city: '',
  contactPerson: '',
  contactPhone: '',
  status: 1,
})

// 新增网点弹框相关
const addOutletModalVisible = ref(false)
const handleAddOutlet = () => {
  addOutletModalVisible.value = true
}
const handleAddOutletCancel = () => {
  addOutletModalVisible.value = false
}
// 编辑网点弹框相关
const editOutletModalVisible = ref(false)

const clearSearchField = (field: keyof API.OutletQueryRequest) => {
  searchParams[field] = undefined
}

const handleResetSearch = () => {
  searchParams.outletName = undefined
  searchParams.city = undefined
  searchParams.contactPerson = undefined
  searchParams.contactPhone = undefined
  searchParams.status = undefined
  searchParams.current = 1
  fetchData()
}

// 获取数据
const fetchData = async () => {
  const res = await listOutletByPageUsingPost({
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

// 删除数据
const doDelete = async (id: number) => {
  if (!id) {
    return
  }
  const res = await disableOrDeleteOutletUsingPost({ id })
  if (res.data.code === 0) {
    message.success('删除成功')
    // 刷新数据
    fetchData()
  } else {
    message.error('删除失败')
  }
}

// 禁用网点
const doDisable = async (record: API.OutletVO) => {
  if (!record.id) {
    return
  }
  const res = await disableOutletUsingPost({
    id: record.id,
    status: UserStatusEnum.DISABLED,
  })
  if (res.data.code === 0) {
    message.success('网点已禁用')
    // 刷新数据
    fetchData()
  } else {
    message.error('操作失败')
  }
}

// 启用网点
const doEnable = async (record: API.OutletVO) => {
  if (!record.id) {
    return
  }
  const res = await enableOutletUsingPost({
    id: record.id,
    status: UserStatusEnum.ENABLED,
  })
  if (res.data.code === 0) {
    message.success('网点已启用')
    // 刷新数据
    fetchData()
  } else {
    message.error('操作失败')
  }
}

const handleAddOutletSubmit = async (values: any) => {
  const res = await addOutletUsingPost({
    outletName: addOutletForm.outletName,
    city: addOutletForm.city,
    contactPerson: addOutletForm.contactPerson,
    contactPhone: addOutletForm.contactPhone,
    status: addOutletForm.status,
  })
  if (res.data.code === 0 && res.data.data) {
    message.success('网点添加成功')
    addOutletModalVisible.value = false
    // 刷新数据
    fetchData()
  } else {
    message.error('添加失败，' + res.data.message)
  }
}

const handleEdit = async (record: API.OutletVO) => {
  editOutletModalVisible.value = true
  editOutletForm.id = record.id
  editOutletForm.outletName = record.outletName
  editOutletForm.city = record.city
  editOutletForm.contactPerson = record.contactPerson
  editOutletForm.contactPhone = record.contactPhone
  editOutletForm.status = record.status ?? 1
}

const handleEditOutletCancel = () => {
  editOutletModalVisible.value = false
}

const handleEditOutletSubmit = async (values: any) => {
  const res = await updateOutletUsingPost({
    id: editOutletForm.id,
    outletName: editOutletForm.outletName,
    city: editOutletForm.city,
    contactPerson: editOutletForm.contactPerson,
    contactPhone: editOutletForm.contactPhone,
    status: editOutletForm.status,
  })
  if (res.data.code === 0 && res.data.data) {
    message.success('网点信息更新成功')
    editOutletModalVisible.value = false
    // 刷新数据
    fetchData()
  } else {
    message.error('更新失败，' + res.data.message)
  }
}

// 页面加载时请求一次
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
#outletManagePage {
}

/* 调整ant-card-body的上下padding */
:deep(.ant-card-body) {
  padding: 2px 12px !important;
}

/* 搜索表单项间距优化 */
:deep(.ant-form-item) {
  margin-bottom: 12px !important;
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
