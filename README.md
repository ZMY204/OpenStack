# OpenStack 管理平台（示例）
这是一个基于 Spring Boot + OpenStack4j 的示例仓库，演示如何集成 OpenStack Keystone（v3）、Swift、Nova、Neutron 等服务，适合作为课程实验或工程原型。

功能
- Keystone v3 认证（token 缓存与自动刷新）
- Swift：列容器、列对象、上传/下载/删除对象
- Nova：列实例、查询实例详情、删除实例、示例 Live-Migrate
- Neutron：列网络
- 部署：systemd（VM）、Docker 与 docker-compose
- CI：GitHub Actions 用于构建（mvn package）

目录结构
- src/... : Java 源码
- deploy/  : 部署脚本与 systemd 单元
- .github/workflows/ci.yml : CI 流程（Maven）

准备与运行（快速）
1. 本地构建：
   - mvn clean package -DskipTests
2. 将生成的 jar 上传到目标 VM（/opt/openstack-app/app.jar），并编辑 /etc/default/openstack-app 填写 OpenStack 凭据（权限 600）
   - OPENSTACK_AUTH_URL (含 /v3)
   - OPENSTACK_AUTH_USERNAME / OPENSTACK_AUTH_PASSWORD
   - OPENSTACK_AUTH_DOMAIN / OPENSTACK_AUTH_PROJECT / OPENSTACK_REGION
3. 在 VM 上启用 systemd 单元（deploy 中有示例），或使用 Docker 运行
4. 测试接口：
   - GET /api/swift/containers
   - GET /api/nova/servers
