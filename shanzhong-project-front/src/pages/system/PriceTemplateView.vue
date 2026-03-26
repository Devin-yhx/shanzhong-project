<template>
  <div id="priceTemplateView">
    <a-card :bordered="false" style="margin-bottom: 8px">
      <div style="padding-top: 8px; padding-bottom: 8px">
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
            <a-form-item label="月份">
              <a-month-picker
                v-model:value="searchParams.applyMonth"
                value-format="YYYY-MM"
                placeholder="选择月份"
                format="YYYY-MM"
                input-readonly
              />
            </a-form-item>
            <a-form-item label="模板ID">
              <a-input v-model:value="searchParams.id" placeholder="输入模板ID" allow-clear>
                <template #prefix>
                  <SearchOutlined style="color: #999" />
                </template>
              </a-input>
            </a-form-item>
            <a-form-item label="模板名称">
              <a-input
                v-model:value="searchParams.templateName"
                placeholder="输入模板名称"
                allow-clear
              >
                <template #prefix>
                  <SearchOutlined style="color: #999" />
                </template>
              </a-input>
            </a-form-item>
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
          </a-form>
        </div>
      </div>
    </a-card>

    <div
      style="
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16px;
      "
    >
      <a-button type="primary" @click="showAddModal">
        <template #icon>
          <PlusOutlined />
        </template>
        新增模板
      </a-button>
      <a-button type="default" @click="handleRefresh" :loading="refreshLoading">
        <template #icon>
          <ReloadOutlined />
        </template>
        刷新
      </a-button>
    </div>

    <div style="margin-top: 16px"></div>

    <a-table
      row-key="id"
      :columns="columns"
      :data-source="dataList"
      :pagination="pagination"
      @change="doTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.dataIndex === 'createTime'">
          {{ dayjs(record.createTime).format('YYYY-MM-DD HH:mm:ss') }}
        </template>
        <template v-else-if="column.dataIndex === 'updateTime'">
          {{ dayjs(record.updateTime).format('YYYY-MM-DD HH:mm:ss') }}
        </template>
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="primary" @click="doEdit(record)">编辑</a-button>
            <a-button type="primary" danger @click="doDelete(record.id)">删除</a-button>
            <a-button type="primary" @click="showDetailDrawer(record)">配置价格表</a-button>
          </a-space>
        </template>
      </template>
    </a-table>

    <a-modal
      v-model:open="modalVisible"
      :title="modalTitle"
      @ok="handleModalOk"
      @cancel="handleModalCancel"
    >
      <a-form :model="formData" layout="vertical">
        <a-form-item label="模板名称" required>
          <a-input v-model:value="formData.templateName" placeholder="请输入模板名称" />
        </a-form-item>
        <a-form-item label="月份" required>
          <a-month-picker
            v-model:value="formData.applyMonth"
            placeholder="请选择月份"
            format="YYYY-MM"
            input-readonly
          />
        </a-form-item>
        <a-form-item label="备注">
          <a-textarea v-model:value="formData.remark" placeholder="请输入备注" :rows="3" />
        </a-form-item>
      </a-form>
    </a-modal>

    <a-drawer
      v-model:open="detailDrawerVisible"
      title="价格表配置"
      placement="right"
      size="large"
      :width="1200"
      @close="fetchData"
    >
      <template #extra>
        <a-button type="primary" @click="showProductSelectModal(currentTemplate)"
          >添加商品</a-button
        >
      </template>

      <div style="margin-bottom: 20px">
        <h3>正在编辑《{{ currentTemplate?.templateName }}》</h3>
      </div>

      <a-table
        row-key="productId"
        :columns="detailColumns"
        :data-source="detailDataList"
        :pagination="false"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.dataIndex === 'settlementPrice'">
            <div style="text-align: center">
              <a-input-number
                v-model:value="record.settlementPrice"
                :min="0"
                :precision="2"
                style="width: 100%"
                placeholder="请输入价格"
              />
            </div>
          </template>
          <template v-else-if="column.key === 'operation'">
            <a-button type="link" danger @click="removeProduct(record.productId!)">删除</a-button>
          </template>
        </template>
      </a-table>

      <div style="margin-top: 20px; text-align: right">
        <a-button type="primary" @click="saveBatchDetails" :loading="saving">保存</a-button>
      </div>
    </a-drawer>

    <a-modal v-model:open="productSelectModalVisible" title="选择商品" width="800px" :footer="null">
      <div style="margin-bottom: 16px">
        <div style="display: flex; align-items: center; gap: 12px; flex-wrap: wrap">
          <a-form layout="inline" :model="productSearchParams" @finish="handleProductSearch">
            <a-form-item label="品牌名称">
              <a-input
                v-model:value="productSearchParams.brandName"
                placeholder="输入品牌名称"
                allow-clear
                style="width: 180px"
              >
                <template #prefix>
                  <SearchOutlined style="color: #999" />
                </template>
              </a-input>
            </a-form-item>
            <a-form-item label="型号名称">
              <a-input
                v-model:value="productSearchParams.modelName"
                placeholder="输入型号名称"
                allow-clear
                style="width: 180px"
              >
                <template #prefix>
                  <SearchOutlined style="color: #999" />
                </template>
              </a-input>
            </a-form-item>
            <a-form-item>
              <div style="display: flex; align-items: center; gap: 8px">
                <a-button type="primary" html-type="submit">
                  <template #icon>
                    <SearchOutlined />
                  </template>
                  查询
                </a-button>
                <a-button @click="handleProductSearchReset">
                  <template #icon>
                    <ReloadOutlined />
                  </template>
                  重置
                </a-button>
              </div>
            </a-form-item>
          </a-form>
        </div>
      </div>

      <a-table
        :columns="productColumns"
        :data-source="productList"
        :row-selection="rowSelection"
        :pagination="productPagination"
        @change="handleProductTableChange"
        rowKey="id"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.dataIndex === 'status'">
            <a-tag :color="record.status === 1 ? 'green' : 'red'">
              {{ record.status === 1 ? '启用' : '禁用' }}
            </a-tag>
          </template>
        </template>
      </a-table>

      <div style="text-align: right; margin-top: 20px">
        <a-button style="margin-right: 8px" @click="handleProductSelectCancel">取消</a-button>
        <a-button type="primary" @click="handleProductSelectOk">确定</a-button>
      </div>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import {
  listPriceTemplateByPageUsingGet,
  addPriceTemplateUsingPost,
  updatePriceTemplateUsingPut,
  deletePriceTemplateUsingDelete,
} from '@/api/priceTemplateController'
import {
  listPriceTemplateDetailUsingGet,
  saveBatchDetailUsingPost,
  removeDetailUsingDelete,
} from '@/api/priceTemplateDetailController'
import { listProductByPageUsingPost } from '@/api/productController'
import { message } from 'ant-design-vue'
import { PlusOutlined, ReloadOutlined, SearchOutlined } from '@ant-design/icons-vue'
import dayjs from 'dayjs'
import 'dayjs/locale/zh-cn'
dayjs.locale('zh-cn')

