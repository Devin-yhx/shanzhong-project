<template>
  <div id="reconciliationView">
    <div
      style="
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16px;
      "
    >
      <div style="flex: 1">
        <!-- 顶部筛选区 -->
        <a-form layout="inline" :model="searchParams" @finish="doSearch">
          <a-form-item label="账期月份">
            <a-month-picker
              v-model:value="searchParams.billMonth"
              placeholder="选择月份"
              format="YYYY-MM"
              value-format="YYYY-MM"
            />
          </a-form-item>

          <!-- 财务角色显示网点筛选 -->
          <a-form-item v-if="isFinanceRole" label="网点名称">
            <a-select
              v-model:value="searchParams.outletId"
              placeholder="选择网点"
              style="width: 200px"
              allow-clear
              show-search
              :filter-option="filterOutletOption"
            >
              <a-select-option v-for="outlet in outletList" :key="outlet.id" :value="outlet.id">
                {{ outlet.outletName }}
              </a-select-option>
            </a-select>
          </a-form-item>

          <a-form-item>
            <a-button type="primary" html-type="submit">查询</a-button>
          </a-form-item>
          <a-form-item>
            <a-button @click="resetSearch">重置</a-button>
          </a-form-item>
        </a-form>
      </div>
      <a-button
        type="default"
        @click="handleRefresh"
        :loading="refreshLoading"
        style="margin-left: 12px"
      >
        刷新
      </a-button>
    </div>

    <!-- 统计卡片 -->
    <a-row :gutter="16" style="margin-top: 20px">
      <a-col :span="8">
        <a-card>
          <template #title>总账单数</template>
          <div class="stat-value">{{ statistics.totalCount || 0 }}</div>
        </a-card>
      </a-col>
      <a-col :span="8">
        <a-card>
          <template #title>总金额</template>
          <div class="stat-value">¥{{ statistics.totalAmount?.toFixed(2) || '0.00' }}</div>
        </a-card>
      </a-col>
      <a-col :span="8">
        <a-card>
          <template #title>待处理单数</template>
          <div class="stat-value">{{ statistics.pendingCount || 0 }}</div>
        </a-card>
      </a-col>
    </a-row>

    <!-- 数据表格 -->
    <a-table
      :columns="columns"
      :data-source="statementList"
      :pagination="pagination"
      :loading="loading"
      @change="doTableChange"
    >
      <template #bodyCell="{ column, record }">
        <!-- 账期月份 -->
        <template v-if="column.dataIndex === 'billMonth'">
          {{ record.billMonth }}
        </template>

        <!-- 网点名称 -->
        <template v-else-if="column.dataIndex === 'outletName'">
          {{ record.outletName }}
        </template>

        <!-- 账单状态 -->
        <template v-else-if="column.dataIndex === 'statementStatus'">
          <a-tag :color="getStatusColor(record.statementStatus)">
            {{ record.statementStatusText }}
          </a-tag>
        </template>

        <!-- 总金额 -->
        <template v-else-if="column.dataIndex === 'totalAmount'">
          {{ record.totalAmount ? `¥${record.totalAmount.toFixed(2)}` : '-' }}
        </template>

        <!-- 创建时间 -->
        <template v-else-if="column.dataIndex === 'createTime'">
          {{ dayjs(record.createTime).format('YYYY-MM-DD HH:mm:ss') }}
        </template>

        <!-- 操作列 -->
        <template v-else-if="column.key === 'action'">
          <a-space>
            <template v-if="isFinanceRole && record.statementStatus === 'DRAFT'">
              <a-button type="link" size="small" @click="viewDetail(record)"> 查看明细 </a-button>
              <a-button type="primary" size="small" @click="financeSend(record.id || 0)">
                发送账单
              </a-button>
            </template>

            <template v-else-if="isFinanceRole && record.statementStatus === 'PENDING_OUTLET'">
              <a-button type="link" size="small" @click="viewDetail(record)"> 查看明细 </a-button>
              <a-button type="dashed" size="small" @click="financeWithdraw(record.id || 0)">
                撤回
              </a-button>
            </template>

            <template v-else-if="isFinanceRole && record.statementStatus === 'DISPUTED'">
              <a-tooltip :title="record.disputeReason || '无具体原因'">
                <a-button type="link" size="small" style="color: #ff4d4f"> 查看驳回原因 </a-button>
              </a-tooltip>
              <a-button type="link" size="small" @click="goToEditOrder(record)">
                前往订单改单
              </a-button>
            </template>

            <template v-else-if="isFinanceRole && record.statementStatus === 'COMPLETED'">
              <a-button type="link" size="small" @click="viewDetail(record)"> 查看明细 </a-button>
            </template>

            <template v-else-if="isOutletRole && record.statementStatus === 'PENDING_OUTLET'">
              <a-button type="primary" size="small" @click="viewDetailAndConfirm(record)">
                核对账单
              </a-button>
            </template>

            <template v-else-if="isOutletRole && record.statementStatus === 'DISPUTED'">
              <a-button type="link" size="small" @click="viewDetail(record)"> 查看明细 </a-button>
              <a-button type="link" size="small" disabled> 等待财务处理 </a-button>
            </template>

            <template v-else-if="isOutletRole && record.statementStatus === 'COMPLETED'">
              <a-button type="link" size="small" @click="viewDetail(record)"> 查看明细 </a-button>
            </template>
          </a-space>
        </template>
      </template>
    </a-table>

    <!-- 明细抽屉 -->
    <a-drawer
      v-model:open="detailDrawerVisible"
      :width="1000"
      placement="right"
      title="账单明细"
      @close="handleDetailDrawerClose"
    >
      <template #footer>
        <a-button @click="handleDetailDrawerClose">关闭</a-button>
      </template>

      <a-table :columns="detailColumns" :data-source="detailList" :pagination="false" size="middle">
        <template #bodyCell="{ column, record }">
          <template v-if="column.dataIndex === 'brandName'">
            {{ record.brandName }}
          </template>
          <template v-else-if="column.dataIndex === 'modelName'">
            {{ record.modelName }}
          </template>
          <template v-else-if="column.dataIndex === 'quantity'">
            {{ record.quantity }}
          </template>
          <template v-else-if="column.dataIndex === 'settlementPrice'">
            ¥{{ record.settlementPrice?.toFixed(2) }}
          </template>
          <template v-else-if="column.dataIndex === 'subTotal'">
            ¥{{ record.subTotal?.toFixed(2) }}
          </template>
        </template>
      </a-table>

      <!-- 明细统计 -->
      <div style="margin-top: 20px; padding: 16px; background: #fafafa; border-radius: 4px">
        <a-space direction="vertical" style="width: 100%">
          <div style="display: flex; justify-content: space-between">
            <span>商品总数：</span>
            <strong>{{ detailTotalQuantity || 0 }}</strong>
          </div>
          <div style="display: flex; justify-content: space-between">
            <span>总金额：</span>
            <strong style="color: #ff4d4f; font-size: 18px">
              ¥{{ detailTotalAmount?.toFixed(2) }}
            </strong>
          </div>
        </a-space>
      </div>
    </a-drawer>

    <!-- 网点确认/驳回弹窗 -->
    <a-modal
      v-model:open="confirmModalVisible"
      :title="confirmModalTitle"
      :width="800"
      @ok="handleConfirmModalOk"
      @cancel="handleConfirmModalCancel"
    >
      <a-alert
        v-if="currentStatement"
        :message="`账单编号：${currentStatement.statementNo || '无'}`"
        type="info"
        style="margin-bottom: 20px"
      />

      <a-table
        :columns="detailColumns"
        :data-source="detailList"
        :pagination="false"
        size="middle"
        style="margin-bottom: 20px"
      >
        <template #bodyCell="{ column, record }">
          <template v-if="column.dataIndex === 'brandName'">
            {{ record.brandName }}
          </template>
          <template v-else-if="column.dataIndex === 'modelName'">
            {{ record.modelName }}
          </template>
          <template v-else-if="column.dataIndex === 'quantity'">
            {{ record.quantity }}
          </template>
          <template v-else-if="column.dataIndex === 'settlementPrice'">
            ¥{{ record.settlementPrice?.toFixed(2) }}
          </template>
          <template v-else-if="column.dataIndex === 'subTotal'">
            ¥{{ record.subTotal?.toFixed(2) }}
          </template>
        </template>
      </a-table>

      <div style="margin-bottom: 20px">
        <a-alert
          message="账单合计"
          :description="`总金额：¥${currentStatement?.totalAmount?.toFixed(2) || '0.00'}`"
          type="success"
          style="margin-bottom: 20px"
        />

        <a-form layout="vertical">
          <a-form-item label="确认结果">
            <a-radio-group v-model:value="confirmResult">
              <a-radio value="AGREE">同意账单</a-radio>
              <a-radio value="DISAGREE">发起异议</a-radio>
            </a-radio-group>
          </a-form-item>

          <a-form-item v-if="confirmResult === 'DISAGREE'" label="异议原因" required>
            <a-textarea v-model:value="disputeReason" :rows="4" placeholder="请输入异议原因..." />
          </a-form-item>
        </a-form>
      </div>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import {
  getStatementPageUsingPost,
  getStatementDetailListUsingGet,
  financeSendUsingPut,
  financeWithdrawUsingPut,
  outletConfirmUsingPut,
  outletDisputeUsingPut,
} from '@/api/statementController'
import { listAllOutletsUsingPost } from '@/api/outletController'
import { message } from 'ant-design-vue'
import dayjs from 'dayjs'
import { useLoginUserStore } from '@/stores/useLoginUserStore'

