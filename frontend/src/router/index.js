import { createRouter, createWebHistory } from 'vue-router'

const routes = [
    {
        path: '/',
        name: 'Home',
        component: () => import('@/views/Home.vue')
    },
    {
        path: '/exhibitions',
        name: 'Exhibitions',
        component: () => import('@/views/Exhibitions.vue')
    },
    {
        path: '/exhibition/:id',
        name: 'ExhibitionDetail',
        component: () => import('@/views/ExhibitionDetail.vue')
    },
    {
        path: '/community',
        name: 'Community',
        component: () => import('@/views/Community.vue')
    },
    {
        path: '/post/:id',
        name: 'PostDetail',
        component: () => import('@/views/PostDetail.vue')
    },
    {
        path: '/orders',
        name: 'Orders',
        component: () => import('@/views/Orders.vue')
    },
    {
        path: '/profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue')
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

export default router
