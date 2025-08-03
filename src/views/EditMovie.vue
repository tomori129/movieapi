<template>
  <div class="edit-movie">
    <h2>编辑电影</h2>
    <el-form :model="movieForm" label-width="100px" v-if="movieForm.id">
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
        <el-button type="primary" @click="updateMovie">更新</el-button>
        <el-button type="danger" @click="deleteMovie">删除</el-button>
        <el-button @click="$router.push('/')">取消</el-button>
      </el-form-item>
    </el-form>
    <div v-else class="loading">
      加载中...
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useStore } from 'vuex'

const store = useStore()
const route = useRoute()
const router = useRouter()
const movieForm = ref({
  id: null,
  title: '',
  description: '',
  releaseDate: '',
  posterUrl: '',
  genre: '',
  director: '',
  duration: 90
})

const fetchMovie = async () => {
  try {
    const response = await axios.get(`/api/movies/${route.params.id}`)
    movieForm.value = { ...response.data }
  } catch (error) {
    console.error('获取电影信息失败:', error)
    ElMessage.error('获取电影信息失败')
  }
}

const updateMovie = async () => {
  try {
    await axios.put(`/api/movies/${route.params.id}`, movieForm.value, {
      headers: {
        'Authorization': `Bearer ${store.state.token}`
      }
    })
    ElMessage.success('电影更新成功！')
    router.push(`/movie/${route.params.id}`)
  } catch (error) {
    console.error('更新电影失败:', error)
    ElMessage.error('更新电影失败: ' + (error.response?.data?.message || '未知错误'))
  }
}

const deleteMovie = async () => {
  try {
    await ElMessageBox.confirm('确定要删除这部电影吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await axios.delete(`/api/movies/${route.params.id}`, {
      headers: {
        'Authorization': `Bearer ${store.state.token}`
      }
    })
    ElMessage.success('电影删除成功！')
    router.push('/')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除电影失败:', error)
      ElMessage.error('删除电影失败: ' + (error.response?.data?.message || '未知错误'))
    }
  }
}

onMounted(fetchMovie)
</script>

<style scoped>
.edit-movie {
  max-width: 800px;
  margin: 40px auto;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.loading {
  text-align: center;
  padding: 50px;
  font-size: 16px;
  color: #666;
}
</style>
