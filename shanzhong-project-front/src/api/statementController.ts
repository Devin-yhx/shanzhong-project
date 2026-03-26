// @ts-ignore
/* eslint-disable */
import request from '@/request'

/** getStatementDetail GET /api/statement/detail/${param0} */
export async function getStatementDetailUsingGet(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getStatementDetailUsingGETParams,
  options?: { [key: string]: any }
) {
  const { statementId: param0, ...queryParams } = params
  return request<API.BaseResponseStatementVO_>(`/api/statement/detail/${param0}`, {
    method: 'GET',
    params: { ...queryParams },
    ...(options || {}),
  })
}

/** getStatementDetailList GET /api/statement/detail/list/${param0} */
export async function getStatementDetailListUsingGet(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getStatementDetailListUsingGETParams,
  options?: { [key: string]: any }
) {
  const { statementId: param0, ...queryParams } = params
  return request<API.BaseResponseListStatementDetailVO_>(`/api/statement/detail/list/${param0}`, {
    method: 'GET',
    params: { ...queryParams },
    ...(options || {}),
  })
}

/** financeSend PUT /api/statement/finance/send/${param0} */
export async function financeSendUsingPut(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.financeSendUsingPUTParams,
  options?: { [key: string]: any }
) {
  const { statementId: param0, ...queryParams } = params
  return request<API.BaseResponseBoolean_>(`/api/statement/finance/send/${param0}`, {
    method: 'PUT',
    params: { ...queryParams },
    ...(options || {}),
  })
}

/** financeWithdraw PUT /api/statement/finance/withdraw/${param0} */
export async function financeWithdrawUsingPut(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.financeWithdrawUsingPUTParams,
  options?: { [key: string]: any }
) {
  const { statementId: param0, ...queryParams } = params
  return request<API.BaseResponseBoolean_>(`/api/statement/finance/withdraw/${param0}`, {
    method: 'PUT',
    params: { ...queryParams },
    ...(options || {}),
  })
}

/** outletConfirm PUT /api/statement/outlet/confirm/${param0} */
export async function outletConfirmUsingPut(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.outletConfirmUsingPUTParams,
  options?: { [key: string]: any }
) {
  const { statementId: param0, ...queryParams } = params
  return request<API.BaseResponseBoolean_>(`/api/statement/outlet/confirm/${param0}`, {
    method: 'PUT',
    params: { ...queryParams },
    ...(options || {}),
  })
}

/** outletDispute PUT /api/statement/outlet/dispute */
export async function outletDisputeUsingPut(
  body: API.StatementDisputeRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseBoolean_>('/api/statement/outlet/dispute', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}

/** getStatementPage POST /api/statement/page */
export async function getStatementPageUsingPost(
  body: API.StatementQueryRequest,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponsePageStatementVO_>('/api/statement/page', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    data: body,
    ...(options || {}),
  })
}
