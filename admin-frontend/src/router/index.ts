const HomepageConfig = () => import('../views/home/HomepageConfig.vue');
import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router';
import { useAuthStore } from '../store/auth';

const Login = () => import('../views/Login.vue');
const Layout = () => import('../layouts/AdminLayout.vue');
const Dashboard = () => import('../views/Dashboard.vue');
const Profile = () => import('../views/account/Profile.vue');
const CategoryList = () => import('../views/categories/CategoryList.vue');
const SolutionList = () => import('../views/solutions/SolutionList.vue');
const QuoteList = () => import('../views/quotes/QuoteList.vue');
const AdminUsers = () => import('../views/users/AdminUsers.vue');
// removed Visitors (strong delete)
const ProductList = () => import('../views/products/ProductList.vue');
const CompanyInfo = () => import('../views/company/CompanyInfo.vue');
const TeamMembers = () => import('../views/company/TeamMembers.vue');
const I18nStatics = () => import('../views/i18n/I18nStatics.vue');
const MailRoutes = () => import('../views/mail/MailRoutes.vue');
// removed I18nRecords (strong delete)
// removed Settings (strong delete)
// removed AuditLogs & JobsConsole (strong delete)

const routes: RouteRecordRaw[] = [
  { path: '/login', name: 'login', component: Login },
  {
    path: '/',
    component: Layout,
    meta: { requiresAuth: true },
    children: [
      { path: '', name: 'dashboard', component: Dashboard, meta: { title: '仪表盘' } },
      { path: 'profile', name: 'profile', component: Profile, meta: { title: '个人中心' } },
      { path: 'categories', name: 'categories', component: CategoryList, meta: { title: '类目管理' } },
      { path: 'solutions', name: 'solutions', component: SolutionList, meta: { title: '解决方案' } },
      { path: 'products', name: 'products', component: ProductList, meta: { title: '产品管理' } },
      { path: 'company/info', name: 'company-info', component: CompanyInfo, meta: { title: '公司信息' } },
      { path: 'company/team', name: 'company-team', component: TeamMembers, meta: { title: '团队成员' } },
      { path: 'i18n/statics', name: 'i18n-statics', component: I18nStatics, meta: { title: '静态文案' } },
      { path: 'home/config', name: 'home-config', component: HomepageConfig, meta: { title: '首页配置', roles: ['admin','super_admin'] } },
      { path: 'users/admin', name: 'users-admin', component: AdminUsers, meta: { title: '管理员用户', roles: ['admin','super_admin'] } },
      { path: 'mail/routes', name: 'mail-routes', component: MailRoutes, meta: { title: '邮件路由', roles: ['admin','super_admin'] } },
      
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

router.beforeEach((to, _from, next) => {
  const auth = useAuthStore();
  if (to.meta.requiresAuth && !auth.isAuthenticated) {
    next({ path: '/login', query: { redirect: to.fullPath } });
    return;
  }
  // role-based route guard
  const roles = (to.meta.roles as string[] | undefined) || undefined;
  if (roles && (!auth.user || !roles.includes(auth.user.role || ''))) {
    next('/');
    return;
  }
  next();
});

// record visited tags
// removed recent tags recording per user request

export default router;
