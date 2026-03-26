// @ts-ignore
/* eslint-disable */
import request from '@/request'

/** addOrderSource POST /api/order-source/add */
export async function addOrderSourceUsingPost(
  body: API.OrderSourceAddRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseLong_>('/api/order-source/add', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** deleteOrderSource POST /api/order-source/delete */
export async function deleteOrderSourceUsingPost(
  body: API.DeleteRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseBoolean_>('/api/order-source/delete', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** getOrderSourceById POST /api/order-source/get */
export async function getOrderSourceByIdUsingPost(
  body: API.DeleteRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseOrderSource_>('/api/order-source/get', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** getOrderSourceList POST /api/order-source/list */
export async function getOrderSourceListUsingPost(
  body: API.OrderSourceQueryRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseListOrderSourceVO_>('/api/order-source/list', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** getOrderSourcePage POST /api/order-source/page */
export async function getOrderSourcePageUsingPost(
  body: API.OrderSourceQueryRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponsePageOrderSourceVO_>('/api/order-source/page', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** updateOrderSource POST /api/order-source/update */
export async function updateOrderSourceUsingPost(
  body: API.OrderSourceUpdateRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseBoolean_>('/api/order-source/update', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}
