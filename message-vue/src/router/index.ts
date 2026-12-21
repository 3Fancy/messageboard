import { createRouter, createWebHistory } from 'vue-router';
import { useAuth } from '../stores/auth';

// 路由 = 网址和 .vue 文件的对照表
const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/message' },
    { path: '/login', name: 'login', component: () => import('../views/login.vue') },
    { path: '/regist', name: 'regist', component: () => import('../views/regist.vue') },
    {
      path: '/message', name: 'message', component: () => import('../views/message.vue'),
      meta: { requiresAuth: true }, // 门口保安要看这张牌子
    },
  ],
});

// beforeEach：每次换页面之前先跑一遍（保安）
router.beforeEach((to) => {
  const { isLogin } = useAuth();
  if (to.meta.requiresAuth && !isLogin.value) {
    // 没登录却想去需要登录的页面 → 送去登录页，并记下原本想去哪
    return { name: 'login', query: { redirect: to.fullPath } };
  }
  return true;
});

export default router;