// 路由跳转
import { useRouter } from 'vue-router'

const router = useRouter()

// 获取登录用户信息
const loginUserStore = useLoginUserStore()
const loginUser = computed(() => loginUserStore.loginUser)

// 判断是否是财务或管理员角色 (兼容大小写)
const isFinanceRole = computed(() => {
  if (!loginUser.value?.userRole) return false
  const role = loginUser.value.userRole.toLowerCase()
  return role === 'finance' || role === 'admin'
})

// 判断是否是网点角色 (兼容大小写)
const isOutletRole = computed(() => {
  if (!loginUser.value?.userRole) return false
  const role = loginUser.value.userRole.toLowerCase()
  return role === 'outlet'
})

// 搜索参数
const searchParams = reactive<API.StatementQueryRequest>({
  current: 1,
  pageSize: 10,
  billMonth: dayjs().format('YYYY-MM'),
  outletId: undefined,
})

// 数据
const statementList = ref<API.StatementVO[]>([])
const total = ref(0)
const loading = ref(false)

// 刷新 loading 状态
const refreshLoading = ref(false)

// 统计数据
const statistics = reactive({
  totalCount: 0,
  totalAmount: 0 as number | null,
  pendingCount: 0,
})

// 网点列表
const outletList = ref<API.OutletVO[]>([])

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

