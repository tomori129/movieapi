NEW_FILE_CODE
# 电影评分系统

这是一个基于Spring Boot和Vue.js的电影评分系统。

## 功能特性

- 用户注册和登录
- 电影信息管理（增删改查）
- 电影评分功能
- 电影评论功能
- 多条件搜索和筛选
- 响应式设计

## 技术栈

### 后端
- Spring Boot
- Spring Security (JWT认证)
- Spring Data JPA
- H2 Database
- Maven

### 前端
- Vue.js 3
- Vuex
- Vue Router
- Element Plus
- Axios

## 运行项目

### 后端

1. 确保已安装Java 8+和Maven
2. 在项目根目录下运行： mvn spring-boot:run
3. 后端服务将在 `http://localhost:8081` 启动（如果使用8081端口）

### 前端

1. 确保已安装Node.js和npm
2. 安装依赖：npm install
3. 启动开发服务器：npm run dev
4. 前端将在 `http://localhost:5173` 启动

## 测试账户

- 用户名: testuser
- 密码: password123

## API文档

访问 `http://localhost:8081/swagger-ui.html` 查看API文档

## 许可证

MIT License
   