// 主表格列定义
const columns = [
  {
    title: '模板ID',
    dataIndex: 'id',
    width: 80,
  },
  {
    title: '模板名称',
    dataIndex: 'templateName',
    width: 150,
  },
  {
    title: '月份',
    dataIndex: 'applyMonth',
    width: 100,
  },
  {
    title: '商品数量',
    dataIndex: 'productCount',
    width: 150,
  },
  {
    title: '网点数量',
    dataIndex: 'outletCount',
    width: 150,
  },
  {
    title: '备注',
    dataIndex: 'remark',
    width: 100,
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
    width: 170,
  },
  {
    title: '更新时间',
    dataIndex: 'updateTime',
    width: 170,
  },
  {
    title: '操作',
    key: 'action',
    width: 220,
    fixed: 'right',
  },
]

// 明细表格列定义 - 4 列等宽
const detailColumns = [
  {
    title: '品牌',
    dataIndex: 'brandName',
    width: '25%',
  },
  {
    title: '型号',
    dataIndex: 'modelName',
    width: '25%',
  },
  {
    title: '价格',
    dataIndex: 'settlementPrice',
    width: '25%',
  },
  {
    title: '操作',
    key: 'operation',
    width: '25%',
  },
]

// 商品选择表格列定义
const productColumns = [
  {
    title: '品牌名称',
    dataIndex: 'brandName',
  },
  {
    title: '型号名称',
    dataIndex: 'modelName',
  },
]

// 数据
const dataList = ref<API.PriceTemplateVO[]>([])
const total = ref(0)

// 搜索条件
const searchParams = reactive<API.listPriceTemplateByPageUsingGETParams>({
  current: 1,
  pageSize: 10,
  id: undefined,
  templateName: undefined,
  applyMonth: undefined,
})

// 商品选择搜索条件 - 使用 ProductQueryRequest 类型
const productSearchParams = reactive<API.ProductQueryRequest>({
  brandName: undefined,
  modelName: undefined,
  status: 1,
  current: 1,
  pageSize: 10,
})

// 刷新 loading 状态
const refreshLoading = ref(false)

// 【修改点 5】：删除了这行，因为它是无效的空组件引用
// const refreshIcon = ref<any>(null)

