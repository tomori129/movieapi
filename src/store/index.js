import { createStore } from 'vuex'
import axios from 'axios'

export default createStore({
    state: {
        user: null,
        isAuthenticated: false,
        token: localStorage.getItem('token') || null
    },
    mutations: {
        setUser(state, user) {
            state.user = user
            state.isAuthenticated = !!user
        },
        setToken(state, token) {
            state.token = token
            localStorage.setItem('token', token)
            axios.defaults.headers.common['Authorization'] = `Bearer ${token}`
        },
        logout(state) {
            state.user = null
            state.isAuthenticated = false
            state.token = null
            localStorage.removeItem('token')
            delete axios.defaults.headers.common['Authorization']
        }
    },
    actions: {
        async login({ commit }, credentials) {
            try {
                const response = await axios.post('/api/auth/login', {
                    username: credentials.username,
                    password: credentials.password
                });

                commit('setToken', response.data.accessToken)

                // 获取用户信息
                const userRes = await axios.get('/api/users/me')
                commit('setUser', userRes.data)

                return true
            } catch (error) {
                console.error('登录失败:', error)
                const errorMsg = error.response?.data?.message || '用户名或密码错误'
                throw new Error(errorMsg)
            }
        },
        async register({ commit }, userData) {
            try {
                await axios.post('/api/auth/register', {
                    username: userData.username,
                    password: userData.password
                })
                return true
            } catch (error) {
                console.error('注册失败:', error)
                throw new Error(error.response?.data || '注册失败')
            }
        },
        async fetchCurrentUser({ commit }) {
            try {
                const response = await axios.get('/api/users/me')
                commit('setUser', response.data)
                return true
            } catch (error) {
                console.error('获取用户信息失败:', error)
                return false
            }
        },
        logout({ commit }) {
            commit('logout')
        }
    }
})