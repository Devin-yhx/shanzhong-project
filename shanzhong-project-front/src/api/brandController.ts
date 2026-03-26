// @ts-ignore
/* eslint-disable */
import request from '@/request'

/** addBrand POST /api/brand/add */
export async function addBrandUsingPost(
  body: API.BrandAddRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseLong_>('/api/brand/add', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** deleteBrand POST /api/brand/delete */
export async function deleteBrandUsingPost(
  body: API.DeleteRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseBoolean_>('/api/brand/delete', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** disableBrand POST /api/brand/disable */
export async function disableBrandUsingPost(body: number, options?: { [key: string]: any }) {
  return request<API.BaseResponseBoolean_>('/api/brand/disable', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** enableBrand POST /api/brand/enable */
export async function enableBrandUsingPost(body: number, options?: { [key: string]: any }) {
  return request<API.BaseResponseBoolean_>('/api/brand/enable', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** listBrandByPage POST /api/brand/list/page */
export async function listBrandByPageUsingPost(
  body: API.BrandQueryRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponsePageBrandVO_>('/api/brand/list/page', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** updateBrand POST /api/brand/update */
export async function updateBrandUsingPost(
  body: API.BrandUpdateRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseBoolean_>('/api/brand/update', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}