// 表单数据
const formData = reactive({
  id: undefined as number | undefined,
  templateName: '',
  applyMonth: undefined as any, // 可能是 dayjs 对象或 undefined
  remark: '',
})

const modalVisible = ref(false)
const modalTitle = ref('新增模板')

// 明细相关
const detailDrawerVisible = ref(false)
const currentTemplate = ref<API.PriceTemplateVO | null>(null)
const detailDataList = ref<API.PriceTemplateDetailVO[]>([])
const saving = ref(false)

// 商品选择相关
const productSelectModalVisible = ref(false)
const productList = ref<API.ProductVO[]>([])
const selectedProductIds = ref<number[]>([])
const productPagination = reactive({
  current: 1,
  pageSize: 10,
  total: 0,
})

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

// 商品选择行选择配置 - 使用 preserveSelectedRowKeys 防止跨页面选择丢失
const rowSelection = computed(() => {
  return {
    selectedRowKeys: selectedProductIds.value,
    preserveSelectedRowKeys: true,
    onChange: (selectedRowKeys: number[]) => {
      selectedProductIds.value = selectedRowKeys
    },
  }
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

// 重置搜索
const handleResetSearch = () => {
  searchParams.id = undefined
  searchParams.templateName = undefined
  searchParams.applyMonth = undefined
  searchParams.current = 1
  fetchData()
}

// 获取模板数据
const fetchData = async () => {
  const res = await listPriceTemplateByPageUsingGet(searchParams)
  if (res.data.code === 0 && res.data.data) {
    dataList.value = res.data.data.records ?? []
    total.value = Number(res.data.data.total) ?? 0
  } else {
    message.error('获取数据失败：' + res.data.message)
  }
}

// 获取模板明细数据
const fetchDetailData = async (templateId: number) => {
  const res = await listPriceTemplateDetailUsingGet({ templateId })
  if (res.data.code === 0 && res.data.data) {
    detailDataList.value = res.data.data
  } else {
    message.error('获取明细数据失败：' + res.data.message)
  }
}

// 获取商品数据
const fetchProductData = async () => {
  const res = await listProductByPageUsingPost({
    ...productSearchParams,
  })
  if (res.data.code === 0 && res.data.data) {
    productList.value = res.data.data.records ?? []
    productPagination.total = Number(res.data.data.total) ?? 0
  } else {
    message.error('获取商品数据失败：' + res.data.message)
  }
}

// 表格变化处理
const doTableChange = (page: any) => {
  searchParams.current = page.current
  searchParams.pageSize = page.pageSize
  fetchData()
}

// 搜索
const doSearch = () => {
  searchParams.current = 1
  fetchData()
}

// 显示新增模态框
const showAddModal = () => {
  formData.id = undefined
  formData.templateName = ''
  formData.applyMonth = undefined
  formData.remark = ''
  modalTitle.value = '新增模板'
  modalVisible.value = true
}

// 编辑
const doEdit = (record: API.PriceTemplateVO) => {
  formData.id = record.id
  formData.templateName = record.templateName || ''
  formData.applyMonth = record.applyMonth ? dayjs(record.applyMonth) : undefined
  formData.remark = record.remark || ''
  modalTitle.value = '编辑模板'
  modalVisible.value = true
}

// 处理模态框确认
const handleModalOk = async () => {
  if (!formData.templateName.trim()) {
    message.error('请输入模板名称')
    return
  }

  // 将 dayjs 对象转换为字符串格式 "YYYY-MM"
  const applyMonthValue = formData.applyMonth ? formData.applyMonth.format('YYYY-MM') : undefined

  try {
    if (formData.id) {
      // 更新
      const res = await updatePriceTemplateUsingPut({
        id: formData.id,
        templateName: formData.templateName,
        applyMonth: applyMonthValue,
        remark: formData.remark,
      })
      if (res.data.code === 0) {
        message.success('更新成功')
        modalVisible.value = false
        fetchData()
      } else {
        message.error('更新失败：' + res.data.message)
      }
    } else {
      // 新增
      const res = await addPriceTemplateUsingPost({
        templateName: formData.templateName,
        applyMonth: applyMonthValue,
        remark: formData.remark,
      })
      if (res.data.code === 0) {
        message.success('新增成功')
        modalVisible.value = false
        fetchData()
      } else {
        message.error('新增失败：' + res.data.message)
      }
    }
  } catch (error) {
    message.error('操作失败')
  }
}

// 处理模态框取消
const handleModalCancel = () => {
  modalVisible.value = false
}

// 删除
const doDelete = async (id: number) => {
  if (!id) return

  try {
    const res = await deletePriceTemplateUsingDelete({ id })
    if (res.data.code === 0) {
      message.success('删除成功')
      fetchData()
    } else {
      message.error('删除失败：' + res.data.message)
    }
  } catch (error) {
    message.error('删除失败')
  }
}

// 显示明细抽屉
const showDetailDrawer = (record: API.PriceTemplateVO) => {
  currentTemplate.value = record
  detailDrawerVisible.value = true
  fetchDetailData(record.id!)
}

// 显示商品选择模态框
const showProductSelectModal = async (record?: API.PriceTemplateVO | null) => {
  // 如果传入了 record，更新 currentTemplate
  if (record) {
    currentTemplate.value = record
  }
  // 确保 currentTemplate 有值
  if (!currentTemplate.value) {
    message.warning('请先选择模板')
    return
  }
  productSelectModalVisible.value = true
  selectedProductIds.value = []
  if (productList.value.length === 0) {
    await fetchProductData()
  }
}

// 处理商品选择确认
const handleProductSelectOk = async () => {
  if (selectedProductIds.value.length === 0) {
    message.warning('请选择至少一个商品')
    return
  }

  // 添加选中的商品到明细列表
  const selectedProducts = productList.value.filter((product) =>
    selectedProductIds.value.includes(product.id!),
  )

  // 过滤掉已经存在的商品
  const existingProductIds = detailDataList.value.map((item) => item.productId)
  const newProducts = selectedProducts.filter(
    (product) => !existingProductIds.includes(product.id!),
  )

  // 添加到明细列表
  newProducts.forEach((product) => {
    detailDataList.value.push({
      productId: product.id!,
      brandName: product.brandName,
      modelName: product.modelName,
      settlementPrice: 0,
      templateId: currentTemplate.value?.id,
    } as API.PriceTemplateDetailVO)
  })

  productSelectModalVisible.value = false
  message.success(`成功添加 ${newProducts.length} 个商品`)
}

// 处理商品选择取消
const handleProductSelectCancel = () => {
  productSelectModalVisible.value = false
}

// 处理商品表格变化
const handleProductTableChange = (page: any) => {
  productPagination.current = page.current
  productPagination.pageSize = page.pageSize
}

// 商品搜索
const handleProductSearch = () => {
  productPagination.current = 1
  fetchProductData()
}

// 商品搜索重置
const handleProductSearchReset = () => {
  productSearchParams.brandName = undefined
  productSearchParams.modelName = undefined
  productPagination.current = 1
  fetchProductData()
}

// 移除商品
const removeProduct = async (productId: number) => {
  if (!currentTemplate.value?.id) return

  try {
    const res = await removeDetailUsingDelete({
      templateId: currentTemplate.value.id,
      productId,
    })
    if (res.data.code === 0) {
      message.success('移除成功')
      // 从本地列表中移除
      detailDataList.value = detailDataList.value.filter((item) => item.productId !== productId)
    } else {
      message.error('移除失败：' + res.data.message)
    }
  } catch (error) {
    message.error('移除失败')
  }
}

// 批量保存明细
const saveBatchDetails = async () => {
  if (!currentTemplate.value?.id) {
    message.error('请先选择模板')
    return
  }

  saving.value = true
  try {
    const productPriceList = detailDataList.value.map((item) => ({
      productId: item.productId!,
      settlementPrice: item.settlementPrice || 0,
    }))

    const res = await saveBatchDetailUsingPost({
      templateId: currentTemplate.value.id,
      productPriceList,
    })

    if (res.data.code === 0) {
      message.success('保存成功')
      detailDrawerVisible.value = false
      fetchData()
    } else {
      message.error('保存失败：' + res.data.message)
    }
  } catch (error) {
    message.error('保存失败')
  } finally {
    saving.value = false
  }
}

// 页面加载时请求一次
onMounted(() => {
  // 设置默认月份为当前月份
  searchParams.applyMonth = dayjs().format('YYYY-MM')
  fetchData()
})
</script>

<style scoped>
#priceTemplateView {
}

/* 调整ant-card-body的上下padding */
:deep(.ant-card-body) {
  padding: 8px 12px !important;
}

/* 表格样式优化 - 方案3：增加行高和内边距 */
:deep(.ant-table) {
  font-size: 14px;
}

:deep(.ant-table-cell) {
  padding: 16px 12px !important;
  line-height: 1.6;
}

:deep(.ant-table-thead > tr > th) {
  padding: 14px 12px !important;
}

/* 文字溢出省略 */
:deep(.ant-table-cell .ellipsis-text) {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 操作列按钮间距优化 */
:deep(.ant-space) {
  gap: 6px !important;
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
