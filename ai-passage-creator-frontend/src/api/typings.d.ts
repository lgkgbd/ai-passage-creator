declare namespace API {
  type AccessKey = {
    accessKeyId?: string
    accessKeySecret?: string
    status?: string
    creationDate?: string
  }

  type accessShortUrlParams = {
    shortCode: string
  }

  type BaseResponseAccessKey = {
    code?: number
    data?: AccessKey
    message?: string
  }

  type BaseResponseBucketInfo = {
    code?: number
    data?: BucketInfo
    message?: string
  }

  type BaseResponseListAccessKey = {
    code?: number
    data?: AccessKey[]
    message?: string
  }

  type BaseResponseListBucketInfo = {
    code?: number
    data?: BucketInfo[]
    message?: string
  }

  type BaseResponseListObjectInfo = {
    code?: number
    data?: ObjectInfo[]
    message?: string
  }

  type BaseResponseListShortUrlInfo = {
    code?: number
    data?: ShortUrlInfo[]
    message?: string
  }

  type BaseResponseListString = {
    code?: number
    data?: string[]
    message?: string
  }

  type BaseResponseObjectInfo = {
    code?: number
    data?: ObjectInfo
    message?: string
  }

  type BaseResponseShortUrlInfo = {
    code?: number
    data?: ShortUrlInfo
    message?: string
  }

  type BaseResponseString = {
    code?: number
    data?: string
    message?: string
  }

  type BaseResponseUserInfo = {
    code?: number
    data?: UserInfo
    message?: string
  }

  type BucketInfo = {
    bucketName?: string
    creationDate?: string
    location?: string
  }

  type createAccessKeyParams = {
    userName: string
  }

  type createBucketParams = {
    bucketName: string
    region?: string
  }

  type createShortUrlParams = {
    bucketName: string
    objectName: string
    customCode?: string
    expireSeconds?: number
  }

  type createUserParams = {
    userName: string
  }

  type deleteAccessKeyParams = {
    userName: string
    accessKeyId: string
  }

  type deleteBucketParams = {
    bucketName: string
  }

  type deleteObjectParams = {
    bucketName: string
    objectName: string
  }

  type deleteShortUrlParams = {
    shortCode: string
  }

  type deleteUserParams = {
    userName: string
  }

  type downloadObjectParams = {
    bucketName: string
    objectName: string
  }

  type getBucketInfoParams = {
    bucketName: string
  }

  type getObjectInfoParams = {
    bucketName: string
    objectName: string
  }

  type getObjectUrlParams = {
    bucketName: string
    objectName: string
  }

  type getShortUrlByObjectParams = {
    bucketName: string
    objectName: string
  }

  type getShortUrlInfoParams = {
    shortCode: string
  }

  type getUserInfoParams = {
    userName: string
  }

  type listAccessKeysParams = {
    userName: string
  }

  type listObjectsParams = {
    bucketName: string
    prefix?: string
  }

  type ObjectInfo = {
    objectName?: string
    size?: number
    contentType?: string
    creationTime?: string
    lastModifiedTime?: string
    etag?: string
  }

  type previewShortUrlParams = {
    shortCode: string
  }

  type setShortUrlEnabledParams = {
    shortCode: string
    enabled: boolean
  }

  type ShortUrlInfo = {
    shortCode?: string
    objectPath?: string
    bucketName?: string
    objectName?: string
    visitCount?: number
    createTime?: number
    expireTime?: number
    enabled?: boolean
  }

  type uploadObjectParams = {
    bucketName: string
    objectName: string
  }

  type UserInfo = {
    userName?: string
    userId?: string
    arn?: string
    creationDate?: string
    status?: string
  }
}
