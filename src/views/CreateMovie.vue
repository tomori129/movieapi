<template>
  <div class="create-movie">
    <h2>添加新电影</h2>
    <el-form :model="movieForm" label-width="100px">
      <el-form-item label="电影标题" required>
        <el-input v-model="movieForm.title" placeholder="请输入电影标题"></el-input>
      </el-form-item>
      <el-form-item label="描述">
        <el-input
            v-model="movieForm.description"
            type="textarea"
            placeholder="请输入电影描述"
            :autosize="{ minRows: 3 }"
        ></el-input>
      </el-form-item>
      <el-form-item label="上映年份">
        <el-input v-model="movieForm.releaseDate" placeholder="请输入上映年份"></el-input>
      </el-form-item>
      <el-form-item label="海报URL">
        <el-input v-model="movieForm.posterUrl" placeholder="请输入海报URL"></el-input>
      </el-form-item>
      <el-form-item label="类型">
        <el-input v-model="movieForm.genre" placeholder="请输入电影类型"></el-input>
      </el-form-item>
      <el-form-item label="导演">
        <el-input v-model="movieForm.director" placeholder="请输入导演姓名"></el-input>
      </el-form-item>
      <el-form-item label="时长(分钟)">
        <el-input-number v-model="movieForm.duration" :min="1"></el-input-number>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="submitMovie">提交</el-button>
        <el-button @click="$router.push('/')">取消</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useStore } from 'vuex'

const store = useStore()
const router = useRouter()
const movieForm = ref({
  title: '',
  description: '',
  releaseDate: '',
  posterUrl: '',
  genre: '',
  director: '',
  duration: 90
})

const submitMovie = async () => {
  try {
    // 确保用户已登录
    if (!store.state.isAuthenticated) {
      ElMessage.warning('请先登录后再添加电影')
      router.push('/login')
      return
    }

    // 添加认证头
    const config = {
      headers: {
        Authorization: `Bearer ${store.state.token}`
      }
    }

    await axios.post('/api/movies', movieForm.value, config)
    ElMessage.success('电影添加成功！')
    router.push('/')
  } catch (error) {
    console.error('添加电影失败:', error)
    ElMessage.error('添加电影失败: ' + (error.response?.data?.message || '未知错误'))
  }
}
</script>

<style scoped>
.create-movie {
  max-width: 800px;
  margin: 40px auto;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
</style>