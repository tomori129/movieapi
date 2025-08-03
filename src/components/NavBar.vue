<template>
  <el-menu
      mode="horizontal"
      :router="true"
      class="nav-menu"
      :default-active="activeIndex"
  >
    <div class="nav-logo">
      <el-icon :size="30"><Film /></el-icon>
      <span>电影评分系统</span>
    </div>

    <el-menu-item index="/">
      <el-icon><HomeFilled /></el-icon>
      <span>首页</span>
    </el-menu-item>

    <div class="flex-grow"></div>

    <el-autocomplete
        v-model="searchKeyword"
        class="search-input"
        placeholder="搜索电影..."
        :fetch-suggestions="querySearch"
        @select="handleSelect"
        @keyup.enter="search"
    >
      <template #prefix>
        <el-icon><Search /></el-icon>
      </template>
    </el-autocomplete>

    <el-menu-item v-if="isAuthenticated" index="/create-movie">
      <el-icon><Plus /></el-icon>
      <span>添加电影</span>
    </el-menu-item>

    <el-menu-item v-if="!isAuthenticated" index="/login">
      <el-icon><User /></el-icon>
      <span>登录</span>
    </el-menu-item>

    <el-menu-item v-if="!isAuthenticated" index="/register">
      <el-icon><EditPen /></el-icon>
      <span>注册</span>
    </el-menu-item>

    <el-sub-menu v-if="isAuthenticated" index="user-menu">
      <template #title>
        <el-avatar :size="30" :src="user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
        <span>{{ user.username }}</span>
      </template>

      <el-menu-item @click="goToProfile">
        <el-icon><User /></el-icon>
        <span>个人中心</span>
      </el-menu-item>
      <el-menu-item @click="logout">
        <el-icon><SwitchButton /></el-icon>
        <span>退出登录</span>
      </el-menu-item>
    </el-sub-menu>
  </el-menu>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import axios from 'axios'
import { Plus } from '@element-plus/icons-vue'
import {
  HomeFilled, Film, Search, User, EditPen, SwitchButton
} from '@element-plus/icons-vue'
import {
  ElMenu,
  ElMenuItem,
  ElSubMenu, // 确保导入 ElSubMenu
  ElIcon,
  ElAvatar,
  ElAutocomplete
  // ...其他需要的组件...
} from 'element-plus'

const store = useStore()
const router = useRouter()
const searchKeyword = ref('')
const activeIndex = ref('/')

const isAuthenticated = computed(() => store.state.isAuthenticated)
const user = computed(() => store.state.user)

// 搜索建议
const searchSuggestions = ref([])
const querySearch = async (queryString, cb) => {
  if (!queryString.trim()) {
    cb([])
    return
  }

  try {
    const res = await axios.get('/api/movies/suggest', {
      params: { keyword: queryString }
    })
    const results = res.data.map(item => ({
      value: item.title,
      id: item.id
    }))
    searchSuggestions.value = results
    cb(results)
  } catch (error) {
    console.error('获取搜索建议失败:', error)
    cb([])
  }
}

const handleSelect = (item) => {
  router.push({ path: '/movie/' + item.id })
}

const search = () => {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/', query: { search: searchKeyword.value } })
    searchKeyword.value = ''
  }
}

const logout = () => {
  store.dispatch('logout')
  router.push('/')
}

const goToProfile = () => {
  router.push('/profile')
}

onMounted(() => {
  activeIndex.value = router.currentRoute.value.path
})
</script>

<style scoped>
.nav-menu {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  display: flex;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.nav-logo {
  display: flex;
  align-items: center;
  margin-right: 30px;
  font-weight: bold;
  font-size: 18px;
  color: #409eff;
  cursor: pointer;
}

.nav-logo .el-icon {
  margin-right: 10px;
}

.flex-grow {
  flex-grow: 1;
}

.search-input {
  width: 300px;
  margin: 0 20px;
}

.el-menu-item,
.el-sub-menu {
  display: flex;
  align-items: center;
}

.el-menu-item .el-icon,
.el-sub-menu .el-icon {
  margin-right: 5px;
}
</style>