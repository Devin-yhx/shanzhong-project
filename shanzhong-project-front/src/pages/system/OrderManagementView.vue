<template>
  <div id="orderManagementView">
    <a-card :bordered="false" style="margin-bottom: 8px">
      <div style="padding-top: 8px; padding-bottom: 8px">
        <div style="display: flex; align-items: flex-start; gap: 12px; flex-wrap: wrap">
          <a-form layout="inline" :model="searchParams" @finish="doSearch" style="flex: 1">
            <a-form-item label="平台订单号">
              <a-input
                v-model:value="searchParams.orderNo"
                placeholder="请输入平台订单号"
                allow-clear
              />
            </a-form-item>
            <a-form-item label="订单来源">
              <a-select
                v-model:value="searchParams.sourceId"
                placeholder="选择订单来源"
                allow-clear
              >
                <a-select-option
                  v-for="source in orderSourceList"
                  :key="source.id"
                  :value="source.id"
                >
                  {{ source.sourceName }}
                </a-select-option>
              </a-select>
            </a-form-item>
            <a-form-item label="品牌">
              <a-select
                v-model:value="searchBrandId"
                placeholder="选择品牌"
                allow-clear
                @change="handleSearchBrandChange"
              >
                <a-select-option v-for="brand in brandList" :key="brand.id" :value="brand.id">
                  {{ brand.brandName }}
                </a-select-option>
              </a-select>
            </a-form-item>
            <a-form-item label="网点">
              <a-select v-model:value="searchParams.outletId" placeholder="选择网点" allow-clear>
                <a-select-option v-for="outlet in outletList" :key="outlet.id" :value="outlet.id">
                  {{ outlet.outletName }}
                </a-select-option>
              </a-select>
            </a-form-item>
            <a-form-item label="商品型号">
              <a-input
                v-model:value="searchParams.modelName"
                placeholder="请输入商品型号"
                allow-clear
              />
            </a-form-item>
            <a-form-item label="导入批次号">
              <a-input
                v-model:value="searchParams.importBatchNo"
                placeholder="请输入导入批次号"
                allow-clear
              />
            </a-form-item>
            <a-form-item label="联系人">
              <a-input
                v-model:value="searchParams.contactPerson"
                placeholder="请输入联系人"
                allow-clear
              />
            </a-form-item>
            <a-form-item label="月份">
              <a-month-picker
                v-model:value="searchParams.applyMonth"
                value-format="YYYY-MM"
                placeholder="选择月份"
                format="YYYY-MM"
                input-readonly
              />
            </a-form-item>
            <a-form-item label="匹配状态">
              <a-select
                v-model:value="searchParams.matchStatus"
                placeholder="选择匹配状态"
                allow-clear
              >
                <a-select-option :value="MatchStatusEnum.UNMATCHED">未匹配</a-select-option>
                <a-select-option :value="MatchStatusEnum.MATCHED">已匹配</a-select-option>
                <a-select-option :value="MatchStatusEnum.LOCKED">已锁定</a-select-option>
              </a-select>
            </a-form-item>
            <a-form-item label="对账状态">
              <a-select
                v-model:value="searchParams.reconcileStatus"
                placeholder="选择对账状态"
                allow-clear
              >
                <a-select-option :value="ReconcileStatusEnum.UNCHECKED">未核对</a-select-option>
                <a-select-option :value="ReconcileStatusEnum.CONFIRMED">已核对无误</a-select-option>
                <a-select-option :value="ReconcileStatusEnum.DISPUTED">异常/有差异</a-select-option>
              </a-select>
            </a-form-item>
            <a-form-item>
              <a-space>
                <a-button type="primary" html-type="submit">
                  <template #icon>
                    <SearchOutlined />
                  </template>
                  查询
                </a-button>
                <a-button @click="resetSearch">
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

    <div
      style="
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16px;
      "
    >
      <div>
        <a-space>
          <a-button type="primary" @click="downloadTemplate">
            <template #icon>
              <DownloadOutlined />
            </template>
            下载导入模板
          </a-button>
          <a-button type="primary" @click="showImportModal">
            <template #icon>
              <UploadOutlined />
            </template>
            批量导入
          </a-button>
          <a-button type="primary" @click="showAddModal">
            <template #icon>
              <PlusOutlined />
            </template>
            手动追加订单
          </a-button>
          <a-button type="default" @click="showOrderSourceModal">
            <template #icon>
              <SettingOutlined />
            </template>
            配置订单来源
          </a-button>
          <a-button type="primary" @click="handleBatchMatch" :loading="matchLoading" ghost>
            <template #icon>
              <CalculatorOutlined />
            </template>
            批量计价
          </a-button>
          <a-button
            type="primary"
            danger
            ghost
            @click="handleBatchWithdraw"
            :loading="withdrawLoading"
            :disabled="selectedRowKeys.length === 0"
          >
            <template #icon>
              <UndoOutlined />
            </template>
            撤回计价
          </a-button>
        </a-space>
      </div>
      <a-button type="default" @click="handleRefresh" :loading="refreshLoading">
        <template #icon>
          <ReloadOutlined />
        </template>
        刷新
      </a-button>
    </div>

    <!-- 数据表格区 -->
    <a-table
      rowKey="id"
      :columns="columns"
      :data-source="dataList"
      :pagination="pagination"
      :row-selection="rowSelection"
      @change="doTableChange"
      :expandable="expandableConfig"
      :expanded-row-keys="expandedRowKeys"
      @expanded-rows-change="handleExpandedChange"
    >
      <template #bodyCell="{ column, record }">
        <!-- 匹配状态标签 -->
        <template v-if="column.dataIndex === 'matchStatus'">
          <a-tag :color="getMatchStatusColor(record.matchStatus)">
            {{ getMatchStatusText(record.matchStatus) }}
          </a-tag>
        </template>
        <!-- 对账状态标签 -->
        <template v-else-if="column.dataIndex === 'reconcileStatus'">
          <a-tag :color="getReconcileStatusColor(record.reconcileStatus)">
            {{ getReconcileStatusText(record.reconcileStatus) }}
          </a-tag>
        </template>
        <!-- 金额格式化 -->
        <template v-else-if="column.dataIndex === 'totalAmount'">
          {{ record.totalAmount ? `¥${record.totalAmount.toFixed(2)}` : '-' }}
        </template>
        <!-- 操作列 -->
        <template v-else-if="column.key === 'action'">
          <a-space>
            <a-button type="primary" @click="doEdit(record)">编辑</a-button>
            <a-button type="primary" danger @click="doDelete(record.id)">删除</a-button>
          </a-space>
        </template>
      </template>
      <template #expandedRowRender="{ record }">
        <a-table
          rowKey="id"
          size="middle"
          :pagination="false"
          :columns="expandedColumns"
          :data-source="[record]"
          :show-header="true"
        />
      </template>
    </a-table>

    <!-- 批量导入模态框 -->
    <a-modal
      v-model:open="importModalVisible"
      title="批量导入订单"
      @ok="handleImportOk"
      @cancel="handleImportCancel"
    >
      <a-upload-dragger
        v-model:file-list="fileList"
        name="file"
        :multiple="false"
        :before-upload="beforeUpload"
        accept=".xlsx,.xls"
        :max-count="1"
      >
        <p class="ant-upload-drag-icon">
          <inbox-outlined></inbox-outlined>
        </p>
        <p class="ant-upload-text">点击或拖拽文件到此区域上传</p>
        <p class="ant-upload-hint">支持 Excel 文件 (.xlsx, .xls)</p>
      </a-upload-dragger>
      <div v-if="importResult" style="margin-top: 20px">
        <a-alert
          :message="`导入完成：成功 ${importResult.successCount} 条，失败 ${importResult.failCount} 条`"
          :type="importResult.failCount === 0 ? 'success' : 'warning'"
          show-icon
        />
        <div
          v-if="importResult.errorList && importResult.errorList.length > 0"
          style="margin-top: 10px"
        >
          <h4>错误详情：</h4>
          <a-list size="small" :data-source="importResult.errorList">
            <template #renderItem="{ item }">
              <a-list-item> 第{{ item.rowNumber }}行: {{ item.errorMessage }} </a-list-item>
            </template>
          </a-list>
        </div>
      </div>
    </a-modal>

    <!-- 新增/编辑订单模态框 -->
    <a-modal
      v-model:open="editModalVisible"
      :title="modalTitle"
      width="720px"
      @ok="handleEditModalOk"
      @cancel="handleEditModalCancel"
    >
      <a-form :model="formData" layout="vertical">
        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="平台订单号" required>
              <a-input v-model:value="formData.orderNo" placeholder="请输入平台订单号" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="订单来源" required>
              <a-select
                v-model:value="formData.sourceId"
                placeholder="选择订单来源"
                style="width: 100%"
                :options="orderSourceOptions"
              />
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="网点" required>
              <a-select
                v-model:value="formData.outletId"
                placeholder="选择网点"
                style="width: 100%"
                @change="handleOutletChange"
              >
                <a-select-option v-for="outlet in outletList" :key="outlet.id" :value="outlet.id">
                  {{ outlet.outletName }}
                </a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="申请月份" required>
              <a-month-picker
                v-model:value="formData.applyMonth"
                placeholder="选择申请月份"
                style="width: 100%"
                value-format="YYYY-MM"
              />
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="品牌" required>
              <a-select
                v-model:value="formData.brandId"
                placeholder="请选择品牌"
                style="width: 100%"
                @change="handleBrandChange"
              >
                <a-select-option v-for="brand in brandList" :key="brand.id" :value="brand.id">
                  {{ brand.brandName }}
                </a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="商品型号" required>
              <a-select
                v-model:value="selectedProductId"
                placeholder="请选择商品型号"
                style="width: 100%"
                show-search
                :options="productModelOptions"
                @change="handleProductModelChange"
              >
                <template #option="{ label, value, productId, modelName }">
                  <div style="display: flex; justify-content: space-between">
                    <span>{{ modelName }}</span>
                  </div>
                </template>
              </a-select>
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="安装时间" required>
              <a-date-picker
                v-model:value="formData.installTime"
                placeholder="请选择安装时间"
                style="width: 100%"
                show-time
                value-format="YYYY-MM-DD HH:mm:ss"
                :default-value="dayjs()"
              />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="数量" required>
              <a-input-number
                v-model:value="formData.quantity"
                placeholder="请输入数量"
                style="width: 100%"
                :min="1"
              />
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="联系人">
              <a-input v-model:value="formData.contactPerson" placeholder="请输入联系人" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="联系电话">
              <a-input v-model:value="formData.contactPhone" placeholder="请输入联系电话" />
            </a-form-item>
          </a-col>
        </a-row>

        <a-row :gutter="16">
          <a-col :span="12">
            <a-form-item label="联系地址">
              <a-textarea
                v-model:value="formData.contactAddress"
                placeholder="请输入联系地址"
                :rows="2"
              />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="对接财务">
              <a-select
                v-model:value="formData.financeId"
                placeholder="请选择对接财务"
                style="width: 100%"
                allow-clear
              >
                <a-select-option v-for="user in financeUserList" :key="user.id" :value="user.id">
                  {{ user.userName }}
                </a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>
    </a-modal>

    <!-- 订单来源管理模态框 -->
    <a-modal
      v-model:open="orderSourceModalVisible"
      title="配置订单来源"
      width="600px"
      @ok="orderSourceModalVisible = false"
      @cancel="orderSourceModalVisible = false"
    >
      <div style="margin-bottom: 16px">
        <a-button type="primary" @click="showAddOrderSourceForm">
          <template #icon>
            <PlusOutlined />
          </template>
          新增来源
        </a-button>
      </div>

      <a-table
        :columns="orderSourceColumns"
        :data-source="orderSourceList"
        :pagination="false"
        size="middle"
      >
        <template #bodyCell="{ column, record }">
          <!-- 状态标签 -->
          <template v-if="column.dataIndex === 'status'">
            <a-tag :color="record.status === 1 ? 'green' : 'red'">
              {{ record.statusText }}
            </a-tag>
          </template>
          <!-- 操作列 -->
          <template v-else-if="column.key === 'action'">
            <a-space>
              <a-button type="link" size="small" @click="showEditOrderSourceForm(record)">
                编辑
              </a-button>
              <a-button type="link" size="small" danger @click="deleteOrderSource(record.id)">
                删除
              </a-button>
              <a-button type="link" size="small" @click="toggleOrderSourceStatus(record)">
                <template #icon>
                  <PlayCircleOutlined v-if="record.status === 0" />
                  <PauseCircleOutlined v-else />
                </template>
                {{ record.status === 1 ? '禁用' : '启用' }}
              </a-button>
            </a-space>
          </template>
        </template>
      </a-table>

      <!-- 新增/编辑来源表单模态框 -->
      <a-modal
        v-model:open="orderSourceFormVisible"
        :title="editSourceId ? '编辑来源平台' : '新增来源平台'"
        @ok="handleOrderSourceOk"
        @cancel="handleOrderSourceOk"
      >
        <a-form :model="orderSourceFormData" layout="vertical">
          <a-form-item :label="editSourceId ? '编辑来源平台名称' : '新增来源平台名称'" required>
            <a-input
              v-model:value="orderSourceFormData.sourceName"
              placeholder="请输入来源平台名称"
              style="width: 100%"
            />
          </a-form-item>
        </a-form>
      </a-modal>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import {
  InboxOutlined,
  SearchOutlined,
  ReloadOutlined,
  DownloadOutlined,
  UploadOutlined,
  PlusOutlined,
  EditOutlined,
  DeleteOutlined,
  PlayCircleOutlined,
  PauseCircleOutlined,
  SettingOutlined,
  CalculatorOutlined,
  UndoOutlined,
} from '@ant-design/icons-vue'
import {
  getOrderPageUsingPost,
  addOrderUsingPost,
  updateOrderUsingPost,
  deleteOrderUsingPost,
  importOrdersUsingPost,
  executeMatchUsingPost,
  withdrawMatchUsingPost,
} from '@/api/orderController'
import { listBrandByPageUsingPost } from '@/api/brandController'
import {
  addOrderSourceUsingPost,
  deleteOrderSourceUsingPost,
  getOrderSourceListUsingPost,
  updateOrderSourceUsingPost,
} from '@/api/orderSourceController'
import {
  MatchStatusEnum,
  ReconcileStatusEnum,
  getMatchStatusColor,
  getMatchStatusText,
  getReconcileStatusColor,
  getReconcileStatusText,
} from '@/enums/orderStatus.enum'
import { listAllOutletsUsingPost } from '@/api/outletController'
import { listOnlineProductsUsingPost, listProductByPageUsingPost } from '@/api/productController'
import { listUserVoByPageUsingPost } from '@/api/userController'
import { message, Modal } from 'ant-design-vue'
import dayjs from 'dayjs'
import type { UploadProps } from 'ant-design-vue'