// 明细抽屉相关
const detailDrawerVisible = ref(false)
const currentStatement = ref<API.StatementVO | null>(null)
const detailList = ref<API.StatementDetailVO[]>([])
const detailTotalQuantity = ref(0)
const detailTotalAmount = ref(0)

// 网点确认弹窗
const confirmModalVisible = ref(false)
const confirmModalTitle = ref('核对账单')
const confirmResult = ref<'AGREE' | 'DISAGREE'>('AGREE')
const disputeReason = ref('')

// 表格列定义
const columns = [
  {
    title: '账期月份',
    dataIndex: 'billMonth',
    width: 120,
  },
  {
    title: '网点名称',
    dataIndex: 'outletName',
  },
  {
    title: '账单状态',
    dataIndex: 'statementStatus',
    width: 120,
  },
  {
    title: '账单金额',
    dataIndex: 'totalAmount',
    width: 120,
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
    width: 180,
  },
  {
    title: '操作',
    key: 'action',
    width: 200,
  },
]

// 明细表格列定义
const detailColumns = [
  {
    title: '品牌',
    dataIndex: 'brandName',
    width: 100,
  },
  {
    title: '型号',
    dataIndex: 'modelName',
    width: 120,
  },
  {
    title: '数量',
    dataIndex: 'quantity',
    width: 80,
  },
  {
    title: '结算单价',
    dataIndex: 'settlementPrice',
    width: 100,
  },
  {
    title: '小计',
    dataIndex: 'subTotal',
    width: 100,
  },
]

// 刷新数据
const handleRefresh = async () => {
  refreshLoading.value = true
  try {
    await fetchStatementData()
    message.success('刷新成功')
  } catch (error) {
    message.error('刷新失败')
  } finally {
    refreshLoading.value = false
  }
}

// 获取账单数据
const fetchStatementData = async () => {
  loading.value = true
  try {
    const res = await getStatementPageUsingPost(searchParams)
    if (res.data.code === 0 && res.data.data) {
      statementList.value = res.data.data.records ?? []
      total.value = res.data.data.total ?? 0

      // 计算统计信息
      statistics.totalCount = total.value
      statistics.totalAmount = statementList.value.reduce((sum, item) => {
        return sum + (item.totalAmount || 0)
      }, 0)
      statistics.pendingCount = statementList.value.filter(
        (item) => item.statementStatus === 'DRAFT' || item.statementStatus === 'PENDING_OUTLET',
      ).length
    } else {
      message.error('获取数据失败：' + (res.data.message || '未知错误'))
    }
  } catch (error) {
    message.error('获取数据失败')
  } finally {
    loading.value = false
  }
}

// 获取网点列表
const fetchOutletList = async () => {
  const res = await listAllOutletsUsingPost({})
  if (res.data.code === 0 && res.data.data) {
    outletList.value = res.data.data
  }
}

// 表格变化处理
const doTableChange = (page: any) => {
  searchParams.current = page.current
  searchParams.pageSize = page.pageSize
  fetchStatementData()
}

// 搜索
const doSearch = () => {
  searchParams.current = 1
  fetchStatementData()
}

// 重置搜索
const resetSearch = () => {
  searchParams.current = 1
  searchParams.outletId = undefined
  searchParams.billMonth = dayjs().format('YYYY-MM')
  fetchStatementData()
}

