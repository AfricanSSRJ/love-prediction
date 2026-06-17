# 第一阶段：构建阶段，使用 Maven 和 Java 8 镜像
FROM maven:3.6-jdk-8 AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
# 执行打包，跳过测试（与本地命令一致）
RUN mvn clean package -DskipTests

# 第二阶段：运行阶段，使用轻量级 JRE 8 镜像
FROM adoptopenjdk/openjdk8:alpine-slim
# 从构建阶段复制打好的 jar 包
COPY --from=builder /app/target/*.jar /app.jar
# 暴露端口（必须与 application.properties 中的 server.port 一致，且为8080）
EXPOSE 8080
# 启动命令
CMD ["java", "-jar", "/app.jar"]