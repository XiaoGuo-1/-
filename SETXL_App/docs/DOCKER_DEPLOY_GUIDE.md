# Docker部署详细指南（小白专用）- 完整版

## 0. 基础说明

### 0.1 你的软件环境
- Docker Desktop（桌面版）
- VS Code（代码编辑器）
- MySQL 8.0（已安装）

### 0.2 项目文件夹可以移动吗？
**可以！** 项目文件夹可以放在任何位置，但：
- 移动后需要修改本文档中的路径
- 建议放在一个**不含中文和空格**的路径下
- 推荐放在：`D:\schulte-project\` 或 `C:\project\schulte-table\`

### 0.3 命令要在哪里执行？
所有命令都在 **PowerShell** 或 **CMD** 中执行，不是VSCode的终端！

**推荐：按 Win+X → 选择 "Windows PowerShell (管理员)"**

---

## 重要：移动项目文件夹

### 推荐操作：把项目移到D盘

1. 在D盘根目录新建一个文件夹：`D:\schulte-project`
2. 把整个 `20260325142949` 文件夹复制或移动到 `D:\schulte-project\schulte-table`

**移动后的完整路径变成：**
```
D:\schulte-project\schulte-table\
```

后面所有命令都基于这个新路径！

---

## 第一步：在Docker中创建MySQL数据库

### 1.1 打开PowerShell

按 **Win+X** → 选择 **Windows PowerShell (管理员)**

### 1.2 切换到项目目录

```powershell
cd D:\schulte-project\schulte-table
```

### 1.3 拉取MySQL镜像

```powershell
docker pull mysql:8.0
```

### 1.4 创建并启动MySQL容器（复制下面的命令到PowerShell执行）

```powershell
docker run -d --name schulte-mysql -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=schulte_db -p 3306:3306 mysql:8.0
```

### 1.5 等待MySQL启动（约30秒）

查看容器状态：
```powershell
docker ps
```

看到 `schulte-mysql` 的 `STATUS` 是 `Up` 就OK了。

### 1.6 初始化数据库表

```powershell
docker cp "D:\schulte-project\schulte-table\database\schulte_db.sql" schulte-mysql:/schulte_db.sql
```

然后执行：
```powershell
docker exec -i schulte-mysql mysql -uroot -proot < schulte_db.sql
```

### 1.7 验证数据库

```powershell
docker exec -it schulte-mysql mysql -uroot -proot -e "SHOW DATABASES;"
```

如果看到 `schulte_db`，成功！

---

## 第二步：打包并启动后端

### 2.1 进入后端目录

```powershell
cd D:\schulte-project\schulte-table\backend
```

### 2.2 打包成jar文件（第一次可能需要3-5分钟下载依赖）

```powershell
mvn clean package -DskipTests
```

看到 `BUILD SUCCESS` 就成功了！

### 2.3 创建Dockerfile

在 `D:\schulte-project\schulte-table\docker\backend\` 文件夹下创建 `Dockerfile`：

**文件路径：** `D:\schulte-project\schulte-table\docker\backend\Dockerfile`

```dockerfile
# 后端Dockerfile
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# 这里的路径要改成你实际的jar包位置
COPY D:/schulte-project/schulte-table/backend/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
```

### 2.4 构建后端镜像

```powershell
cd D:\schulte-project\schulte-table\docker
docker build -t schulte-backend:latest -f backend/Dockerfile .
```

### 2.5 启动后端容器

```powershell
docker network create schulte-network

docker run -d --name schulte-backend --network schulte-network -e SPRING_DATASOURCE_URL=jdbc:mysql://schulte-mysql:3306/schulte_db?useUnicode=true -e SPRING_DATASOURCE_USERNAME=root -e SPRING_DATASOURCE_PASSWORD=root -p 8080:8080 schulte-backend:latest
```

### 2.6 验证后端启动成功

```powershell
docker ps
```

### 2.7 测试API

```powershell
curl http://localhost:8080/api/user/sendCode -X POST -H "Content-Type: application/json" -d "{\"phone\":\"13800138000\"}"
```

返回 `{"code":200,"message":"验证码已发送"}` 就成功！

---

## 第三步：前端部署（两种方式）

### 方式一：用HBuilderX运行前端（推荐开发用）

**不需要Docker，直接运行：**

1. 下载安装 **HBuilderX**：https://www.dcloud.io/
2. 打开HBuilderX
3. 文件 → 导入 → 从本地目录导入
4. 选择 `D:\schulte-project\schulte-table\frontend`
5. 右键 frontend → 运行到 → 运行浏览器

这就是前端开发的标准方式，**不需要Docker**。

---

### 方式二：用Docker运行前端Web

如果你想让前端也跑在Docker里：

#### 3.1 先构建前端

```powershell
cd D:\schulte-project\schulte-table\frontend
npm install
npm run build
```

#### 3.2 创建nginx.conf

在 `D:\schulte-project\schulte-table\docker\` 下创建 `nginx.conf`：

```nginx
server {
    listen 80;
    server_name localhost;

    location / {
        root /usr/share/nginx/html;
        index index.html;
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://schulte-backend:8080/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

#### 3.3 启动前端Nginx容器

```powershell
docker run -d --name schulte-frontend --network schulte-network -p 80:80 -v D:/schulte-project/schulte-table/frontend/dist:/usr/share/nginx/html -v D:/schulte-project/schulte-table/docker/nginx.conf:/etc/nginx/conf.d/default.conf nginx:alpine
```

---

## 总结：什么时候用什么

| 场景 | 用什么 | 需要Docker吗 |
|------|--------|--------------|
| 本地开发调试 | HBuilderX + 后端API | 后端需要 |
| 正式部署Web版 | Docker一键部署 | 前后端都需要 |
| 微信小程序 | HBuilderX发行 | 不需要Docker |
| VSCode写代码 | VSCode | 只是编辑器，不需要 |

---

## VSCode的作用

**VSCode只是写代码的编辑器，不需要部署到Docker！**

- 用VSCode打开项目文件夹查看和编辑代码
- 用PowerShell执行Docker命令
- 用HBuilderX运行和发行前端

---

## 一键启动脚本

在 `D:\schulte-project\schulte-table\docker\` 下创建 `start.bat`：

```bat
@echo off
echo ==============================
echo   舒尔特方格 启动脚本
echo ==============================

echo.
echo [1/3] 启动MySQL...
docker start schulte-mysql

echo.
echo [2/3] 启动后端...
docker start schulte-backend

echo.
echo [3/3] 启动前端...
docker start schulte-frontend

echo.
echo ==============================
echo   启动完成！
echo   后端API: http://localhost:8080
echo   前端页面: http://localhost
echo ==============================

pause
```

---

## 常见问题

### Q: 路径中含有中文/空格怎么办？
**建议：** 把项目移到纯英文路径，如 `D:\schulte-project\schulte-table`

### Q: 端口被占用？
```powershell
# 查看8080端口占用
netstat -ano | findstr 8080

# 关闭占用进程
taskkill /PID <进程ID> /F
```

### Q: Docker容器启动失败？
```powershell
# 查看错误日志
docker logs schulte-backend
docker logs schulte-mysql
```

### Q: 想全部重置？
```powershell
docker stop schulte-mysql schulte-backend schulte-frontend
docker rm schulte-mysql schulte-backend schulte-frontend
docker rmi schulte-backend:latest
```

然后重新按文档步骤来。

---

## 最终访问地址

全部启动成功后：
- **前端页面**: http://localhost
- **后端API**: http://localhost:8080
