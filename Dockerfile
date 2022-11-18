FROM harbocto.boe.com.cn/public/adoptopenjdk11:font-alpine
ENV TZ Asia/Shanghai
ENV LANG en_US.UTF-8
MAINTAINER smart-conference-platform
WORKDIR /app
ADD scp-service/target/scp-service-1.0.jar scp-service-1.0.jar
EXPOSE 8621
ENTRYPOINT ["sh","-c","java -server -jar -Xms2048m -Xmx2048m /app/scp-service-1.0.jar"]