// 表格列 definition - 第一行（主表格行）
const columns = [
  {
    title: '平台订单号',
    dataIndex: 'orderNo',
    width: 130,
  },
  {
    title: '订单来源',
    dataIndex: 'sourceName',
    width: 120,
  },
  {
    title: '月份',
    dataIndex: 'applyMonth',
    width: 100,
  },
  {
    title: '品牌',
    dataIndex: 'brandName',
    width: 120,
  },
  {
    title: '网点名称',
    dataIndex: 'outletName',
    width: 150,
  },
  {
    title: '商品型号',
    dataIndex: 'modelName',
    width: 180,
  },
  {
    title: '数量',
    dataIndex: 'quantity',
    width: 80,
  },
  {
    title: '金额',
    dataIndex: 'totalAmount',
    width: 100,
  },
  {
    title: '匹配状态',
    dataIndex: 'matchStatus',
    width: 100,
  },
  {
    title: '对账状态',
    dataIndex: 'reconcileStatus',
    width: 100,
  },
  {
    title: '对接财务',
    dataIndex: 'financeName',
    width: 100,
  },
  {
    title: '操作',
    key: 'action',
    width: 120,
    fixed: 'right',
  },
]

// 展开行配置
const expandableConfig = {
  expandRowByClick: true,
}

