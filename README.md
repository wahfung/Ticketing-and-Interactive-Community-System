# 漫展票务与互动社区系统

基于 **Vue 3 + Spring Boot** 技术栈开发的全栈漫展票务与社区交流平台。

## 技术栈

### 后端 (Backend)
- **框架**: Spring Boot 3.2.0
- **ORM**: Spring Data JPA
- **安全**: Spring Security + JWT
- **数据库**: MySQL 8.0
- **构建**: Maven

### 前端 (Frontend)
- **框架**: Vue 3.4 + Composition API
- **路由**: Vue Router 4
- **状态管理**: Pinia
- **UI组件**: Element Plus
- **构建**: Vite 5
- **HTTP**: Axios

## 功能模块

### 🎫 票务系统
- 漫展活动浏览与筛选（全部/即将开始/进行中/已结束）
- 漫展详情展示（活动介绍、亮点、票价）
- 在线购票与订单管理
- 订单支付模拟

### 👥 互动社区
- 帖子发布与浏览
- 分类筛选（Cosplay/攻略/摄影/手办/Vocaloid）
- 评论与点赞互动
- 热门话题与活跃用户展示

### 👤 用户系统
- 用户注册与登录
- 个人资料管理
- 我的帖子与订单查看

## 数据库配置

```yaml
# MySQL 8.0
数据库名: manzhan
用户名: root
密码: jsj123
端口: 3306
```

## 项目结构

```
repo/
├── backend/                    # Spring Boot 后端
│   ├── pom.xml                # Maven 配置
│   └── src/main/
│       ├── java/com/manzhan/
│       │   ├── ManzhanApplication.java
│       │   ├── config/        # 安全配置
│       │   ├── controller/    # REST API 控制器
│       │   ├── entity/        # 实体类
│       │   ├── repository/    # 数据访问层
│       │   └── service/       # 业务逻辑层
│       └── resources/
│           ├── application.yml
│           └── init.sql       # 数据库初始化脚本
├── frontend/                   # Vue 3 前端
│   ├── package.json
│   ├── vite.config.js
│   ├── index.html
│   └── src/
│       ├── main.js
│       ├── App.vue
│       ├── router/            # 路由配置
│       ├── stores/            # Pinia 状态管理
│       ├── views/             # 页面组件
│       └── assets/css/        # 全局样式
└── README.md
```

## 本地启动

#### 1. 初始化数据库
```bash
mysql -u root -pjsj123 < backend/src/main/resources/init.sql
```

#### 2. 启动后端
```bash
cd backend
mvn spring-boot:run
```

#### 3. 启动前端
```bash
cd frontend
npm install
npm run dev
```

#### 4. 访问应用
- 前端: http://localhost:5173
- 后端API: http://localhost:8080/api

## 测试账号
| 用户名 | 密码 | 昵称 |
|--------|------|------|
| coser_sakura | 123456 | 樱花酱 |
| anime_master | 123456 | 动漫大师 |
| cosplay_queen | 123456 | Cos女王 |

## UI设计

采用 **暗色主题 + 玻璃拟态 (Glassmorphism)** 设计风格：
- 主色调: #e94560 (漫展红)
- 背景渐变: #1a1a2e → #16213e → #0f3460
- 卡片效果: 磨砂玻璃 + 微光边框
- 动画效果: 悬浮上升 + 渐入动画
