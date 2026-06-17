import { createRouter, createWebHistory } from 'vue-router'
import { USER_STORAGE_KEY } from '@/constants'
import AdminLayout from '@/components/AdminLayout.vue'
import HomeView from '@/views/HomeView.vue'
import ProductListView from '@/views/ProductListView.vue'
import ProductDetailView from '@/views/ProductDetailView.vue'
import ShopListView from '@/views/ShopListView.vue'
import ShopDetailView from '@/views/ShopDetailView.vue'
import CartView from '@/views/CartView.vue'
import FavoriteView from '@/views/FavoriteView.vue'
import BrowsingHistoryView from '@/views/BrowsingHistoryView.vue'
import NotificationView from '@/views/NotificationView.vue'
import AddressManageView from '@/views/AddressManageView.vue'
import OrderListView from '@/views/OrderListView.vue'
import OrderDetailView from '@/views/OrderDetailView.vue'
import SupportView from '@/views/SupportView.vue'
import LoginView from '@/views/LoginView.vue'
import AdminDashboardView from '@/views/AdminDashboardView.vue'
import AdminProductView from '@/views/AdminProductView.vue'
import AdminUserView from '@/views/AdminUserView.vue'
import AdminOrderView from '@/views/AdminOrderView.vue'
import AdminAfterSaleView from '@/views/AdminAfterSaleView.vue'
import AdminSupportView from '@/views/AdminSupportView.vue'
import AdminCategoryView from '@/views/AdminCategoryView.vue'
import AdminBrandView from '@/views/AdminBrandView.vue'
import AdminCouponView from '@/views/AdminCouponView.vue'
import AdminReviewView from '@/views/AdminReviewView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', name: 'login', component: LoginView, meta: { title: '登录' } },
    { path: '/', name: 'home', component: HomeView, meta: { title: '首页' } },
    { path: '/products', name: 'products', component: ProductListView, meta: { title: '全部商品' } },
    { path: '/products/:id', name: 'product-detail', component: ProductDetailView, meta: { title: '商品详情' } },
    { path: '/shops', name: 'shops', component: ShopListView, meta: { title: '店铺街' } },
    { path: '/shops/:id', name: 'shop-detail', component: ShopDetailView, meta: { title: '店铺详情' } },
    { path: '/cart', name: 'cart', component: CartView, meta: { requiresAuth: true, title: '购物车' } },
    { path: '/favorites', name: 'favorites', component: FavoriteView, meta: { requiresAuth: true, title: '收藏夹' } },
    { path: '/history', name: 'history', component: BrowsingHistoryView, meta: { requiresAuth: true, title: '浏览记录' } },
    { path: '/notifications', name: 'notifications', component: NotificationView, meta: { requiresAuth: true, title: '消息中心' } },
    { path: '/addresses', name: 'addresses', component: AddressManageView, meta: { requiresAuth: true, title: '收货地址' } },
    { path: '/orders', name: 'orders', component: OrderListView, meta: { requiresAuth: true, title: '我的订单' } },
    { path: '/orders/:id', name: 'order-detail', component: OrderDetailView, meta: { requiresAuth: true, title: '订单详情' } },
    { path: '/support', name: 'support', component: SupportView, meta: { requiresAuth: true, title: '客服与售后' } },
    {
      path: '/admin',
      component: AdminLayout,
      meta: { requiresAuth: true, adminOnly: true },
      children: [
        { path: '', redirect: '/admin/dashboard' },
        { path: 'dashboard', name: 'admin-dashboard', component: AdminDashboardView, meta: { title: '后台首页' } },
        { path: 'products', name: 'admin-products', component: AdminProductView, meta: { title: '商品管理' } },
        { path: 'reviews', name: 'admin-reviews', component: AdminReviewView, meta: { title: '评价管理' } },
        { path: 'users', name: 'admin-users', component: AdminUserView, meta: { title: '用户管理' } },
        { path: 'orders', name: 'admin-orders', component: AdminOrderView, meta: { title: '订单管理' } },
        { path: 'after-sales', name: 'admin-after-sales', component: AdminAfterSaleView, meta: { title: '售后管理' } },
        { path: 'support', name: 'admin-support', component: AdminSupportView, meta: { title: '客服工单' } },
        { path: 'categories', name: 'admin-categories', component: AdminCategoryView, meta: { title: '分类管理' } },
        { path: 'brands', name: 'admin-brands', component: AdminBrandView, meta: { title: '品牌管理' } },
        { path: 'coupons', name: 'admin-coupons', component: AdminCouponView, meta: { title: '优惠券管理' } },
      ],
    },
  ],
  scrollBehavior() {
    return { top: 0 }
  },
})

router.beforeEach((to) => {
  const rawUser = localStorage.getItem(USER_STORAGE_KEY)
  const user = rawUser ? JSON.parse(rawUser) : null

  if (to.meta.requiresAuth && !user) {
    return '/login'
  }

  if (to.meta.adminOnly && user?.role !== 'ADMIN') {
    return '/'
  }

  if (to.path === '/login' && user) {
    return user.role === 'ADMIN' ? '/admin/dashboard' : '/products'
  }

  return true
})

export default router
