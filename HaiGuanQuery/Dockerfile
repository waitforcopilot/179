FROM registry.cn-beijing.aliyuncs.com/boya_park/java:8

COPY ./target/haiguan-query-1.0-SNAPSHOT.jar /usr/app/


COPY src/main/resources/application.yml /usr/app/

WORKDIR /usr/app
RUN /bin/cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime \
    && echo 'Asia/Shanghai' >/etc/timezone
RUN sh -c 'touch haiguan-query-1.0-SNAPSHOT.jar'

ENTRYPOINT ["java", "-jar", "haiguan-query-1.0-SNAPSHOT.jar","--spring.config.location=/usr/app/application.yml"]