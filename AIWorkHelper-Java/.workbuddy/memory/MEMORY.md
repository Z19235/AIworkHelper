# 长期记忆

## 项目：AIWorkHelper-Java

### 技术栈
- Spring Boot 3.2.0 + Spring AI Alibaba 1.0.0-M6.1
- MongoDB (Docker) + Redis Stack (Docker，含 RediSearch)
- JDK 21（已通过 winget 安装，路径：`C:\Program Files\Microsoft\jdk-21.0.10.7-hotspot`）
- Maven 3.9.2（路径：`F:\computer\Marven\apache-maven-3.9.2-bin\apache-maven-3.9.2`）

### 启动方式（重要）

**必须使用 java -jar 方式，不能用 mvn spring-boot:run**

原因：WorkBuddy 进程占用 43890 端口，而 `mvn spring-boot:run` 会让 Tomcat 尝试绑定该端口（yml 配置的 8888 在该模式下未被正确读取）。

```bash
# 1. 先确保 Docker 容器运行
docker start mongodb redis-stack

# 2. 编译（如有代码变更）
JAVA_HOME="C:\Program Files\Microsoft\jdk-21.0.10.7-hotspot" mvn clean install -DskipTests

# 3. 启动
"C:\Program Files\Microsoft\jdk-21.0.10.7-hotspot\bin\java.exe" -jar target/aiworkhelper-1.0.0-SNAPSHOT.jar --server.port=8888 --websocket.server.port=9000
```

### 服务地址
- HTTP API: http://localhost:8888
- WebSocket: ws://localhost:9000/ws

### DashScope API Key
- `spring.ai.dashscope.api-key`: sk-45e155e83f524602b19b7c67e45512d9
- `dashscope.api-key`: sk-c6a1dd7d165b448d8c9edc369c9e4985

### 首次启动说明
- 自动创建 MongoDB `aiworkhelper` 数据库
- 自动创建 admin 管理员用户
- 自动在 Redis 中创建向量索引 `knowledge_java`