// 展开行 keys
const expandedRowKeys = ref<number[]>([])

// 处理展开行变化
const handleExpandedChange = (expandedKeys: number[]) => {
  expandedRowKeys.value = expandedKeys
}

// 展开行列定义
const expandedColumns = [
  {
    title: '导入批次号',
    dataIndex: 'importBatchNo',
    width: 130, // 与平台订单号列宽度一致
  },
  {
    title: '联系人',
    dataIndex: 'contactPerson',
    width: 100,
  },
  {
    title: '联系电话',
    dataIndex: 'contactPhone',
    width: 120,
  },
  {
    title: '联系地址',
    dataIndex: 'contactAddress',
    width: 200,
  },
  {
    title: '安装时间',
    dataIndex: 'installTime',
    width: 150,
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
    width: 150,
  },
]

// 数据
const dataList = ref<API.OrderVO[]>([])
const total = ref(0)

// 搜索条件
const searchParams = reactive<API.OrderQueryRequest>({
  current: 1,
  pageSize: 10,
  orderNo: undefined,
  sourceId: undefined,
  brandName: undefined,
  outletId: undefined,
  modelName: undefined,
  importBatchNo: undefined,
  contactPerson: undefined,
  applyMonth: dayjs().format('YYYY-MM'),
  reconcileStatus: undefined,
  matchStatus: undefined,
})

