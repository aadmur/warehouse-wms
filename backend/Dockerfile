# 微信云托管 Java 部署 Dockerfile
FROM eclipse-temurin:17-jdk-alpine

# 设置工作目录
WORKDIR /app

# 复制 JAR 文件
COPY target/warehouse-wms-1.0.0.jar app.jar

# 暴露端口（云托管默认 8080）
EXPOSE 8080

# 启动命令
ENTRYPOINT ["java", "-jar", "app.jar"]
