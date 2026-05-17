# 中医药教学管理平台

该仓库整合了前端 Vue 2 项目和后端 Spring Boot 项目，目录结构如下：

```text
.
├── backend/   # Spring Boot + MyBatis 后端服务
└── frontend/  # Vue 2 + Element UI 前端应用
```

## 技术栈

- 前端：Vue 2、Vue Router、Vuex、Element UI、Axios、ECharts
- 后端：Spring Boot 3、MyBatis、MySQL、Redis、JWT、Aliyun OSS、榛子云短信

## 本地运行

### 后端

1. 安装 JDK 21、MySQL、Redis。
2. 创建数据库，默认库名为 `clzql`。
3. 导入 `backend/src/main/java/org/clzql/spring_admin/sql/` 下的建表和示例数据 SQL。
   示例数据已做匿名化处理，演示账号密码统一为 `demo_password`。
4. 设置本地环境变量，至少包含：

```bash
DB_HOST=localhost
DB_PORT=3306
DB_NAME=clzql
DB_USERNAME=root
DB_PASSWORD=your_password
JWT_SECRET=replace_with_a_random_secret
```

5. 启动后端：

```bash
cd backend
./mvnw spring-boot:run
```

Windows PowerShell 可使用：

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

### 前端

```bash
cd frontend
npm install
npm run serve
```

默认前端开发端口为 `8085`，后端服务端口为 `8099`。

## 公开仓库注意事项

- 不要提交真实的数据库密码、JWT 密钥、OSS AccessKey、短信 AppSecret 等敏感信息。
- 当前配置文件已改为读取环境变量；生产部署时请在服务器或 CI/CD 平台配置真实值。
- 原始压缩包、`node_modules`、构建产物和本地环境文件已通过 `.gitignore` 忽略。
