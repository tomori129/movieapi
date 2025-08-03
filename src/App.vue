<template>
  <div class="app-container">
    <NavBar />
    <div class="content-wrapper">
      <router-view></router-view>
    </div>
  </div>
</template>

<script setup>
import NavBar from '@/components/NavBar.vue'
import { onMounted } from 'vue'
import { useStore } from 'vuex'

const store = useStore()

onMounted(async () => {
  if (store.state.token) {
    await store.dispatch('fetchCurrentUser')
  }
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif;
  background-color: #f5f7fa;
  color: #333;
}

.app-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

.content-wrapper {
  flex: 1;
  padding-top: 60px; /* 为导航栏留出空间 */
}
</style>