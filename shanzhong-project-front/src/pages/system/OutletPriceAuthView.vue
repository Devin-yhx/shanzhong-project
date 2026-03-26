<template>
  <div id="outletPriceAuthView">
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
            <a-form-item label="月份">
              <a-month-picker
                v-model:value="searchParams.applyMonth"
                value-format="YYYY-MM"
                placeholder="选择月份"
                format="YYYY-MM"
                input-readonly
              />
            </a-form-item>
            <a-form-item label="网点名称">
              <a-input
                v-model:value="searchParams.outletName"
                placeholder="输入网点名称"
                allow-clear
              >
                <template #prefix>
                  <SearchOutlined style="color: #999" />
                </template>
              </a-input>
            </a-form-item>
            <a-form-item label="城市">
              <a-input v-model:value="searchParams.city" placeholder="输入城市" allow-clear>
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

    <!-- 操作按钮区域 -->
    <div
      style="
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16px;
      "
    >
      <a-button type="primary" @click="handleAdd">
        <template #icon>
          <PlusOutlined />
        </template>
        新增网点授权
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
      row-key="mappingId"
      :columns="columns"
      :data-source="dataList"
      :pagination="pagination"
      @change="doTableChange"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.dataIndex === 'currentTemplate'">
          <div v-if="record.templateName">
            <a-tag color="green">{{ record.templateName }}</a-tag>
            <div style="font-size: 12px; color: #999; margin-top: 4px">
              {{ record.templateRemark }}
            </div>
          </div>
          <div v-else>
            <a-tag color="red">未配置价格策略</a-tag>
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
            <a-button type="primary" @click="showAssignTemplateModal(record)">指定模板</a-button>
            <a-button type="primary" danger @click="doDelete(record)">删除</a-button>
          </a-space>
        </template>
      </template>
    </a-table>

    <!-- 新增网点授权模态框 -->
    <a-modal
      v-model:open="addModalVisible"
      title="新增网点授权"
      width="600px"
      :footer="null"
      @cancel="handleAddCancel"
    >
      <a-form
        :model="addForm"
        name="addForm"
        autocomplete="off"
        :rules="addFormRules"
        @finish="handleAddSubmit"
      >
        <!-- 网点选择 -->
        <a-form-item name="outletId" :rules="addFormRules.outletId">
          <a-select
            v-model:value="addForm.outletId"
            placeholder="请选择网点"
            style="width: 100%"
            show-search
            :filter-option="false"
            :options="outletOptions"
          >
            <template #suffix>
              <SearchOutlined style="color: #999" />
            </template>
            <template #optionRender="{ data }">
              {{ data.label }}
            </template>
          </a-select>
        </a-form-item>

        <!-- 模板选择 -->
        <a-form-item name="templateId" :rules="addFormRules.templateId">
          <a-select
            v-model:value="addForm.templateId"
            placeholder="请选择价格模板"
            style="width: 100%"
            :options="templateOptions"
          />
        </a-form-item>

        <div style="text-align: right; margin-top: 16px">
          <a-button style="margin-right: 8px" @click="handleAddCancel">取消</a-button>
          <a-button type="primary" html-type="submit">提交</a-button>
        </div>
      </a-form>
    </a-modal>

    <!-- 指定模板模态框 -->
    <a-modal
      v-model:open="assignModalVisible"
      title="指定价格模板"
      @ok="handleAssignOk"
      @cancel="handleAssignCancel"
    >
      <a-form layout="vertical">
        <a-form-item label="选择模板" required>
          <a-select
            v-model:value="selectedTemplateId"
            placeholder="请选择价格模板"
            style="width: 100%"
            :options="templateOptions"
          />
        </a-form-item>
        <a-form-item v-if="currentOutlet && currentOutlet.templateName" label="模板信息">
          <div style="padding: 8px; background: #f5f5f5; border-radius: 4px">
            <div>模板名称：{{ currentOutlet.templateName }}</div>
            <div>备注：{{ currentOutlet.templateRemark || '无' }}</div>
          </div>
        </a-form-item>
        <a-form-item v-else-if="selectedTemplateInfo" label="模板信息">
          <div style="padding: 8px; background: #f5f5f5; border-radius: 4px">
            <div>模板名称：{{ selectedTemplateInfo.templateName }}</div>
            <div>备注：{{ selectedTemplateInfo.remark || '无' }}</div>
            <div>商品数量：{{ selectedTemplateInfo.productCount || 0 }}</div>
          </div>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { listAllOutletsUsingPost } from '@/api/outletController'
