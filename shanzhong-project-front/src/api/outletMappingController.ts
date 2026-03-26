// @ts-ignore
/* eslint-disable */
import request from '@/request'

/** bindOutletTemplate POST /api/outlet-mapping/bind */
export async function bindOutletTemplateUsingPost(
  body: API.OutletMappingBindRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseBoolean_>('/api/outlet-mapping/bind', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** deleteOutletMapping DELETE /api/outlet-mapping/delete/${param0} */
export async function deleteOutletMappingUsingDelete(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.deleteOutletMappingUsingDELETEParams,
  options?: { [key: string]: any }
) {
  const { id: param0, ...queryParams } = params
  return request<API.BaseResponseBoolean_>(`/api/outlet-mapping/delete/${param0}`, {
    method: 'DELETE',
    params: { ...queryParams },
    ...(options || {}),
  })
}

/** getOutletMappingPage POST /api/outlet-mapping/page */
export async function getOutletMappingPageUsingPost(
  body: API.OutletMappingQueryRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponsePageOutletMappingVO_>('/api/outlet-mapping/page', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** unbindOutletTemplate DELETE /api/outlet-mapping/unbind */
export async function unbindOutletTemplateUsingDelete(
  body: API.OutletMappingBindRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseBoolean_>('/api/outlet-mapping/unbind', {
    method: 'DELETE',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}
