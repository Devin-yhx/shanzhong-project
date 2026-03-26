// @ts-ignore
/* eslint-disable */
import request from '@/request'

/** addPriceTemplate POST /api/price-template/add */
export async function addPriceTemplateUsingPost(
  body: API.PriceTemplateAddRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseLong_>('/api/price-template/add', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** deletePriceTemplate DELETE /api/price-template/delete/${param0} */
export async function deletePriceTemplateUsingDelete(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.deletePriceTemplateUsingDELETEParams,
  options?: { [key: string]: any }
) {
  const { id: param0, ...queryParams } = params
  return request<API.BaseResponseBoolean_>(`/api/price-template/delete/${param0}`, {
    method: 'DELETE',
    params: { ...queryParams },
    ...(options || {}),
  })
}

/** listPriceTemplateByPage GET /api/price-template/page */
export async function listPriceTemplateByPageUsingGet(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.listPriceTemplateByPageUsingGETParams,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponsePagePriceTemplateVO_>('/api/price-template/page', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** updatePriceTemplate PUT /api/price-template/update */
export async function updatePriceTemplateUsingPut(
  body: API.PriceTemplateUpdateRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseBoolean_>('/api/price-template/update', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}