import { listPriceTemplateByPageUsingGet } from '@/api/priceTemplateController'
import {
  bindOutletTemplateUsingPost,
  getOutletMappingPageUsingPost,
  deleteOutletMappingUsingDelete,
} from '@/api/outletMappingController'
import { message } from 'ant-design-vue'
import dayjs from 'dayjs'
import { PlusOutlined, SearchOutlined, ReloadOutlined } from '@ant-design/icons-vue'
import 'dayjs/locale/zh-cn'
dayjs.locale('zh-cn')

// 表格列定义
const columns = [
  {
    title: '月份',
    dataIndex: 'applyMonth',
    width: 100,
  },
  {
    title: '网点名称',
    dataIndex: 'outletName',
    width: 150,
  },
  {
    title: '城市',
    dataIndex: 'city',
    width: 120,
  },
  {
    title: '联系人',
    dataIndex: 'contactPerson',
    width: 120,
  },
  {
    title: '联系电话',
    dataIndex: 'contactPhone',
    width: 130,
  },
  {
    title: '当前应用模板',
    dataIndex: 'currentTemplate',
    width: 200,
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
    width: 200,
    fixed: 'right',
  },
]

// 数据
const dataList = ref<any[]>([]) // 这里使用any类型，因为需要合并网点信息和模板信息
const total = ref(0)

// 搜索条件
const searchParams = reactive<API.OutletMappingQueryRequest>({
  current: 1,
  pageSize: 10,
  applyMonth: undefined,
  outletName: undefined,
  city: undefined,
})

// 刷新 loading 状态
const refreshLoading = ref(false)

// 网点列表
const outletList = ref<API.OutletVO[]>([])
const outletOptions = computed(() => {
  return outletList.value.map((outlet) => ({
    value: outlet.id,
    label: outlet.outletName,
  }))
})

// 模板相关
const templateList = ref<API.PriceTemplateVO[]>([])
const templateOptions = computed(() => {
  return templateList.value.map((template) => ({
    value: template.id,
    label: template.templateName,
  }))
})

// 新增网点授权相关
const addModalVisible = ref(false)
const addForm = reactive({
  outletId: undefined,
  templateId: undefined,
})

// 表单验证规则
const outletIdRules = [{ required: true, message: '请选择网点' }]
const templateIdRules = [{ required: true, message: '请选择价格模板' }]
const addFormRules = reactive({
  outletId: outletIdRules,
  templateId: templateIdRules,
})

