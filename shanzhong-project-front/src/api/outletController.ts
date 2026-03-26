// @ts-ignore
/* eslint-disable */
import request from '@/request'

/** addOutlet POST /api/outlet/add */
export async function addOutletUsingPost(
  body: API.OutletAddRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseLong_>('/api/outlet/add', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** disableOutlet POST /api/outlet/disable */
export async function disableOutletUsingPost(
  body: API.OutletStatusUpdateRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseBoolean_>('/api/outlet/disable', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** disableOrDeleteOutlet POST /api/outlet/disableOrDelete */
export async function disableOrDeleteOutletUsingPost(
  body: API.DeleteRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseBoolean_>('/api/outlet/disableOrDelete', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** enableOutlet POST /api/outlet/enable */
export async function enableOutletUsingPost(
  body: API.OutletStatusUpdateRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseBoolean_>('/api/outlet/enable', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** listAllOutlets POST /api/outlet/list/all */
export async function listAllOutletsUsingPost(
  body: API.OutletQueryRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseListOutletVO_>('/api/outlet/list/all', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** listLikeOutlets POST /api/outlet/list/like */
export async function listLikeOutletsUsingPost(
  body: API.OutletQueryRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseListOutletVO_>('/api/outlet/list/like', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** listOutletByPage POST /api/outlet/list/page */
export async function listOutletByPageUsingPost(
  body: API.OutletQueryRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponsePageOutletVO_>('/api/outlet/list/page', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** updateOutlet POST /api/outlet/update */
export async function updateOutletUsingPost(
  body: API.OutletUpdateRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseBoolean_>('/api/outlet/update', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}
