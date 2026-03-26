// @ts-ignore
/* eslint-disable */
import request from '@/request'

/** listPriceTemplateDetail GET /api/price-template-detail/list/${param0} */
export async function listPriceTemplateDetailUsingGet(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.listPriceTemplateDetailUsingGETParams,
  options?: { [key: string]: any }
) {
  const { templateId: param0, ...queryParams } = params
  return request<API.BaseResponseListPriceTemplateDetailVO_>(
    `/api/price-template-detail/list/${param0}`,
    {
      method: 'GET',
      params: { ...queryParams },
      ...(options || {}),
    }
  )
}

/** removeDetail DELETE /api/price-template-detail/remove */
export async function removeDetailUsingDelete(
  body: API.PriceTemplateDetailRemoveRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseBoolean_>('/api/price-template-detail/remove', {
    method: 'DELETE',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** saveBatchDetail POST /api/price-template-detail/saveBatch */
export async function saveBatchDetailUsingPost(
  body: API.PriceTemplateDetailBatchSaveRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseBoolean_>('/api/price-template-detail/saveBatch', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}
