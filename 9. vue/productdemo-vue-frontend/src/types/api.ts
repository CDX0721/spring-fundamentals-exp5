export type LocaleCode = 'zh-CN' | 'en-US'

export interface ApiResponse<T> {
  errno: number
  errmsg: string
  data?: T
}

export interface CustomerProduct {
  id: number
  shopId?: number
  skuSn?: string
  name: string
  originalPrice?: number
  weight?: number
  price?: number
  barcode?: string
  unit?: string
  originPlace?: string
  quantity?: number
  maxQuantity?: number
  otherProduct?: CustomerProduct[]
}

export interface OnSale {
  id?: number
  price?: number
  beginTime?: string
  endTime?: string
  quantity?: number
  maxQuantity?: number
}

export interface AdminProduct {
  id: number
  shopId?: number
  skuSn?: string
  name: string
  originalPrice?: number
  weight?: number
  barcode?: string
  unit?: string
  originPlace?: string
  otherProduct?: CustomerProduct[]
  onsaleList?: OnSale[]
  creator?: string
  modifier?: string
  gmtCreate?: string
  gmtModified?: string
}

export interface ProductPayload {
  name: string
  originalPrice: number | null
  weight: number | null
  barcode: string
  unit: string
  originPlace: string
}

export interface ProductFormValues extends ProductPayload {
  id?: number
}