// 过滤网点选项
const filterOutletOption = (input: string, option: any) => {
  return option.children.toLowerCase().indexOf(input.toLowerCase()) >= 0
}

// 获取状态颜色
const getStatusColor = (status: string) => {
  switch (status) {
    case 'DRAFT':
      return 'gold'
    case 'PENDING_OUTLET':
      return 'blue'
    case 'DISPUTED':
      return 'red'
    case 'COMPLETED':
      return 'green'
    default:
      return 'gray'
  }
}

// 查看明细
const viewDetail = async (record: API.StatementVO) => {
  if (!record.id) {
    message.warning('无效的账单ID')
    return
  }
  currentStatement.value = record
  detailList.value = []

  try {
    const res = await getStatementDetailListUsingGet({ statementId: record.id })
    if (res.data.code === 0 && res.data.data) {
      detailList.value = res.data.data
      // 计算明细统计
      detailTotalQuantity.value = detailList.value.reduce((sum, item) => {
        return sum + (item.quantity || 0)
      }, 0)
      detailTotalAmount.value = detailList.value.reduce((sum, item) => {
        return sum + (item.subTotal || 0)
      }, 0)
    }

    detailDrawerVisible.value = true
  } catch (error) {
    message.error('获取明细失败')
  }
}

// 关闭明细抽屉
const handleDetailDrawerClose = () => {
  detailDrawerVisible.value = false
  currentStatement.value = null
  detailList.value = []
}

// 财务发送账单
const financeSend = async (statementId?: number) => {
  if (!statementId) {
    message.warning('无效的账单ID')
    return
  }
  try {
    const res = await financeSendUsingPut({ statementId })
    if (res.data.code === 0 && res.data.data) {
      message.success('发送成功')
      fetchStatementData()
    } else {
      message.error('发送失败：' + (res.data.message || '未知错误'))
    }
  } catch (error) {
    message.error('发送失败')
  }
}

// 财务撤回账单
const financeWithdraw = async (statementId?: number) => {
  if (!statementId) {
    message.warning('无效的账单ID')
    return
  }
  try {
    // 【核心修复】：把 financeSendUsingPut 换成 financeWithdrawUsingPut
    const res = await financeWithdrawUsingPut({ statementId })
    if (res.data.code === 0 && res.data.data) {
      message.success('撤回成功')
      fetchStatementData()
    } else {
      message.error('撤回失败：' + (res.data.message || '未知错误'))
    }
  } catch (error) {
    message.error('撤回失败')
  }
}

// 网点核对账单（弹窗）
const viewDetailAndConfirm = (record: API.StatementVO) => {
  viewDetail(record)
  confirmModalVisible.value = true
  confirmResult.value = 'AGREE'
  disputeReason.value = ''
}

// 处理确认弹窗确认
const handleConfirmModalOk = async () => {
  if (!currentStatement.value || !currentStatement.value.id) return

  if (confirmResult.value === 'AGREE') {
    // 同意账单
    try {
      const res = await outletConfirmUsingPut({
        statementId: currentStatement.value.id,
      })
      if (res.data.code === 0 && res.data.data) {
        message.success('确认成功')
        confirmModalVisible.value = false
        fetchStatementData()
      } else {
        message.error('确认失败：' + (res.data.message || '未知错误'))
      }
    } catch (error) {
      message.error('确认失败')
    }
  } else {
    // 发起异议
    if (!disputeReason.value.trim()) {
      message.warning('请输入异议原因')
      return
    }

    try {
      const res = await outletDisputeUsingPut({
        statementId: currentStatement.value.id,
        disputeReason: disputeReason.value.trim(),
      })
      if (res.data.code === 0 && res.data.data) {
        message.success('异议已提交')
        confirmModalVisible.value = false
        fetchStatementData()
      } else {
        message.error('提交失败：' + (res.data.message || '未知错误'))
      }
    } catch (error) {
      message.error('提交失败')
    }
  }
}

// 处理确认弹窗取消
const handleConfirmModalCancel = () => {
  confirmModalVisible.value = false
}

// 前往订单改单
const goToEditOrder = (record: API.StatementVO) => {
  router.push({
    path: '/system/orderManage',
    query: {
      billMonth: record.billMonth,
      outletId: record.outletId,
    },
  })
}

// 页面加载时获取数据
onMounted(() => {
  fetchStatementData()
  if (isFinanceRole.value) {
    fetchOutletList()
  }
})
</script>

<style scoped>
#reconciliationView {
  padding: 20px;
}

/* 统计卡片样式 */
.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

/* 网点确认弹窗样式 */
.confirm-modal-content {
  max-height: 500px;
  overflow-y: auto;
}
</style>
