// @ts-ignore
/* eslint-disable */
import request from '@/request'

/** 访问短链 (下载对象) GET /shorturl/${param0} */
export async function accessShortUrl(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.accessShortUrlParams,
  options?: { [key: string]: any }
) {
  const { shortCode: param0, ...queryParams } = params
  return request<string>(`/shorturl/${param0}`, {
    method: 'GET',
    params: { ...queryParams },
    ...(options || {}),
  })
}

/** 创建对象短链 POST /shorturl/create */
export async function createShortUrl(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.createShortUrlParams,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseShortUrlInfo>('/shorturl/create', {
    method: 'POST',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 删除短链 DELETE /shorturl/delete */
export async function deleteShortUrl(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.deleteShortUrlParams,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseString>('/shorturl/delete', {
    method: 'DELETE',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 启用/禁用短链 PUT /shorturl/enable */
export async function setShortUrlEnabled(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.setShortUrlEnabledParams,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseString>('/shorturl/enable', {
    method: 'PUT',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 获取短链信息 GET /shorturl/info */
export async function getShortUrlInfo(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getShortUrlInfoParams,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseShortUrlInfo>('/shorturl/info', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 列出所有短链 GET /shorturl/list */
export async function listAllShortUrls(options?: { [key: string]: any }) {
  return request<API.BaseResponseListShortUrlInfo>('/shorturl/list', {
    method: 'GET',
    ...(options || {}),
  })
}

/** 根据对象获取短链 GET /shorturl/object */
export async function getShortUrlByObject(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getShortUrlByObjectParams,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseShortUrlInfo>('/shorturl/object', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 预览短链对象 (在线查看) GET /shorturl/preview/${param0} */
export async function previewShortUrl(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.previewShortUrlParams,
  options?: { [key: string]: any }
) {
  const { shortCode: param0, ...queryParams } = params
  return request<string>(`/shorturl/preview/${param0}`, {
    method: 'GET',
    params: { ...queryParams },
    ...(options || {}),
  })
}
