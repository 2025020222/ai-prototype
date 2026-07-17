import request from './request'
import type { HomeData, ProductPage, ProductDetail, FavoriteCheck, FavoriteItem } from '../types/product'

export const productApi = {
  /** 获取首页聚合数据 */
  getHomeData() {
    return request.get<any, { code: number; data: HomeData; message: string }>('/home/index')
  },

  /** 分页获取商品列表（支持分类筛选） */
  getProductList(categoryId?: number | null, page = 1, size = 20) {
    return request.get<any, { code: number; data: ProductPage; message: string; count: number }>(
      '/product/list',
      { params: { categoryId: categoryId || 0, page, size } }
    )
  },

  /** 获取热榜商品（按销量降序） */
  getHotProducts(page = 1, size = 20) {
    return request.get<any, { code: number; data: ProductPage; message: string; count: number }>(
      '/product/hot',
      { params: { page, size } }
    )
  },

  /** 获取商品详情 */
  getProductDetail(id: number) {
    return request.get<any, { code: number; data: ProductDetail; message: string }>(
      '/product/detail',
      { params: { id } }
    )
  },

  /** 添加收藏 */
  addFavorite(productId: number) {
    return request.post<any, { code: number; data: null; message: string }>(
      '/favorite/add',
      null,
      { params: { productId } }
    )
  },

  /** 取消收藏 */
  removeFavorite(productId: number) {
    return request.post<any, { code: number; data: null; message: string }>(
      '/favorite/remove',
      null,
      { params: { productId } }
    )
  },

  /** 检查是否已收藏 */
  checkFavorite(productId: number) {
    return request.get<any, { code: number; data: FavoriteCheck; message: string }>(
      '/favorite/check',
      { params: { productId } }
    )
  },

  /** 获取收藏列表 */
  getFavoriteList() {
    return request.get<any, { code: number; data: FavoriteItem[]; message: string }>(
      '/favorite/list'
    )
  },
}
