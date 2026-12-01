# 使用与项目 JDK 21 匹配的基础镜像。
FROM swr.cn-north-4.myhuaweicloud.com/oomall-javaee/openjdk:21-alpine

LABEL maintainer="mingqiu@xmu.edu.cn"

WORKDIR /app

COPY target/productsecurity-reactive-0.0.1-SNAPSHOT.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
