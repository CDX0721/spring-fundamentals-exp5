docker node update --label-add mysql=yes course-node1
docker node update --label-add prometheus=yes course-node2
docker run -d -p 9100:9100 --name=node_exporter swr.cn-north-4.myhuaweicloud.com/oomall-javaee/prom/node_exporter:latest