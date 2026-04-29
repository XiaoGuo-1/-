# 舒尔特表格训练应用 - 项目规格文档

## 1. 项目概述

**项目名称**: Schulte Table Training App (舒尔特方格训练)

**项目类型**: Web应用 + 微信小程序

**核心功能**: 舒尔特方格是一种常用的注意力训练工具，用户需要在5x5或更大的方格中按顺序1-25点击所有数字，记录完成时间来评估注意力水平。

**目标用户**: 
- 学生群体（提高专注力）
- 职场人士（缓解工作疲劳）
- 老年人（预防老年痴呆）

---

## 2. 技术栈选择

### 前端（Web + 微信小程序）
- **框架**: Vue 3 + uni-app（同时支持Web和微信小程序）
- **UI组件**: uView UI 或 自定义组件
- **状态管理**: Pinia
- **网络请求**: uni.request

### 后端
- **框架**: Spring Boot 3.x (Java)
- **数据库**: MySQL 8.0
- **ORM**: MyBatis-Plus
- **接口风格**: RESTful API

### 部署
- **容器**: Docker + Docker Compose
- **CI/CD**: GitHub Actions

---

## 3. 功能模块

### 3.1 用户模块
- [ ] 用户注册/登录（手机号+验证码）
- [ ] 用户信息管理
- [ ] 历史记录查询

### 3.2 训练模块
- [ ] 舒尔特方格5x5、6x6、7x7、8x8四种模式
- [ ] 随机打乱数字位置
- [ ] 计时功能（毫秒级）
- [ ] 实时显示当前点击数字

### 3.3 成绩模块
- [ ] 记录每次训练成绩（用时、正确率）
- [ ] 历史成绩列表
- [ ] 成绩统计（平均分、最高分）

---

## 4. 数据库设计

### users 表（用户）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| phone | VARCHAR(20) | 手机号 |
| nickname | VARCHAR(50) | 昵称 |
| avatar | VARCHAR(255) | 头像URL |
| created_at | DATETIME | 创建时间 |
| updated_at | DATETIME | 更新时间 |

### scores 表（训练成绩）
| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键 |
| user_id | BIGINT | 用户ID |
| grid_size | INT | 方格大小(5/6/7/8) |
| time_used | BIGINT | 用时(毫秒) |
| created_at | DATETIME | 训练时间 |

---

## 5. 界面设计

### Web端
- 首页：训练入口、排行榜入口、个人中心入口
- 训练页：方格区域、计时器、控制按钮
- 成绩页：历史成绩列表、统计图表

### 微信小程序
- 底部TabBar：训练、我的
- 训练页：全屏方格、悬浮计时器

---

## 6. API接口设计

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/user/login | POST | 用户登录 |
| /api/user/register | POST | 用户注册 |
| /api/user/info | GET | 获取用户信息 |
| /api/score/save | POST | 保存成绩 |
| /api/score/list | GET | 获取成绩列表 |
| /api/score/stats | GET | 获取成绩统计 |