// 指定模板相关
const assignModalVisible = ref(false)
const selectedTemplateId = ref<number | undefined>(undefined)
const currentOutlet = ref<any>(null)
const selectedTemplateInfo = computed(() => {
  if (!selectedTemplateId.value) return null
  return templateList.value.find((template) => template.id === selectedTemplateId.value)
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

// 刷新数据
const handleRefresh = async () => {
  refreshLoading.value = true
  try {
    await fetchOutletData()
    await fetchTemplateData()
    message.success('刷新成功')
  } catch (error) {
    message.error('刷新失败')
  } finally {
    refreshLoading.value = false
  }
}

// 获取网点数据
const fetchOutletData = async () => {
  try {
    // 获取网点模板映射数据
    const mappingRes = await getOutletMappingPageUsingPost({
      ...searchParams,
    })

    if (mappingRes.data.code === 0 && mappingRes.data.data) {
      dataList.value = mappingRes.data.data.records || []
      total.value = mappingRes.data.data.total || 0
    } else {
      message.error('获取网点模板数据失败：' + mappingRes.data.message)
    }
  } catch (error) {
    message.error('获取数据失败')
  }
}

// 获取网点列表（用于新增时选择）
const fetchOutletList = async () => {
  try {
    const res = await listAllOutletsUsingPost({
      current: 1,
      pageSize: 100,
    })
    if (res.data.data) {
      outletList.value = res.data.data || []
    }
  } catch (error) {
    console.error('获取网点列表失败', error)
  }
}

// 获取模板数据
const fetchTemplateData = async () => {
  const res = await listPriceTemplateByPageUsingGet({
    current: 1,
    pageSize: 100, // 获取所有模板
  })
  if (res.data.code === 0 && res.data.data) {
    templateList.value = res.data.data.records || []
  } else {
    message.error('获取模板数据失败：' + res.data.message)
  }
}

// 表格变化处理
const doTableChange = (page: any) => {
  searchParams.current = page.current
  searchParams.pageSize = page.pageSize
  fetchOutletData()
}

// 搜索
const doSearch = () => {
  searchParams.current = 1
  fetchOutletData()
}

// 搜索重置
const handleResetSearch = () => {
  searchParams.applyMonth = undefined
  searchParams.outletName = undefined
  searchParams.city = undefined
  searchParams.current = 1
  fetchOutletData()
}

// 显示指定模板模态框
const showAssignTemplateModal = (record: any) => {
  currentOutlet.value = record
  selectedTemplateId.value = undefined
  assignModalVisible.value = true
}

// 处理删除（实际删除）
const doDelete = async (record: any) => {
  if (!record || !record.mappingId) {
    message.error('ID不能为空')
    return
  }
  try {
    const res = await deleteOutletMappingUsingDelete({ id: record.mappingId })
    if (res.data.code === 0) {
      message.success('删除成功')
      fetchOutletData()
    } else {
      message.error('删除失败：' + res.data.message)
    }
  } catch (error) {
    message.error('删除失败')
  }
}

// 处理指定模板确认
const handleAssignOk = async () => {
  if (!currentOutlet.value || !selectedTemplateId.value) {
    message.error('请选择模板')
    return
  }

  try {
    // 调用绑定网点模板的API
    const res = await bindOutletTemplateUsingPost({
      outletId: currentOutlet.value.outletId,
      templateId: selectedTemplateId.value,
      applyMonth: currentOutlet.value.applyMonth,
    })

    if (res.data.code === 0) {
      message.success(`已为网点【${currentOutlet.value.outletName}】指定模板`)

      // 更新本地数据
      const template = templateList.value.find((t) => t.id === selectedTemplateId.value)
      if (template) {
        const index = dataList.value.findIndex(
          (item) => item.outletId === currentOutlet.value.outletId,
        )
        if (index !== -1) {
          dataList.value[index].templateName = template.templateName
          dataList.value[index].templateRemark = template.remark
        }
      }

      assignModalVisible.value = false
    } else {
      message.error('指定模板失败：' + res.data.message)
    }
  } catch (error) {
    message.error('指定模板失败')
  }
}

// 处理指定模板取消
const handleAssignCancel = () => {
  assignModalVisible.value = false
  currentOutlet.value = null
  selectedTemplateId.value = undefined
}

// 新增网点授权相关方法
const handleAdd = () => {
  addModalVisible.value = true
}

const handleAddCancel = () => {
  addModalVisible.value = false
  // 重置表单
  addForm.outletId = undefined
  addForm.templateId = undefined
}

const handleAddSubmit = async (values: any) => {
  try {
    const res = await bindOutletTemplateUsingPost({
      outletId: addForm.outletId,
      templateId: addForm.templateId,
      applyMonth: dayjs().format('YYYY-MM'),
    })
    if (res.data.code === 0) {
      message.success('新增网点授权成功')
      addModalVisible.value = false
      // 重置表单
      addForm.outletId = undefined
      addForm.templateId = undefined
      // 刷新数据
      fetchOutletData()
    } else {
      message.error('新增失败：' + res.data.message)
    }
  } catch (error) {
    message.error('新增失败')
  }
}

// 页面加载时请求一次
onMounted(() => {
  searchParams.applyMonth = dayjs().format('YYYY-MM')
  fetchOutletData()
  fetchTemplateData()
  fetchOutletList()
})
</script>

<style scoped>
#outletPriceAuthView {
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
</style>
