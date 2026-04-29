# 舒尔特方格训练应用 - 完整开发指南

## 目录
1. [项目概述](#1-项目概述)
2. [技术栈](#2-技术栈)
3. [环境准备](#3-环境准备)
4. [项目结构](#4-项目结构)
5. [本地开发运行](#5-本地开发运行)
6. [数据库配置](#6-数据库配置)
7. [前后端联调](#7-前后端联调)
8. [微信小程序部署](#8-微信小程序部署)
9. [Docker部署](#9-docker部署)
10. [CI/CD配置](#10-cicd配置)

---

## 1. 项目概述

**舒尔特方格（Schulte Table）** 是一种经典的注意力训练工具，通过按顺序点击数字来评估和提升专注力。

### 功能特性
- 多种难度选择（5×5、6×6、7×7、8×8）
- 毫秒级计时
- 用户登录/注册
- 成绩记录与统计

---

## 2. 技术栈

### 前端
| 技术 | 版本 | 说明 |
|------|------|------|
| Vue 3 | 3.4+ | 主流前端框架 |
| uni-app | 3.0+ | 跨端框架（支持Web+微信小程序） |
| Pinia | 2.1+ | 状态管理 |

### 后端
| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 17 | LTS版本 |
| Spring Boot | 3.2 | 主流后端框架 |
| MyBatis-Plus | 3.5+ | ORM框架 |
| MySQL | 8.0 | 关系型数据库 |
| JWT | 0.12+ | 身份认证 |

### 部署
| 技术 | 说明 |
|------|------|
| Docker | 容器化 |
| Docker Compose | 服务编排 |
| Nginx | 反向代理 |
| GitHub Actions | CI/CD |

---

## 3. 环境准备

### 3.1 必须安装的软件

#### Windows用户
| 软件 | 下载地址 | 说明 |
|------|----------|------|
| **JDK 17** | https://adoptium.net/ | Java开发环境 |
| **Maven** | https://maven.apache.org/ | Java项目管理 |
| **Node.js 20** | https://nodejs.org/ | 前端运行环境 |
| **HBuilderX** | https://www.dcloud.io/ | uni-app开发IDE |
| **MySQL 8.0** | https://www.mysql.com/ | 数据库 |
| **Docker Desktop** | https://www.docker.com/ | 容器平台 |

#### 推荐IDE
- **前端**: HBuilderX（uni-app官方推荐）或 VS Code
- **后端**: IDEA（功能强大）或 VS Code

### 3.2 安装步骤

#### 安装JDK 17
```bash
# 验证安装
java -version

# 设置环境变量（Windows）
# 右键"此电脑" -> 属性 -> 高级系统设置 -> 环境变量
# 新建 JAVA_HOME = C:\Program Files\Eclipse Adoptium\jdk-17
# 编辑 Path 添加 %JAVA_HOME%\bin
```

#### 安装Node.js 20
```bash
# 验证安装
node -v   # 应该显示 v20.x.x
npm -v    # 应该显示 10.x.x
```

#### 安装MySQL 8.0
```bash
# Windows推荐使用MySQL Installer
# 下载: https://dev.mysql.com/downloads/installer/
# 安装时设置root密码为: root
```

#### 安装Docker Desktop
```bash
# 下载: https://www.docker.com/products/docker-desktop/
# 安装后启动，验证
docker -v
docker-compose -v
```

---

## 4. 项目结构

```
schulte-table/
├── frontend/                 # 前端项目（uni-app）
│   ├── src/
│   │   ├── api/             # API接口
│   │   ├── pages/          # 页面组件
│   │   ├── store/          # 状态管理
│   │   ├── App.vue         # 根组件
│   │   └── main.js         # 入口文件
│   ├── package.json        # 依赖配置
│   └── vite.config.js     # Vite配置
│
├── backend/                  # 后端项目（Spring Boot）
│   ├── src/main/java/
│   │   └── com/schulte/
│   │       ├── controller/ # 控制器
│   │       ├── service/    # 业务逻辑
│   │       ├── mapper/     # 数据访问
│   │       ├── entity/     # 实体类
│   │       └── util/        # 工具类
│   ├── src/main/resources/
│   │   └── application.yml # 配置文件
│   └── pom.xml             # Maven配置
│
├── database/                 # 数据库脚本
│   └── schulte_db.sql
│
├── docker/                   # Docker配置
│   ├── docker-compose.yml
│   ├── nginx.conf
│   ├── init.sql
│   └── backend/Dockerfile
│
└── .github/workflows/       # CI/CD配置
    └── deploy.yml
```

---

## 5. 本地开发运行

### 5.1 启动MySQL数据库

#### 方式一：直接安装MySQL
```bash
# 登录MySQL
mysql -u root -p

# 执行数据库脚本
source C:/Users/25802/CodeBuddy/20260325142949/database/schulte_db.sql
```

#### 方式二：使用Docker启动MySQL
```bash
# 拉取MySQL镜像
docker pull mysql:8.0

# 启动MySQL容器
docker run -d \
  --name schulte-mysql \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_DATABASE=schulte_db \
  -p 3306:3306 \
  mysql:8.0

# 进入容器执行SQL
docker exec -i schulte-mysql mysql -uroot -proot < database/schulte_db.sql
```

### 5.2 启动后端服务

#### 使用IDEA
1. 打开 `backend` 文件夹
2. IDEA会自动识别为Maven项目
3. 等待依赖下载完成
4. 右键 `SchulteApplication.java` -> Run

#### 使用命令行
```bash
cd backend

# 方式1: 直接运行
mvn spring-boot:run

# 方式2: 先打包再运行
mvn clean package
java -jar target/schulte-table-1.0.0.jar
```

**后端启动成功标志：**
```
Started SchulteApplication in X seconds
```

### 5.3 启动前端服务

#### 使用HBuilderX（推荐）
1. 打开HBuilderX
2. 文件 -> 导入 -> 从本地目录导入
3. 选择 `frontend` 文件夹
4. 右键 `frontend` -> 运行到 -> 运行浏览器

#### 使用VS Code
```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

#### 使用命令行
```bash
cd frontend

# 安装依赖
npm install

# 构建项目
npm run build
```

---

## 6. 数据库配置

### 6.1 创建数据库
```sql
-- 登录MySQL后执行
CREATE DATABASE schulte_db DEFAULT CHARACTER SET utf8mb4;
USE schulte_db;
```

### 6.2 执行初始化脚本
```bash
# 方式1: 命令行
mysql -u root -p schulte_db < database/schulte_db.sql

# 方式2: MySQL命令行
SOURCE C:/Users/25802/CodeBuddy/20260325142949/database/schulte_db.sql
```

### 6.3 数据库表说明

#### users表（用户）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| phone | VARCHAR(20) | 手机号（唯一） |
| nickname | VARCHAR(50) | 昵称 |
| avatar | VARCHAR(255) | 头像 |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

#### scores表（成绩）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| user_id | BIGINT | 用户ID |
| grid_size | INT | 方格大小(5/6/7/8) |
| time_used | BIGINT | 用时(毫秒) |
| created_at | DATETIME | 训练时间 |

---

## 7. 前后端联调

### 7.1 配置API地址

前端需要配置后端API地址，修改 `frontend/src/api/index.js`：
```javascript
const BASE_URL = 'http://localhost:8080/api'
```

### 7.2 解决跨域问题

后端已配置CORS，允许跨域请求。如果遇到问题，检查后端Controller是否有 `@CrossOrigin` 注解。

### 7.3 验证接口

启动前后端后，测试以下接口：

| 接口 | 方法 | 地址 | 说明 |
|------|------|------|------|
| 发送验证码 | POST | /api/user/sendCode | body: {phone: "13800138000"} |
| 用户登录 | POST | /api/user/login | body: {phone, code} |
| 获取用户信息 | GET | /api/user/info | header: Authorization: Bearer \<token\> |
| 保存成绩 | POST | /api/score/save | body: {gridSize: 5, timeUsed: 30000} |
| 获取成绩列表 | GET | /api/score/list | header: Authorization |
| 获取成绩统计 | GET | /api/score/stats | header: Authorization |

---

## 8. 微信小程序部署

### 8.1 微信小程序开发流程

```
注册小程序 -> 创建项目 -> 开发 -> 提交审核 -> 发布
```

### 8.2 注册小程序
1. 访问 https://mp.weixin.qq.com/
2. 使用微信扫码注册
3. 选择"小程序"类型
4. 填写基本信息

### 8.3 uni-app开发微信小程序

uni-app支持一套代码同时编译到Web、iOS、Android和微信小程序。

#### 在HBuilderX中运行到微信小程序
1. 下载并安装微信开发者工具：https://developers.weixin.qq.com/miniprogram/dev/devtools/download.html
2. 在HBuilderX中：运行 -> 运行到小程序模拟器 -> 微信开发者工具

#### 发行微信小程序
1. 在HBuilderX中：发行 -> 发行小程序 -> 微信小程序
2. 填写小程序AppID
3. 构建完成后会在 `frontend/dist/build/mp-weixin` 生成小程序代码
4. 用微信开发者工具打开该目录，上传代码

### 8.4 小程序配置

修改 `frontend/src/manifest.json`：
```json
{
  "mp-weixin": {
    "appid": "你的小程序AppID",
    "setting": {
      "urlCheck": false
    }
  }
}
```

---

## 9. Docker部署

### 9.1 安装Docker

#### Windows安装Docker Desktop
1. 下载 Docker Desktop：https://www.docker.com/products/docker-desktop
2. 双击安装包，按提示完成安装
3. 启动Docker Desktop
4. 验证安装：
```bash
docker --version
docker-compose --version
```

### 9.2 Docker常用命令

```bash
# 查看Docker版本
docker --version
docker-compose --version

# 拉取镜像
docker pull mysql:8.0

# 构建并启动所有服务
docker-compose up -d

# 查看运行中的容器
docker ps

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down

# 重新构建并启动
docker-compose up -d --build

# 进入容器
docker exec -it container_name bash
```

### 9.3 使用Docker部署本项目

#### 步骤1: 准备环境
确保Docker Desktop已启动

#### 步骤2: 进入Docker目录
```bash
cd C:/Users/25802/CodeBuddy/20260325142949/docker
```

#### 步骤3: 构建并启动服务
```bash
# 首次构建（自动构建前端和后端）
docker-compose up -d --build

# 后续启动（不需要重新构建）
docker-compose up -d
```

#### 步骤4: 验证服务
```bash
# 查看容器状态
docker ps

# 查看日志
docker-compose logs -f

# 测试后端API
curl http://localhost:8080/api/user/sendCode
```

#### 步骤5: 访问应用
- 前端：http://localhost
- 后端API：http://localhost:8080/api

### 9.4 Docker部署结构

```
┌─────────────────────────────────────────┐
│              Nginx (80)                 │
│  ┌──────────────────────────────────┐  │
│  │      前端静态资源                 │  │
│  │      /api -> 后端(8080)           │  │
│  └──────────────────────────────────┘  │
└─────────────────────────────────────────┘
                   │
        ┌──────────┴──────────┐
        ▼                     ▼
┌───────────────┐    ┌───────────────┐
│ Spring Boot   │    │    MySQL      │
│   (8080)      │    │    (3306)     │
└───────────────┘    └───────────────┘
```

---

## 10. CI/CD配置

### 10.1 GitHub Actions

本项目已配置GitHub Actions自动化部署，文件位于 `.github/workflows/deploy.yml`。

### 10.2 部署步骤

#### 步骤1: 推送代码到GitHub
```bash
git init
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/你的用户名/schulte-table.git
git push -u origin main
```

#### 步骤2: 配置服务器密钥
在GitHub仓库设置中添加Secrets：
1. 进入仓库 -> Settings -> Secrets and variables -> Actions
2. 添加以下密钥：
   - `HOST`: 服务器IP
   - `USERNAME`: 服务器用户名
   - `PASSWORD`: 服务器密码

#### 步骤3: 自动部署
每次push到main分支会自动触发部署流程：
1. 构建后端
2. 构建前端
3. 部署到服务器

### 10.3 手动部署（非CI/CD）

如果不想使用GitHub Actions，可以手动部署：

```bash
# 1. 打包后端
cd backend
mvn clean package -DskipTests

# 2. 构建前端
cd ../frontend
npm install
npm run build

# 3. 复制到服务器
scp -r backend/target/*.jar user@server:/opt/schulte-app/
scp -r frontend/dist user@server:/opt/schulte-app/docker/frontend/

# 4. 在服务器上启动
cd /opt/schulte-app
docker-compose up -d --build
```

---

## 常见问题

### Q1: 后端启动失败，端口被占用
```bash
# 查看8080端口占用
netstat -ano | findstr 8080

# 结束占用进程
taskkill /PID <进程ID> /F
```

### Q2: MySQL连接失败
1. 确认MySQL服务已启动
2. 检查 `application.yml` 中的数据库配置
3. 确认数据库和用户名密码正确

### Q3: 前端请求不到后端
1. 确认后端服务已启动
2. 检查前端API地址配置
3. 如果使用Docker，确认网络配置

### Q4: Docker容器无法启动
```bash
# 查看容器日志
docker-compose logs

# 重新构建
docker-compose build --no-cache
docker-compose up -d
```

---

## 相关资源链接

| 资源 | 链接 |
|------|------|
| Vue 3 文档 | https://vuejs.org/ |
| uni-app 文档 | https://uniapp.dcloud.net.cn/ |
| Spring Boot 文档 | https://spring.io/projects/spring-boot/ |
| MyBatis-Plus 文档 | https://baomidou.com/ |
| Docker 文档 | https://docs.docker.com/ |
| 微信小程序文档 | https://developers.weixin.qq.com/miniprogram/dev/ |

---

**文档版本**: 1.0.0  
**最后更新**: 2024年
