// @ts-ignore
/* eslint-disable */
import request from '@/request'

/** 创建桶 POST /s3/bucket/create */
export async function createBucket(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.createBucketParams,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseString>('/s3/bucket/create', {
    method: 'POST',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 删除桶 DELETE /s3/bucket/delete */
export async function deleteBucket(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.deleteBucketParams,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseString>('/s3/bucket/delete', {
    method: 'DELETE',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 获取桶信息 GET /s3/bucket/info */
export async function getBucketInfo(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getBucketInfoParams,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseBucketInfo>('/s3/bucket/info', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 列出所有桶 GET /s3/bucket/list */
export async function listBuckets(options?: { [key: string]: any }) {
  return request<API.BaseResponseListBucketInfo>('/s3/bucket/list', {
    method: 'GET',
    ...(options || {}),
  })
}

/** 删除对象 DELETE /s3/object/delete */
export async function deleteObject(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.deleteObjectParams,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseString>('/s3/object/delete', {
    method: 'DELETE',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 下载对象（流式传输） GET /s3/object/download */
export async function downloadObject(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.downloadObjectParams,
  options?: { [key: string]: any }
) {
  return request<string>('/s3/object/download', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 获取对象信息 GET /s3/object/info */
export async function getObjectInfo(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getObjectInfoParams,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseObjectInfo>('/s3/object/info', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 列出对象 GET /s3/object/list */
export async function listObjects(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.listObjectsParams,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseListObjectInfo>('/s3/object/list', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 上传对象 POST /s3/object/upload */
export async function uploadObject(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.uploadObjectParams,
  body: {},
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseString>('/s3/object/upload', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    params: {
      ...params,
    },
    data: body,
    ...(options || {}),
  })
}

/** 获取对象 URL GET /s3/object/url */
export async function getObjectUrl(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getObjectUrlParams,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseString>('/s3/object/url', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 创建访问密钥 POST /s3/user/access-key/create */
export async function createAccessKey(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.createAccessKeyParams,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseAccessKey>('/s3/user/access-key/create', {
    method: 'POST',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 删除访问密钥 DELETE /s3/user/access-key/delete */
export async function deleteAccessKey(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.deleteAccessKeyParams,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseString>('/s3/user/access-key/delete', {
    method: 'DELETE',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 列出访问密钥 GET /s3/user/access-key/list */
export async function listAccessKeys(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.listAccessKeysParams,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseListAccessKey>('/s3/user/access-key/list', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 创建用户 POST /s3/user/create */
export async function createUser(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.createUserParams,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseAccessKey>('/s3/user/create', {
    method: 'POST',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 删除用户 DELETE /s3/user/delete */
export async function deleteUser(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.deleteUserParams,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseString>('/s3/user/delete', {
    method: 'DELETE',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 获取用户信息 GET /s3/user/info */
export async function getUserInfo(
  // 叠加生成的Param类型 (非body参数swagger默认没有生成对象)
  params: API.getUserInfoParams,
  options?: { [key: string]: any }
) {
  return request<API.BaseResponseUserInfo>('/s3/user/info', {
    method: 'GET',
    params: {
      ...params,
    },
    ...(options || {}),
  })
}

/** 列出用户 (注意：MinIO 不支持，返回空列表) GET /s3/user/list */
export async function listUsers(options?: { [key: string]: any }) {
  return request<API.BaseResponseListString>('/s3/user/list', {
    method: 'GET',
    ...(options || {}),
  })
}
