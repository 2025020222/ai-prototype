# 邻鲜优选 (LinXian)

社区生鲜拼团电商平台 —— Monorepo 项目骨架。

## 项目地址

| 资源 | 地址 |
|------|------|
| GitHub 仓库 | https://github.com/2025020222/ai-prototype |
| 克隆地址 (SSH) | `git clone git@github.com:2025020222/ai-prototype.git` |
| API 在线文档 | http://localhost:8080/api/doc.html |

## 项目结构

```
ai-prototype/
├── frontend/
│   ├── web/                   # C端 H5 移动端 (Vue 3 + Vant UI, 端口 5173)
│   └── admin/                 # B端管理后台 (Vue 3 + Element Plus, 端口 5174)
├── backend/                   # 后端服务 (Java 8 / Spring Boot 2.7.18, 端口 8080)
├── env/                       # 数据库初始化 (init.sql + 工具脚本)
├── High-fidelity_prototype/   # 高保真原型 (HTML + 功能点文档)
├── 02-产品PRD.md               # 产品需求文档
├── 03-技术方案-老师.md          # 技术方案文档
├── 项目全局审查报告.md           # 项目质量审查报告
├── test_e2e_full.ps1           # E2E 全链路自动化测试 (74 项用例)
├── reset_admin.sql             # 管理员密码重置工具
├── README.md
└── .gitignore
```

## 技术栈

| 层级 | 技术 |
|------|------|
| C端前端 | Vue 3 + Vant UI + TypeScript + Vite |
| B端前端 | Vue 3 + Element Plus + TypeScript + Vite |
| 后端 | Java 8 + Spring Boot 2.7.18 + MyBatis-Plus 3.5 |
| 数据库 | MySQL 8.0 |
| 缓存 | Redis 7.x |
| 构建 | Maven 3.6+ / npm |

## 端口一览

| 服务 | 端口 | 地址 | 说明 |
|------|------|------|------|
| MySQL | 3306 | — | 数据库 |
| Redis | 6379 | — | 缓存 |
| Backend | 8080 | http://localhost:8080/api/doc.html | Spring Boot 后端（Knife4j 在线文档） |
| Frontend Web | 5173 | http://localhost:5173 | C端 H5 |
| Frontend Admin | 5174 | http://localhost:5174 | B端管理后台 |

> **注意**：后端配置了 `context-path: /api`，所有接口都在 `/api` 路径下。直接访问 `http://localhost:8080` 或 `http://localhost:8080/api` 会返回 404，请使用含具体路径的地址（如 `/api/doc.html`）。

## 本地启动

### 前置条件

- JDK 8+
- Maven 3.6+（如已有编译好的 jar，可直接用 `java -jar` 启动，无需 Maven）
- Node.js 22+
- MySQL 8.0（本机安装或 Docker）
- Redis 7.x（可选，本机安装或 Docker）

### 1. 启动数据库

本机 MySQL 8.0 已安装，确保服务已运行。

如需 Docker 方式启动（含 Redis）：

```bash
cd env
docker-compose up -d
```

数据库初始化（仅首次）：

```bash
cd env
# 导入完整建表 + 种子数据（幂等安全，可重复执行）
mysql -uroot -p linxian < init.sql
```

> 数据库名：`linxian`，用户：`csai` / `root`，密码：`Csai@5936`

### 2. 启动后端

```bash
cd backend
# 首次需编译打包
mvn package -DskipTests
# 启动
java -jar target/linxian-server-1.0.0-SNAPSHOT.jar --spring.profiles.active=dev
```

> 或使用 Maven 直接运行：`mvn spring-boot:run -Dspring-boot.run.profiles=dev`

健康检查：http://localhost:8080/api/actuator/health

### 3. 启动 B端管理后台

```bash
cd frontend/admin
npm install
npm run dev
```

访问：http://localhost:5174

### 4. 启动 C端前台

```bash
cd frontend/web
npm install
npm run dev
```

访问：http://localhost:5173

## 连通性验证

启动全部服务后，访问以下端点验证全链路连通：

| 验证项 | 地址 |
|--------|------|
| API 在线文档 | http://localhost:8080/api/doc.html |
| 后端健康检查 | http://localhost:8080/api/actuator/health |
| Demo 数据接口 | http://localhost:8080/api/demo/list |
| C端 Demo 页面 | http://localhost:5173 |
| B端 Demo 页面 | http://localhost:5174 |

## 测试

### E2E 全链路自动化测试

覆盖 C端 + B端全业务流程，含用户注册/登录、商品浏览、下单支付、退款、库存验证等 74 项测试用例：

```bash
# 确保后端已启动（localhost:8080），然后执行
powershell -ExecutionPolicy Bypass -File test_e2e_full.ps1
```

### 后端单元测试

```bash
cd backend
mvn test
```

## Git 工作流

- 主分支：`main`
- 功能分支：`feature/xxx`
- 提交规范：`<type>: <subject>`（feat / fix / docs / refactor / chore）
