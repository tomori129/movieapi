<!-- src/views/MovieDetail.vue -->
<template>
  <div class="movie-detail" v-loading="loading">
    <el-card v-if="movie.id">
      <template #header>
        <div class="movie-header">
          <h1>{{ movie.title }}</h1>
          <div v-if="isAuthenticated" class="movie-actions">
            <el-button type="primary" @click="editMovie" v-if="isAuthenticated">编辑</el-button>
            <el-button type="danger" @click="deleteMovie" v-if="isAuthenticated">删除</el-button>
          </div>
        </div>
      </template>

      <div class="movie-info">
        <div class="poster" v-if="movie.posterUrl">
          <img :src="movie.posterUrl" :alt="movie.title" @error="handleImageError">
        </div>

        <div class="details">
          <p><strong>导演：</strong>{{ movie.director }}</p>
          <p><strong>上映年份：</strong>{{ movie.releaseDate }}</p>
          <p><strong>时长：</strong>{{ movie.duration }}分钟</p>
          <p><strong>类型：</strong>{{ movie.genre }}</p>
          <p><strong>平均评分：</strong>{{ averageRating?.toFixed(1) || '暂无' }} ({{ ratingCount }}人评价)</p>
          <p>{{ movie.description }}</p>
        </div>
      </div>

      <div class="rating-section" v-if="isAuthenticated">
        <h3>我的评分</h3>
        <el-rate v-model="userRating" :max="10" show-score />
        <el-button
            type="primary"
            @click="submitScore"
            :loading="submitting"
            style="margin-top: 15px"
        >
          提交评分
        </el-button>
      </div>

      <div class="comments-section" style="margin-top: 30px;">
        <h3>评论</h3>
        <div v-if="isAuthenticated" class="add-comment">
          <el-input
              type="textarea"
              v-model="newComment"
              placeholder="添加您的评论..."
              :rows="3"
          ></el-input>
          <el-button
              type="primary"
              @click="submitComment"
              :loading="commentSubmitting"
              style="margin-top: 10px;"
          >
            发布评论
          </el-button>
        </div>

        <div class="comments-list" style="margin-top: 20px;">
          <el-card
              v-for="comment in comments"
              :key="comment.id"
              class="comment-card"
              style="margin-bottom: 15px;"
          >
            <div class="comment-header">
              <span class="comment-author">{{ comment.user?.username }}</span>
              <span class="comment-date">{{ formatDate(comment.createdAt) }}</span>
            </div>
            <div class="comment-content">
              {{ comment.content }}
            </div>
            <div class="comment-actions">
              <el-button type="primary" text @click="likeComment(comment)">
                <el-icon><Star /></el-icon> {{ comment.likeCount }}
              </el-button>
              <el-button
                v-if="comment.user?.id === userId"
                type="danger"
                text
                @click="deleteComment(comment.id)"
                style="margin-left: 10px;"
              >
                删除
              </el-button>
            </div>
          </el-card>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { useStore } from 'vuex'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Star } from '@element-plus/icons-vue'

const store = useStore()
const route = useRoute()
const router = useRouter()
const movie = ref({})
const userRating = ref(0)
const loading = ref(false)
const submitting = ref(false)
const commentSubmitting = ref(false)
const newComment = ref('')
const comments = ref([])

const isAuthenticated = computed(() => store.state.isAuthenticated)
const userId = computed(() => store.state.user?.id)

const averageRating = computed(() => {
  if (movie.value.ratings && movie.value.ratings.length > 0) {
    const sum = movie.value.ratings.reduce((acc, rating) => acc + rating.score, 0)
    return sum / movie.value.ratings.length
  }
  return 0
})

const ratingCount = computed(() => {
  return movie.value.ratings ? movie.value.ratings.length : 0
})

onMounted(async () => {
  await fetchMovie()
  if (isAuthenticated.value) {
    fetchUserRating()
  }
  fetchComments()
})

const fetchMovie = async () => {
  try {
    loading.value = true
    const res = await axios.get(`/api/movies/${route.params.id}`)
    movie.value = res.data || {}
  } catch (error) {
    console.error('获取电影详情失败:', error)
    ElMessage.error('获取电影详情失败')
  } finally {
    loading.value = false
  }
}

const fetchUserRating = async () => {
  try {
    const res = await axios.get('/api/ratings/movie/' + route.params.id)
    if (userId.value) {
      const userRatings = res.data.filter(rating => rating.user && rating.user.id === userId.value)
      if (userRatings.length > 0) {
        userRating.value = userRatings[0].score
      }
    }
  } catch (error) {
    console.error('获取用户评分失败:', error)
  }
}

const fetchComments = async () => {
  try {
    const res = await axios.get('/api/comments/movie/' + route.params.id)
    comments.value = res.data
  } catch (error) {
    console.error('获取评论失败:', error)
  }
}

const submitScore = async () => {
  try {
    submitting.value = true
    await axios.post('/api/ratings', null, {
      params: {
        movieId: movie.value.id,
        score: userRating.value
      }
    })
    ElMessage.success('评分提交成功！')
    fetchMovie() // 刷新电影信息
    fetchUserRating() // 刷新用户评分
  } catch (error) {
    console.error('提交评分失败:', error)
    ElMessage.error('提交评分失败')
  } finally {
    submitting.value = false
  }
}

const submitComment = async () => {
  if (!newComment.value.trim()) {
    ElMessage.warning('评论内容不能为空')
    return
  }

  try {
    commentSubmitting.value = true
    // 修改请求格式，将内容作为请求体发送
    await axios.post('/api/comments', newComment.value, {
      params: {
        movieId: movie.value.id
      },
      headers: {
        'Content-Type': 'text/plain'
      }
    })
    ElMessage.success('评论发布成功！')
    newComment.value = ''
    await fetchComments() // 刷新评论
  } catch (error) {
    console.error('发布评论失败:', error)
    ElMessage.error('发布评论失败: ' + (error.response?.data?.message || '未知错误'))
  } finally {
    commentSubmitting.value = false
  }
}

const deleteComment = async (commentId) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await axios.delete(`/api/comments/${commentId}`)
    ElMessage.success('评论删除成功！')
    await fetchComments() // 刷新评论
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除评论失败:', error)
      ElMessage.error('删除评论失败: ' + (error.response?.data?.message || '未知错误'))
    }
  }
}

const likeComment = async (comment) => {
  // 这里可以实现点赞功能
  ElMessage.info('点赞功能尚未实现')
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString() + ' ' + date.toLocaleTimeString()
}

const editMovie = () => {
  router.push(`/edit-movie/${movie.value.id}`)
}

const deleteMovie = async () => {
  try {
    await ElMessageBox.confirm('确定要删除这部电影吗？', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await axios.delete(`/api/movies/${movie.value.id}`)
    ElMessage.success('电影删除成功！')
    router.push('/')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除电影失败:', error)
      ElMessage.error('删除电影失败')
    }
  }
}

// 处理图片加载错误
const handleImageError = (event) => {
  event.target.src = 'https://fakeimg.pl/300x450/?text=暂无图片&font=noto'
}
</script>

<style scoped>
.movie-detail {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.movie-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.movie-info {
  display: flex;
  gap: 30px;
  margin-bottom: 30px;
}

.poster img {
  max-width: 300px;
  height: 450px;
  object-fit: cover;
}

.details {
  flex: 1;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}

.comment-author {
  font-weight: bold;
}

.comment-date {
  color: #999;
  font-size: 0.9em;
}

.comment-content {
  margin-bottom: 10px;
}
</style>

