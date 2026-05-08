import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import axios from 'axios'

export const useUserStore = defineStore('user', () => {
    const user = ref(null)
    const token = ref(localStorage.getItem('token') || '')

    const isLoggedIn = computed(() => !!user.value)

    // 初始化时从localStorage恢复用户
    const storedUser = localStorage.getItem('user')
    if (storedUser) {
        user.value = JSON.parse(storedUser)
    }

    async function login(username, password) {
        const res = await axios.post('/api/auth/login', { username, password })
        if (res.data.success) {
            user.value = res.data.user
            token.value = res.data.token
            localStorage.setItem('user', JSON.stringify(res.data.user))
            localStorage.setItem('token', res.data.token)
        } else {
            throw new Error(res.data.message)
        }
    }

    async function register(username, password, nickname) {
        const res = await axios.post('/api/auth/register', { username, password, nickname })
        if (!res.data.success) {
            throw new Error(res.data.message)
        }
    }

    function logout() {
        user.value = null
        token.value = ''
        localStorage.removeItem('user')
        localStorage.removeItem('token')
    }

    return { user, token, isLoggedIn, login, register, logout }
})
