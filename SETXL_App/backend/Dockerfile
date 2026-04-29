# Dockerfile - 后端服务容器化配置
# 将 Spring Boot 应用打包成 Docker 镜像

# 1. 基于Maven镜像构建（构建阶段）
FROM maven:3.9-eclipse-temurin-17 AS builder

# 2. 设置工作目录
WORKDIR /app

# 3. 复制pom.xml和源代码
COPY pom.xml .
COPY src ./src

# 4. 构建项目（跳过测试以加快构建速度）
RUN mvn clean package -DskipTests

# 5. 基于轻量级JDK镜像运行
FROM eclipse-temurin:17-jre-alpine

# 6. 设置工作目录
WORKDIR /app

# 7. 从构建阶段复制jar包
COPY --from=builder /app/target/*.jar app.jar

# 8. 暴露端口
EXPOSE 8080

# 9. 启动命令
ENTRYPOINT ["java", "-jar", "app.jar"]
