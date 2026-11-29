# 使用与项目 JDK 21 匹配的基础镜像。
FROM swr.cn-north-4.myhuaweicloud.com/oomall-javaee/openjdk:21-alpine

LABEL maintainer="mingqiu@xmu.edu.cn"

WORKDIR /app

# Maven 构建产物。默认值允许在项目根目录执行 docker build；
# 只复制可执行 JAR，数据库密码等敏感配置由运行时环境变量提供。
COPY target/productsecurity-0.0.1-SNAPSHOT.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
