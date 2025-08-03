<template>
  <div class="home-container">
    <h1 class="page-title">电影列表</h1>

    <!-- 搜索和筛选区域 -->
    <el-card class="search-filter-card" style="margin-bottom: 20px;">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-input
            v-model="searchQuery"
            placeholder="搜索电影标题或描述..."
            clearable
            @keyup.enter="searchMovies"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-col>
        <el-col :span="12">
          <el-button type="primary" @click="searchMovies">搜索</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 15px;">
        <el-col :span="6">
          <el-select
            v-model="selectedGenre"
            placeholder="类型"
            clearable
            filterable
            @change="searchMovies"
          >
            <el-option
              v-for="genre in genres"
              :key="genre"
              :label="genre"
              :value="genre"
            />
          </el-select>
        </el-col>

        <el-col :span="6">
          <el-select
            v-model="selectedYear"
            placeholder="年份"
            clearable
            filterable
            @change="searchMovies"
          >
            <el-option
              v-for="year in years"
              :key="year"
              :label="year"
              :value="year"
            />
          </el-select>
        </el-col>

        <el-col :span="6">
          <el-select
            v-model="selectedDirector"
            placeholder="导演"
            clearable
            filterable
            @change="searchMovies"
          >
            <el-option
              v-for="director in directors"
              :key="director"
              :label="director"
              :value="director"
            />
          </el-select>
        </el-col>

        <el-col :span="6">
          <el-select
            v-model="sortBy"
            placeholder="排序"
            @change="searchMovies"
          >
            <el-option label="标题 (A-Z)" value="title,asc" />
            <el-option label="标题 (Z-A)" value="title,desc" />
            <el-option label="年份 (新到旧)" value="releaseDate,desc" />
            <el-option label="年份 (旧到新)" value="releaseDate,asc" />
          </el-select>
        </el-col>
      </el-row>
    </el-card>

    <div v-if="movies.length === 0 && !loading" class="empty-state">
      <el-empty description="没有找到电影数据">
        <el-button type="primary" @click="fetchMovies">重新加载</el-button>
      </el-empty>
    </div>

    <el-row :gutter="20" v-else>
      <el-col
          v-for="movie in movies"
          :key="movie.id"
          :xs="24" :sm="12" :md="8" :lg="6"
          class="movie-col"
      >
        <el-card class="movie-card">
          <div class="movie-poster" v-if="movie.posterUrl">
            <img :src="movie.posterUrl" :alt="movie.title" @error="handleImageError" />
          </div>
          <h3>{{ movie.title }}</h3>
          <p class="movie-description">{{ movie.description }}</p>
          <p>上映年份: {{ movie.releaseDate }}</p>
          <p>类型: {{ movie.genre }}</p>
          <p>导演: {{ movie.director }}</p>
          <div class="card-actions">
            <router-link :to="'/movie/' + movie.id">
              <el-button type="primary" size="small">查看详情</el-button>
            </router-link>
            <router-link v-if="isAuthenticated" :to="'/edit-movie/' + movie.id">
              <el-button type="success" size="small" style="margin-left: 10px;">编辑</el-button>
            </router-link>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 分页 -->
    <div class="pagination-container" v-if="totalPages > 1">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <div v-if="loading" class="loading-state">
      <el-icon :size="30" class="is-loading"><Loading /></el-icon>
      <p>加载中...</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage, ElIcon } from 'element-plus'
import { Loading, Search } from '@element-plus/icons-vue'
import { useStore } from 'vuex'

const store = useStore()
const movies = ref([])
const loading = ref(true)
const route = useRoute()
const router = useRouter()

// 分页相关
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const totalPages = ref(0)

// 搜索和筛选相关
const searchQuery = ref('')
const selectedGenre = ref('')
const selectedYear = ref('')
const selectedDirector = ref('')
const sortBy = ref('title,asc')
const genres = ref([])
const years = ref([])
const directors = ref([])

const isAuthenticated = computed(() => store.state.isAuthenticated)

// 处理图片加载错误
const handleImageError = (event) => {
  event.target.src = 'https://fakeimg.pl/300x450/?text=暂无图片&font=noto'
}

const fetchMovies = async () => {
  try {
    loading.value = true
    const [sortByField, sortDirection] = sortBy.value.split(',')

    const res = await axios.get('/api/movies', {
      params: {
        page: currentPage.value - 1,
        size: pageSize.value,
        search: searchQuery.value,
        genre: selectedGenre.value,
        releaseDate: selectedYear.value,
        director: selectedDirector.value,
        sortBy: sortByField,
        sortDirection: sortDirection
      }
    })

    movies.value = res.data.items || []
    total.value = res.data.total
    currentPage.value = res.data.currentPage + 1
    totalPages.value = res.data.totalPages
  } catch (error) {
    console.error('获取电影列表失败:', error)
    ElMessage.error('获取电影列表失败')
  } finally {
    loading.value = false
  }
}

const fetchFilters = async () => {
  try {
    const [genresRes, yearsRes, directorsRes] = await Promise.all([
      axios.get('/api/movies/genres'),
      axios.get('/api/movies/years'),
      axios.get('/api/movies/directors')
    ])

    genres.value = genresRes.data
    years.value = yearsRes.data
    directors.value = directorsRes.data
  } catch (error) {
    console.error('获取筛选条件失败:', error)
  }
}

const searchMovies = () => {
  currentPage.value = 1
  fetchMovies()
}

const resetFilters = () => {
  searchQuery.value = ''
  selectedGenre.value = ''
  selectedYear.value = ''
  selectedDirector.value = ''
  sortBy.value = 'title,asc'
  currentPage.value = 1
  fetchMovies()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  fetchMovies()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  fetchMovies()
}

// 监听路由变化
watch(
  () => route.query,
  () => {
    // 从路由查询参数恢复搜索条件
    searchQuery.value = route.query.search || ''
    selectedGenre.value = route.query.genre || ''
    selectedYear.value = route.query.releaseDate || ''
    selectedDirector.value = route.query.director || ''
    sortBy.value = route.query.sortBy ? `${route.query.sortBy},${route.query.sortDirection || 'asc'}` : 'title,asc'
    currentPage.value = parseInt(route.query.page) || 1
    pageSize.value = parseInt(route.query.size) || 10
    fetchMovies()
  },
  { immediate: true }
)

onMounted(() => {
  fetchFilters()
})
</script>

<style scoped>
.home-container {
  padding: 20px;
}

.page-title {
  text-align: center;
  margin-bottom: 30px;
}

.search-filter-card {
  background-color: #fff;
}

.movie-col {
  margin-bottom: 20px;
}

.movie-card {
  height: 100%;
  padding: 15px;
}

.movie-card .movie-poster img {
  width: 100%;
  height: 200px;
  object-fit: cover;
  border-radius: 4px;
}

.movie-description {
  height: 60px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
}

.card-actions {
  margin-top: 15px;
  display: flex;
  justify-content: space-between;
}

.empty-state, .loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 300px;
}

.loading-state {
  margin-top: 50px;
}

.is-loading {
  animation: rotating 2s linear infinite;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

@keyframes rotating {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}
</style>