// 刷新 loading 状态
const refreshLoading = ref(false)

// 网店列表
const outletList = ref<API.OutletVO[]>([])

// 财务用户列表
const financeUserList = ref<API.UserVO[]>([])

// 品牌列表
const brandList = ref<API.BrandVO[]>([])

// 商品列表
const productList = ref<API.ProductVO[]>([])

// 商品型号下拉框选项
const productModelOptions = ref<
  { label: string; value: number; productId?: number; modelName?: string }[]
>([])

// 商品型号 ID
const selectedProductId = ref<number | undefined>(undefined)

// 搜索中的品牌 ID
const searchBrandId = ref<number | undefined>(undefined)

// 处理商品型号选择变化
const handleProductModelChange = (value: number) => {
  const selectedOption = productModelOptions.value.find((item) => item.value === value)
  if (selectedOption) {
    formData.productId = value
    formData.modelName = selectedOption.modelName ?? ''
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

// 用于按钮的 loading 状态
const matchLoading = ref(false)
const withdrawLoading = ref(false)
// 保存选中的完整行数据，用于提交前的防呆校验
const selectedRowsData = ref<API.OrderVO[]>([])
// 行选择配置
const selectedRowKeys = ref<number[]>([])
const rowSelection = computed(() => {
  return {
    selectedRowKeys: selectedRowKeys.value,
    onChange: (keys: number[], selectedRows: API.OrderVO[]) => {
      selectedRowKeys.value = keys
      selectedRowsData.value = selectedRows // 同步保存完整的行数据
    },
    getCheckboxProps: (record: API.OrderVO) => ({
      // 【核心改动】：只有彻底对账完成被 LOCKED (已锁定) 的订单才禁用勾选
      // 允许 UNMATCHED (新单) 和 MATCHED (需要重新重算的旧单) 被勾选
      disabled: record.matchStatus === MatchStatusEnum.LOCKED,
    }),
  }
})

// 刷新数据
const handleRefresh = async () => {
  refreshLoading.value = true
  try {
    await fetchData()
    await fetchOutletData()
    await fetchProductData()
    message.success('刷新成功')
  } catch (error) {
    message.error('刷新失败')
  } finally {
    refreshLoading.value = false
  }
}

// 导入相关
const importModalVisible = ref(false)
const fileList = ref<any[]>([])
const importResult = ref<API.OrderImportResultDTO | null>(null)

// 订单来源列表（用于表单）
const orderSourceListForForm = ref<API.OrderSourceVO[]>([])

// 订单来源选项
const orderSourceOptions = computed(() => {
  return orderSourceListForForm.value
    .filter((item) => item.status === 1) // 只返回启用状态的订单来源
    .map((item) => ({
      label: item.sourceName,
      value: item.id,
    }))
})

// 编辑相关
const editModalVisible = ref(false)
const modalTitle = ref('新增订单')
// 使用 any 类型以支持 OrderAddRequest 中未定义的属性
const formData = reactive<any>({
  orderNo: '',
  brandId: undefined,
  brandName: '',
  outletId: undefined,
  outletName: '',
  modelName: '',
  productId: undefined,
  quantity: 1,
  financeId: undefined,
  sourceId: undefined,
  sourceName: '',
  applyMonth: undefined,
  installTime: undefined,
  contactPerson: '',
  contactPhone: '',
  contactAddress: '',
})
const editId = ref<number | undefined>(undefined)

// 订单来源管理表格列定义
const orderSourceColumns = [
  {
    title: '来源名称',
    dataIndex: 'sourceName',
  },
  {
    title: '状态',
    dataIndex: 'status',
    width: 80,
  },
  {
    title: '操作',
    key: 'action',
    width: 200,
  },
]

// 订单来源管理相关
const orderSourceList = ref<API.OrderSourceVO[]>([])
const orderSourceModalVisible = ref(false)
const orderSourceFormVisible = ref(false)
const orderSourceFormData = reactive<{
  id?: number
  sourceName?: string
  status?: number
}>({
  id: undefined,
  sourceName: '',
  status: 1,
})
const editSourceId = ref<number | undefined>(undefined)

// 获取订单数据
const fetchData = async () => {
  const res = await getOrderPageUsingPost(searchParams)
  if (res.data.code === 0 && res.data.data) {
    dataList.value = res.data.data.records ?? []
    total.value = res.data.data.total ?? 0
  } else {
    message.error('获取数据失败：' + res.data.message)
  }
}

// 获取网点数据
const fetchOutletData = async () => {
  const res = await listAllOutletsUsingPost({})
  if (res.data.code === 0 && res.data.data) {
    outletList.value = res.data.data
  } else {
    message.error('获取网点数据失败：' + res.data.message)
  }
}

// 获取财务用户数据
const fetchFinanceUserData = async () => {
  const res = await listUserVoByPageUsingPost({
    current: 1,
    pageSize: 100,
    userRole: 'finance',
  })
  if (res.data.code === 0 && res.data.data) {
    financeUserList.value = res.data.data.records ?? []
  } else {
    message.error('获取财务人员数据失败：' + res.data.message)
  }
}

// 获取品牌数据
const fetchBrandData = async () => {
  const res = await listBrandByPageUsingPost({ current: 1, pageSize: 100 })
  if (res.data.code === 0 && res.data.data) {
    brandList.value = res.data.data.records ?? []
  } else {
    message.error('获取品牌数据失败：' + res.data.message)
  }
}

// 获取商品数据
const fetchProductData = async () => {
  const res = await listOnlineProductsUsingPost()
  if (res.data.code === 0 && res.data.data) {
    productList.value = res.data.data
  } else {
    message.error('获取商品数据失败：' + res.data.message)
  }
}

// 根据品牌 ID 获取商品型号
const fetchProductModelData = async (brandId?: number) => {
  if (!brandId) {
    productModelOptions.value = []
    return
  }
  const res = await listProductByPageUsingPost({
    current: 1,
    pageSize: 100,
    brandId,
  })
  if (res.data.code === 0 && res.data.data) {
    const records = res.data.data.records ?? []
    productModelOptions.value = records
      .filter((item) => item.modelName)
      .map((item) => ({
        label: item.modelName ?? '',
        value: item.id ?? 0,
        productId: item.id,
        modelName: item.modelName,
      }))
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

// 处理搜索中的品牌变化
const handleSearchBrandChange = (value: number | undefined) => {
  if (value) {
    searchParams.brandName = brandList.value.find((b) => b.id === value)?.brandName
  } else {
    searchParams.brandName = undefined
  }
}

// 重置搜索
const resetSearch = () => {
  searchParams.current = 1
  searchParams.orderNo = undefined
  searchParams.sourceId = undefined
  searchParams.brandName = undefined
  searchParams.outletId = undefined
  searchParams.modelName = undefined
  searchParams.importBatchNo = undefined
  searchParams.contactPerson = undefined
  searchParams.applyMonth = dayjs().format('YYYY-MM')
  searchParams.reconcileStatus = undefined
  searchBrandId.value = undefined
  fetchData()
}

// 下载导入模板
const downloadTemplate = () => {
  message.info('模板下载功能待实现')
}

// 显示导入模态框
const showImportModal = () => {
  importModalVisible.value = true
  fileList.value = []
  importResult.value = null
}

// 上传前处理
const beforeUpload: UploadProps['beforeUpload'] = (file) => {
  const isExcel =
    file.type === 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' ||
    file.type === 'application/vnd.ms-excel'
  if (!isExcel) {
    message.error('只能上传 Excel 文件!')
    return false
  }
  return false
}

// 处理导入确认
const handleImportOk = async () => {
  if (fileList.value.length === 0) {
    message.warning('请选择要上传的文件')
    return
  }

  const file = fileList.value[0]
  const reader = new FileReader()

  reader.onload = async (e) => {
    try {
      const base64 = (e.target?.result as string).split(',')[1]
      const res = await importOrdersUsingPost({
        fileBase64: base64,
        fileName: file.name,
      })

      if (res.data.code === 0 && res.data.data) {
        importResult.value = res.data.data
        message.success('导入完成')
        fetchData()
      } else {
        message.error('导入失败：' + res.data.message)
      }
    } catch (error) {
      message.error('导入失败')
    }
  }

  reader.readAsDataURL(file.originFileObj)
}

// 处理导入取消
const handleImportCancel = () => {
  importModalVisible.value = false
  fileList.value = []
  importResult.value = null
}

// 处理网点选择变化
const handleOutletChange = (value: number) => {
  const outlet = outletList.value.find((item) => item.id === value)
  if (outlet) {
    formData.outletName = outlet.outletName || ''
  }
}

// 处理品牌选择变化
const handleBrandChange = (value: number) => {
  const brand = brandList.value.find((item) => item.id === value)
  if (brand) {
    formData.brandName = brand.brandName || ''
  }
  // 获取该品牌下的商品型号
  fetchProductModelData(value)
}

// 获取订单来源数据用于表单
const fetchOrderSourceDataForForm = async () => {
  const res = await getOrderSourceListUsingPost({})
  if (res.data.code === 0 && res.data.data) {
    orderSourceListForForm.value = res.data.data
  } else {
    message.error('获取订单来源数据失败：' + res.data.message)
  }
}

// 显示新增模态框
const showAddModal = async () => {
  formData.orderNo = ''
  formData.brandId = undefined
  formData.brandName = ''
  formData.outletId = undefined
  formData.outletName = ''
  formData.modelName = ''
  formData.productId = undefined
  formData.quantity = 1
  formData.financeId = undefined
  formData.sourceId = undefined
  formData.sourceName = ''
  formData.applyMonth = dayjs().format('YYYY-MM')
  formData.installTime = dayjs().format('YYYY-MM-DD HH:mm:ss')
  formData.contactPerson = ''
  formData.contactPhone = ''
  formData.contactAddress = ''
  selectedProductId.value = undefined
  editId.value = undefined
  modalTitle.value = '新增订单'
  editModalVisible.value = true
  // 获取订单来源列表
  await fetchOrderSourceDataForForm()
  // 获取财务用户列表
  await fetchFinanceUserData()
}

// 编辑订单
const doEdit = async (record: API.OrderVO) => {
  editId.value = record.id
  formData.orderNo = record.orderNo || ''
  formData.outletId = record.outletId
  formData.outletName = record.outletName || ''
  formData.modelName = record.modelName || ''
  formData.productId = record.productId
  formData.quantity = record.quantity || 1
  formData.financeId = record.financeId
  formData.sourceId = record.sourceId
  formData.sourceName = record.sourceName || ''
  formData.applyMonth = record.applyMonth
  formData.installTime = record.installTime
  formData.contactPerson = record.contactPerson || ''
  formData.contactPhone = record.contactPhone || ''
  formData.contactAddress = record.contactAddress || ''
  selectedProductId.value = record.productId
  modalTitle.value = '编辑订单'
  editModalVisible.value = true
  // 获取订单来源列表
  await fetchOrderSourceDataForForm()
  // 获取财务用户列表
  await fetchFinanceUserData()
}

// 处理编辑模态框确认
const handleEditModalOk = async () => {
  if (!formData.orderNo) {
    message.error('请输入平台订单号')
    return
  }
  if (!formData.outletId) {
    message.error('请选择网点')
    return
  }
  if (!formData.modelName) {
    message.error('请输入商品型号')
    return
  }
  if (!formData.applyMonth) {
    message.error('请选择申请月份')
    return
  }
  if (!formData.sourceId) {
    message.error('请选择订单来源')
    return
  }

  try {
    if (editId.value) {
      const res = await updateOrderUsingPost({
        id: editId.value,
        orderNo: formData.orderNo,
        outletId: formData.outletId,
        outletName: formData.outletName,
        modelName: formData.modelName,
        sourceId: formData.sourceId,
        sourceName: formData.sourceName,
        applyMonth: formData.applyMonth,
        installTime: formData.installTime,
        quantity: formData.quantity,
        financeId: formData.financeId,
        contactPerson: formData.contactPerson,
        contactPhone: formData.contactPhone,
        contactAddress: formData.contactAddress,
      })
      if (res.data.code === 0) {
        message.success('更新成功')
        editModalVisible.value = false
        fetchData()
      } else {
        message.error('更新失败：' + res.data.message)
      }
    } else {
      // 只发送 OrderAddRequest 中定义的属性
      const addData: API.OrderAddRequest = {
        orderNo: formData.orderNo,
        brandName: formData.brandName,
        outletId: formData.outletId,
        outletName: formData.outletName,
        modelName: formData.modelName,
        productId: formData.productId,
        quantity: formData.quantity,
        financeId: formData.financeId,
        sourceId: formData.sourceId,
        sourceName: formData.sourceName,
        applyMonth: formData.applyMonth,
        installTime: formData.installTime,
        contactPerson: formData.contactPerson,
        contactPhone: formData.contactPhone,
        contactAddress: formData.contactAddress,
      }
      const res = await addOrderUsingPost(addData)
      if (res.data.code === 0) {
        message.success('新增成功')
        editModalVisible.value = false
        fetchData()
      } else {
        message.error('新增失败：' + res.data.message)
      }
    }
  } catch (error) {
    message.error('操作失败')
  }
}

// 处理编辑模态框取消
const handleEditModalCancel = () => {
  editModalVisible.value = false
  editId.value = undefined
}

// 删除订单
const doDelete = async (id: number) => {
  if (!id) return

  try {
    const res = await deleteOrderUsingPost({ id })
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

// 执行匹配（批量计价）
const handleBatchMatch = () => {
  if (selectedRowKeys.value.length === 0) {
    message.warning('请先勾选需要计价的订单')
    return
  }

  // 1. 前端兜底校验：确保没有混入已锁定的死账
  const hasLocked = selectedRowsData.value.some((row) => row.matchStatus === MatchStatusEnum.LOCKED)
  if (hasLocked) {
    message.warning('包含已锁定的订单，无法重新计价，请取消勾选！')
    return
  }

  // 2. 弹窗二次确认
  Modal.confirm({
    title: '确认执行计价匹配?',
    content: `即将对选中的 ${selectedRowKeys.value.length} 条订单执行系统计价。如果包含已匹配的订单，系统将按最新价格模板【重新计算并刷新账单】。`,
    okText: '确认执行',
    cancelText: '取消',
    onOk: async () => {
      matchLoading.value = true
      try {
        const res = await executeMatchUsingPost({
          orderIds: selectedRowKeys.value,
          billMonth: searchParams.applyMonth,
        })

        if (res.data.code === 0) {
          message.success(`成功执行了 ${selectedRowKeys.value.length} 条订单的计价匹配！`)
          // 成功后清空勾选状态，避免财务重复点击
          selectedRowKeys.value = []
          selectedRowsData.value = []
          // 刷新表格最新状态
          fetchData()
        } else {
          message.error('匹配执行失败：' + res.data.message)
        }
      } catch (error) {
        message.error('匹配请求发生异常，请检查网络或联系管理员')
      } finally {
        matchLoading.value = false
      }
    },
  })
}

// 执行撤回计价
const handleBatchWithdraw = () => {
  if (selectedRowKeys.value.length === 0) {
    message.warning('请先勾选需要撤回的订单')
    return
  }

  // 1. 前端严格校验：只能撤回 "已匹配(MATCHED)" 的订单
  // 如果勾选了 "未匹配(UNMATCHED)" 或者 "已锁定(LOCKED)" 的，全部拦截
  const hasInvalid = selectedRowsData.value.some(
    (row) => row.matchStatus !== MatchStatusEnum.MATCHED,
  )

  if (hasInvalid) {
    message.warning('只能撤回状态为【已匹配】的订单，请检查勾选！')
    return
  }

  // 2. 弹窗二次确认
  Modal.confirm({
    title: '确认撤回计价?',
    content: `即将把选中的 ${selectedRowKeys.value.length} 条订单从草稿对账单中剥离，并恢复为未匹配状态。金额将自动从账单中扣除。`,
    okText: '确认撤回',
    okType: 'danger', // 按钮标红警示
    cancelText: '取消',
    onOk: async () => {
      withdrawLoading.value = true
      try {
        // 调用撤回接口
        const res = await withdrawMatchUsingPost({
          orderIds: selectedRowKeys.value,
          billMonth: searchParams.applyMonth, // 传入当前筛选的月份作为辅助保障
        })

        if (res.data.code === 0) {
          message.success(`成功撤回了 ${selectedRowKeys.value.length} 条订单！`)
          // 成功后清空勾选状态
          selectedRowKeys.value = []
          selectedRowsData.value = []
          // 刷新表格最新状态
          fetchData()
        } else {
          message.error('撤回执行失败：' + res.data.message)
        }
      } catch (error) {
        message.error('撤回请求发生异常，请检查网络或联系管理员')
      } finally {
        withdrawLoading.value = false
      }
    },
  })
}

// 商品筛选选项
const filterProductOption = (input: string, option: any) => {
  return option.children.toLowerCase().indexOf(input.toLowerCase()) >= 0
}

// 订单来源管理相关函数
const showOrderSourceModal = async () => {
  orderSourceModalVisible.value = true
  await fetchOrderSourceData()
}

const fetchOrderSourceData = async () => {
  const res = await getOrderSourceListUsingPost({})
  if (res.data.code === 0 && res.data.data) {
    orderSourceList.value = res.data.data
  } else {
    message.error('获取订单来源数据失败：' + res.data.message)
  }
}

const showAddOrderSourceForm = () => {
  orderSourceFormData.id = undefined
  orderSourceFormData.sourceName = ''
  orderSourceFormData.status = 1
  orderSourceFormVisible.value = true
}

const showEditOrderSourceForm = (record: API.OrderSourceVO) => {
  editSourceId.value = record.id
  orderSourceFormData.id = record.id
  orderSourceFormData.sourceName = record.sourceName
  orderSourceFormData.status = record.status
  orderSourceFormVisible.value = true
}

const handleOrderSourceOk = async () => {
  if (!orderSourceFormData.sourceName) {
    message.error('请输入来源名称')
    return
  }

  try {
    if (orderSourceFormData.id) {
      // 更新
      const res = await updateOrderSourceUsingPost(
        orderSourceFormData as API.OrderSourceUpdateRequest,
      )
      if (res.data.code === 0) {
        message.success('更新成功')
        orderSourceFormVisible.value = false
        await fetchOrderSourceData()
      } else {
        message.error('更新失败：' + res.data.message)
      }
    } else {
      // 新增
      const res = await addOrderSourceUsingPost(orderSourceFormData as API.OrderSourceAddRequest)
      if (res.data.code === 0) {
        message.success('新增成功')
        orderSourceFormVisible.value = false
        await fetchOrderSourceData()
      } else {
        message.error('新增失败：' + res.data.message)
      }
    }
  } catch (error) {
    message.error('操作失败')
  }
}

const handleOrderSourceCancel = () => {
  orderSourceFormVisible.value = false
}

// 删除订单来源
const deleteOrderSource = async (id: number) => {
  if (!id) return

  try {
    const res = await deleteOrderSourceUsingPost({ id })
    if (res.data.code === 0) {
      message.success('删除成功')
      await fetchOrderSourceData()
    } else {
      message.error('删除失败：' + res.data.message)
    }
  } catch (error) {
    message.error('删除失败')
  }
}

const toggleOrderSourceStatus = async (record: API.OrderSourceVO) => {
  try {
    const newStatus = record.status === 1 ? 0 : 1
    const res = await updateOrderSourceUsingPost({
      id: record.id,
      sourceName: record.sourceName,
      status: newStatus,
    })
    if (res.data.code === 0) {
      message.success(newStatus === 1 ? '已启用' : '已禁用')
      await fetchOrderSourceData()
    } else {
      message.error('操作失败：' + res.data.message)
    }
  } catch (error) {
    message.error('操作失败')
  }
}

// 页面加载时请求数据
onMounted(() => {
  fetchData()
  fetchOutletData()
  fetchBrandData()
  fetchProductData()
  fetchOrderSourceData()
})
</script>

<style scoped>
#orderManagementView {
}

/* 调整ant-card-body的上下padding */
:deep(.ant-card-body) {
  padding: 2px 12px !important;
}

/* 搜索表单项间距优化 */
:deep(.ant-form-item) {
  margin-bottom: 12px !important;
  margin-right: 0 !important;
}

/* 表格样式优化 */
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

/* ================== 展开行样式优化 ================== */

/* 1. 展开行最外层背景设为纯白，彻底消除左侧奇怪的灰色块 */
:deep(.ant-table-expanded-row > .ant-table-cell) {
  background: #ffffff !important;
  /* 调整内边距：左侧留出 56px，让子表格和上方父表格的文字对齐 */
  padding: 16px 24px 16px 40px !important;
}

/* 2. 内部子表格容器：增加浅灰底色、边框和圆角，做成卡片质感 */
:deep(.ant-table-expanded-row .ant-table) {
  background: #fafafa;
  border-radius: 6px;
  border: 1px solid #f0f0f0;
  overflow: hidden;
}

/* 3. 内部表格表头：颜色融入卡片背景 */
:deep(.ant-table-expanded-row .ant-table-thead > tr > th) {
  background: #fafafa !important;
  padding: 12px 16px !important;
  color: #666; /* 字体稍微调浅一点，区分层级 */
}

/* 4. 内部表格数据行：白底，保持清爽 */
:deep(.ant-table-expanded-row .ant-table-tbody > tr > td) {
  background: #ffffff !important;
  padding: 12px 16px !important;
}

/* ================== 其他表格基础优化 ================== */

/* 操作列按钮间距优化 */
:deep(.ant-space) {
  gap: 6px !important;
}

/* 压缩展开图标区域 */
:deep(.ant-table-row-expand-icon-cell) {
  width: 32px !important;
}

:deep(.ant-table-row-expand-icon-cell .ant-table-row-expand-icon) {
  width: 16px !important;
  height: 16px !important;
}

/* 压缩勾选框列宽度 */
:deep(.ant-table-selection-column) {
  width: 32px !important;
  min-width: 32px !important;
}

:deep(.ant-table-selection-column .ant-checkbox-wrapper) {
  padding: 0 !important;
}

/* 压缩单元格内边距 */
:deep(.ant-table-cell) {
  padding: 10px 8px !important;
}

:deep(.ant-table-thead > tr > th) {
  padding: 10px 8px !important;
}
</style>
