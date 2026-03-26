<template>
  <div id="brandManagePage">
    <!-- 搜索区域 -->
    <a-card :bordered="false" style="margin-bottom: 8px">
      <div style="padding-top: 8px; padding-bottom: 8px">
        <!-- 搜索区域 -->
        <div
          style="
            display: flex;
            align-items: center;
            gap: 12px;
            margin-bottom: 16px;
            flex-wrap: wrap;
          "
        >
          <a-form layout="inline" :model="searchParams" @finish="doSearch" style="flex: 1">
            <a-form-item label="品牌名称">
              <a-input
                v-model:value="searchParams.brandName"
                placeholder="输入品牌名称"
                allow-clear
              >
                <template #suffix>
                  <SearchOutlined style="color: #999" />
                </template>
              </a-input>
            </a-form-item>
            <a-form-item label="状态">
              <a-select
                v-model:value="searchParams.status"
                placeholder="选择状态"
                style="width: 120px"
                allow-clear
              >
                <a-select-option :value="undefined">全部</a-select-option>
                <a-select-option :value="0">禁用</a-select-option>
                <a-select-option :value="1">启用</a-select-option>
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
      <a-button type="primary" @click="handleAddBrand">
        <template #icon>
          <PlusOutlined />
        </template>
        新增品牌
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
            <a-tag :color="getUserStatusColor(record.status)">禁用</a-tag>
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

    <!-- 新增品牌弹框 -->
    <a-modal
      v-model:open="addBrandModalVisible"
      title="新增品牌"
      width="600px"
      :footer="null"
      @cancel="handleAddBrandCancel"
    >
      <a-form
        :model="addBrandForm"
        name="addBrandForm"
        autocomplete="off"
        :rules="addBrandFormRules"
        @finish="handleAddBrandSubmit"
      >
        <!-- 品牌名称 -->
        <a-form-item name="brandName" :rules="addBrandFormRules.brandName">
          <a-input v-model:value="addBrandForm.brandName" placeholder="请输入品牌名称">
            <template #prefix>
              <FileOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input>
        </a-form-item>

        <div style="text-align: right; margin-top: 16px">
          <a-button style="margin-right: 8px" @click="handleAddBrandCancel">取消</a-button>
          <a-button type="primary" html-type="submit">提交</a-button>
        </div>
      </a-form>
    </a-modal>

    <!-- 编辑品牌弹框 -->
    <a-modal
      v-model:open="editBrandModalVisible"
      title="编辑品牌"
      width="600px"
      :footer="null"
      @cancel="handleEditBrandCancel"
    >
      <a-form
        :model="editBrandForm"
        name="editBrandForm"
        autocomplete="off"
        :rules="editBrandFormRules"
        @finish="handleEditBrandSubmit"
      >
        <!-- 品牌名称 -->
        <a-form-item name="brandName" :rules="editBrandFormRules.brandName">
          <a-input v-model:value="editBrandForm.brandName" placeholder="请输入品牌名称">
            <template #prefix>
              <FileOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input>
        </a-form-item>

        <div style="text-align: right; margin-top: 16px">
          <a-button style="margin-right: 8px" @click="handleEditBrandCancel">取消</a-button>
          <a-button type="primary" html-type="submit">提交</a-button>
        </div>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import {
  deleteBrandUsingPost,
  listBrandByPageUsingPost,
  enableBrandUsingPost,
  disableBrandUsingPost,
  addBrandUsingPost,
  updateBrandUsingPost,
} from '@/api/brandController'
import { message } from 'ant-design-vue'
import {
  PlusOutlined,
  CloseOutlined,
  ReloadOutlined,
  SearchOutlined,
  FileOutlined,
} from '@ant-design/icons-vue'
import dayjs from 'dayjs'
import { UserStatusEnum, getUserStatusColor } from '@/enums/status.enum'

const columns = [
  {
    title: '品牌名称',
    dataIndex: 'brandName',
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
const dataList = ref<API.BrandVO[]>([])
const total = ref(0)

// 搜索条件
const searchParams = reactive<API.BrandQueryRequest>({
  current: 1,
  pageSize: 10,
})

// 刷新 loading 状态
const refreshLoading = ref(false)

// 刷新图标
const refreshIcon = ref<any>(null)

// 新增品牌弹框相关
const addBrandModalVisible = ref(false)
// 编辑品牌弹框相关
const editBrandModalVisible = ref(false)

// 新增品牌表单
const addBrandForm = reactive<API.BrandAddRequest>({
  brandName: '',
  status: 1,
})

// 编辑品牌表单
const editBrandForm = reactive<API.BrandUpdateRequest>({
  id: undefined,
  brandName: '',
  status: 1,
})

// 表单验证规则
const brandNameRules = [{ required: true, message: '请输入品牌名称' }]
const addBrandFormRules = reactive({
  brandName: brandNameRules,
})
const editBrandFormRules = reactive({
  brandName: brandNameRules,
})

const clearSearchField = (field: keyof API.BrandQueryRequest) => {
  searchParams[field] = undefined
}

const handleResetSearch = () => {
  searchParams.brandName = undefined
  searchParams.status = undefined
  searchParams.current = 1
  fetchData()
}

// 获取数据
const fetchData = async () => {
  const res = await listBrandByPageUsingPost({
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
  const res = await deleteBrandUsingPost({ id })
  if (res.data.code === 0) {
    message.success('删除成功')
    // 刷新数据
    fetchData()
  } else {
    message.error('删除失败')
  }
}

// 启用品牌
const doEnable = async (id: number) => {
  if (!id) {
    return
  }
  const res = await enableBrandUsingPost(id)
  if (res.data.code === 0) {
    message.success('品牌已启用')
    // 刷新数据
    fetchData()
  } else {
    message.error('操作失败')
  }
}

// 禁用品牌
const doDisable = async (id: number) => {
  if (!id) {
    return
  }
  const res = await disableBrandUsingPost(id)
  if (res.data.code === 0) {
    message.success('品牌已禁用')
    // 刷新数据
    fetchData()
  } else {
    message.error('操作失败')
  }
}

// 新增品牌相关方法
const handleAddBrand = () => {
  addBrandModalVisible.value = true
}

const handleAddBrandCancel = () => {
  addBrandModalVisible.value = false
  // 重置表单
  addBrandForm.brandName = ''
  addBrandForm.status = 1
}

const handleEdit = async (record: API.BrandVO) => {
  editBrandModalVisible.value = true
  editBrandForm.id = record.id
  editBrandForm.brandName = record.brandName
  editBrandForm.status = record.status
}

const handleEditBrandCancel = () => {
  editBrandModalVisible.value = false
  // 重置表单
  editBrandForm.id = undefined
  editBrandForm.brandName = ''
  editBrandForm.status = 1
}

const handleEditBrandSubmit = async (values: any) => {
  const res = await updateBrandUsingPost({
    id: editBrandForm.id,
    brandName: editBrandForm.brandName,
    status: editBrandForm.status,
  })
  if (res.data.code === 0 && res.data.data) {
    message.success('品牌信息更新成功')
    editBrandModalVisible.value = false
    // 刷新数据
    fetchData()
  } else {
    message.error('更新失败，' + res.data.message)
  }
}

const handleAddBrandSubmit = async (values: any) => {
  const res = await addBrandUsingPost({
    brandName: addBrandForm.brandName,
    status: addBrandForm.status,
  })
  if (res.data.code === 0 && res.data.data) {
    message.success('品牌添加成功')
    addBrandModalVisible.value = false
    // 重置表单
    addBrandForm.brandName = ''
    addBrandForm.status = 1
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
#brandManagePage {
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
