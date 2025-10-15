#echo '登录镜像中心...'
#docker login --username=boyasoftware2 registry.cn-beijing.aliyuncs.com
#echo '登录成功。'
cd ..
mvn clean package -Dmaven.test.skip=true
cd interface-service
# 创建镜像
docker-compose build
# push 阿里镜像
docker-compose push