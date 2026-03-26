<template>
  <div id="productManagePage">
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
                <template #prefix>
                  <SearchOutlined style="color: #999" />
                </template>
              </a-input>
            </a-form-item>
            <a-form-item label="型号名称">
              <a-input
                v-model:value="searchParams.modelName"
                placeholder="输入型号名称"
                allow-clear
              >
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
      <a-button type="primary" @click="handleAddProduct">
        <template #icon>
          <PlusOutlined />
        </template>
        新增商品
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
            <a-button type="primary" @click="doEdit(record)">编辑</a-button>
            <a-button
              v-if="record.status === UserStatusEnum.DISABLED"
              type="primary"
              @click="doOnline(record.id)"
              >启用</a-button
            >
            <a-button
              v-else-if="record.status === UserStatusEnum.ENABLED"
              class="ant-btn-gray"
              @click="doOffline(record.id)"
              >禁用</a-button
            >
            <a-button class="ant-btn-dangerous" @click="doDelete(record.id)">删除</a-button>
          </a-space>
        </template>
      </template>
    </a-table>

    <!-- 新增商品弹框 -->
    <a-modal
      v-model:open="addProductModalVisible"
      title="新增商品"
      width="600px"
      :footer="null"
      @cancel="handleAddProductCancel"
    >
      <a-form
        :model="addProductForm"
        name="addProductForm"
        autocomplete="off"
        :rules="addProductFormRules"
        @finish="handleAddProductSubmit"
      >
        <!-- 品牌 -->
        <a-form-item name="brandId" :rules="addProductFormRules.brandId">
          <a-select
            v-model:value="addProductForm.brandId"
            placeholder="请选择品牌"
            style="width: 100%"
            show-search
            :filter-option="false"
            :options="brandOptions"
          >
            <template #suffix>
              <SearchOutlined style="color: #999" />
            </template>
            <template #optionRender="{ data }">
              {{ data.label }}
            </template>
          </a-select>
        </a-form-item>

        <!-- 型号名称 -->
        <a-form-item name="modelName" :rules="addProductFormRules.modelName">
          <a-input v-model:value="addProductForm.modelName" placeholder="请输入型号名称">
            <template #prefix>
              <FileOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input>
        </a-form-item>

        <div style="text-align: right; margin-top: 16px">
          <a-button style="margin-right: 8px" @click="handleAddProductCancel">取消</a-button>
          <a-button type="primary" html-type="submit">提交</a-button>
        </div>
      </a-form>
    </a-modal>

    <!-- 编辑模态框 -->
    <a-modal
      v-model:open="editModalVisible"
      title="编辑商品"
      width="600px"
      :footer="null"
      @cancel="handleEditCancel"
    >
      <a-form
        :model="editForm"
        name="editForm"
        autocomplete="off"
        :rules="editFormRules"
        @finish="handleEditSubmit"
      >
        <!-- 品牌 -->
        <a-form-item name="brandId" :rules="editFormRules.brandId">
          <a-select
            v-model:value="editForm.brandId"
            placeholder="请选择品牌"
            style="width: 100%"
            show-search
            :filter-option="false"
            :options="brandOptions"
          >
            <template #suffix>
              <SearchOutlined style="color: #999" />
            </template>
            <template #optionRender="{ data }">
              {{ data.label }}
            </template>
          </a-select>
        </a-form-item>

        <!-- 型号名称 -->
        <a-form-item name="modelName" :rules="editFormRules.modelName">
          <a-input v-model:value="editForm.modelName" placeholder="请输入型号名称">
            <template #prefix>
              <FileOutlined style="color: rgba(0, 0, 0, 0.25)" />
            </template>
          </a-input>
        </a-form-item>

        <div style="text-align: right; margin-top: 16px">
          <a-button style="margin-right: 8px" @click="handleEditCancel">取消</a-button>
          <a-button type="primary" html-type="submit">提交</a-button>
        </div>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import {
  listProductByPageUsingPost,
  updateProductUsingPost,
  offlineProductUsingPost,
  onlineProductUsingPost,
  addProductUsingPost,
  deleteProductUsingPost,
} from '@/api/productController'
import { listBrandByPageUsingPost } from '@/api/brandController'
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
    title: '品牌',
    dataIndex: 'brandName',
  },
  {
    title: '型号',
    dataIndex: 'modelName',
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
const dataList = ref<API.ProductVO[]>([])
const total = ref(0)

// 搜索条件
const searchParams = reactive<API.ProductQueryRequest>({
  current: 1,
  pageSize: 10,
})

// 刷新 loading 状态
const refreshLoading = ref(false)

// 刷新图标
const refreshIcon = ref<any>(null)

// 品牌列表
const brandList = ref<API.BrandVO[]>([])
const brandOptions = computed(() => {
  return brandList.value.map((brand) => ({
    value: brand.id,
    label: brand.brandName,
  }))
})

// 新增商品弹框相关
const addProductModalVisible = ref(false)
// 编辑商品弹框相关
const editModalVisible = ref(false)

// 新增商品表单
const addProductForm = reactive<API.ProductAddRequest>({
  modelName: '',
  brandId: undefined,
})

// 加载品牌列表
const fetchBrandList = async () => {
  try {
    const res = await listBrandByPageUsingPost({
      current: 1,
      pageSize: 100,
      status: 1, // 只加载启用的品牌
    })
    if (res.data.data) {
      brandList.value = res.data.data.records ?? []
    }
  } catch (error) {
    console.error('获取品牌列表失败', error)
  }
}

// 过滤品牌选项
const filterBrandOption = (input: string, option: any) => {
  return (
    option.label.toLowerCase().includes(input.toLowerCase()) ||
    option.value.toString().includes(input)
  )
}

// 编辑表单
const editForm = reactive<API.ProductUpdateRequest>({
  id: undefined,
  modelName: '',
  brandId: undefined,
})

// 表单验证规则
const modelNameRules = [{ required: true, message: '请输入型号名称' }]
const brandIdRules = [{ required: true, message: '请选择品牌' }]
const addProductFormRules = reactive({
  modelName: modelNameRules,
  brandId: brandIdRules,
})
const editFormRules = reactive({
  modelName: modelNameRules,
  brandId: brandIdRules,
})

const clearSearchField = (field: keyof API.ProductQueryRequest) => {
  searchParams[field] = undefined
}

const handleResetSearch = () => {
  searchParams.brandName = undefined
  searchParams.modelName = undefined
  searchParams.status = undefined
  searchParams.current = 1
  fetchData()
}

// 获取数据
const fetchData = async () => {
  const res = await listProductByPageUsingPost({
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

// 新增商品相关方法
const handleAddProduct = () => {
  addProductModalVisible.value = true
}

const handleAddProductCancel = () => {
  addProductModalVisible.value = false
  // 重置表单
  addProductForm.modelName = ''
  addProductForm.brandId = undefined
}

const handleAddProductSubmit = async (values: any) => {
  const res = await addProductUsingPost({
    modelName: addProductForm.modelName,
    brandId: addProductForm.brandId,
  })
  if (res.data.code === 0 && res.data.data) {
    message.success('商品添加成功')
    addProductModalVisible.value = false
    // 重置表单
    addProductForm.modelName = ''
    addProductForm.brandId = undefined
    // 刷新数据
    fetchData()
  } else {
    message.error('添加失败，' + res.data.message)
  }
}

// 删除数据
const doDelete = async (id: number) => {
  if (!id) {
    return
  }
  const res = await deleteProductUsingPost({ id })
  if (res.data.code === 0) {
    message.success('删除成功')
    // 刷新数据
    fetchData()
  } else {
    message.error('删除失败')
  }
}

// 编辑数据
const doEdit = (record: API.ProductVO) => {
  editForm.id = record.id
  editForm.modelName = record.modelName || ''
  editForm.brandId = record.brandId
  editModalVisible.value = true
}

// 处理编辑确认
const handleEditSubmit = async (values: any) => {
  const res = await updateProductUsingPost({
    id: editForm.id,
    modelName: editForm.modelName,
    brandId: editForm.brandId,
  })
  if (res.data.code === 0 && res.data.data) {
    message.success('商品信息更新成功')
    editModalVisible.value = false
    // 刷新数据
    fetchData()
  } else {
    message.error('更新失败，' + res.data.message)
  }
}

// 处理编辑取消
const handleEditCancel = () => {
  editModalVisible.value = false
  // 重置表单
  editForm.id = undefined
  editForm.modelName = ''
  editForm.brandId = undefined
}

// 启用商品
const doOnline = async (id: number) => {
  if (!id) {
    return
  }
  const res = await onlineProductUsingPost({ id })
  if (res.data.code === 0) {
    message.success('启用成功')
    fetchData()
  } else {
    message.error('启用失败')
  }
}

// 禁用商品
const doOffline = async (id: number) => {
  if (!id) {
    return
  }
  const res = await offlineProductUsingPost({ id })
  if (res.data.code === 0) {
    message.success('禁用成功')
    fetchData()
  } else {
    message.error('禁用失败')
  }
}

// 页面加载时请求一次
onMounted(() => {
  fetchData()
  fetchBrandList()
})
</script>

<style scoped>
#productManagePage {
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
