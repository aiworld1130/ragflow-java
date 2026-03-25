FROM openjdk:17-jdk-slim

# 设置工作目录
WORKDIR /app

# 复制项目文件到容器中
COPY . /app

# 构建项目（如果需要，可适当替换为mvn或其他build命令）
# RUN ./mvnw clean package -DskipTests

# 假设最终产物为target/ragflow-java.jar，可根据实际调整
# COPY target/ragflow-java.jar /app/ragflow-java.jar

# 容器启动时运行
# CMD ["java", "-jar", "ragflow-java.jar"]
