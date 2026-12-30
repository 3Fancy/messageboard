<<<<<<< HEAD
# 留言板 Demo（留言板第4阶段工程化）

一个用于练习前后端联调的小项目：注册 / 登录 / 留言的增删改查，支持对任意一条留言回复并展示多级留言树。

- 后端：Spring Boot 4.0.11 + MyBatis + MySQL，端口 `8081`
- 前端：Vue 3 + TypeScript + Vite + axios + vue-router，开发端口 `5173`
- 接口统一返回 `{ code, msg, data }`；登录返回 Base64 演示用 token（仅学习用途，非 JWT）

## 目录结构

```
demo/
├── pom.xml / mvnw              # 后端
├── src/main/java/com/demo/chat # controller / service / mapper / entity / dto
├── src/main/resources/
│   ├── application.yaml              # 公共配置，激活 local profile
│   ├── application-local.yaml        # 本地配置（含密码，已忽略，不上传）
│   └── application-local.yaml.example# 配置模板（已提交）
├── src/main/java/com/demo/chat/api.http  # 接口调试用例（IDEA HTTP Client）
└── message-vue/                 # 前端
    ├── vite.config.ts           # /api 代理到 8081
    └── src/api/http.ts          # axios 实例 + Result 拆包
```

## 环境要求

- JDK 17+
- Node.js 22.18+ 或 24.12+
- MySQL 8（本地 3306）

## 快速开始

### 1. 建库建表

在 MySQL 中执行：

```sql
CREATE DATABASE IF NOT EXISTS chat_demo DEFAULT CHARACTER SET utf8mb4;
USE chat_demo;

CREATE TABLE IF NOT EXISTS c_user (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(64) NOT NULL,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS c_message (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  parent_id BIGINT NULL,
  name VARCHAR(50) NOT NULL,
  content TEXT NOT NULL,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_parent_id (parent_id)
);
```

> `parent_id` 为 `NULL` 表示主留言，否则指向被回复的留言（可以是任意层级）；接口里的 `children` 由后端按 `parent_id` 递归组装。已有旧表可执行 `ALTER TABLE c_message ADD COLUMN parent_id BIGINT NULL, ADD KEY idx_parent_id (parent_id);`。
> `password` 字段存的是 BCrypt 哈希（60 字符），注册可用任意字符串密码。

### 2. 准备配置文件

```bash
cp src/main/resources/application-local.yaml.example src/main/resources/application-local.yaml
```

编辑 `application-local.yaml`，把 `password` 改成自己的 MySQL 密码。也可以写成 `${DB_PASSWORD}`，然后启动前执行 `export DB_PASSWORD=你的密码`。

该文件已被 `.gitignore` 忽略，**不会包含数据库密码被推到 GitHub**。

### 3. 启动后端

```bash
./mvnw spring-boot:run
# 或 ./mvnw package && java -jar target/demo-0.0.1-SNAPSHOT.jar
```

后端地址 `http://localhost:8081`。可先打开 `src/main/java/com/demo/chat/api.http` 用 HTTP Client 验证接口。

### 4. 启动前端

```bash
cd message-vue
npm install
npm run dev
# 类型检查：npm run type-check
# 生产构建：npm run build
```

浏览器打开 `http://localhost:5173`。前端所有请求走 `/api`，由 Vite 代理转发到 8081，因此**本地开发不需要配置 CORS**。

## 接口一览

| 方法 | 路径 | 请求体 | 说明 |
| --- | --- | --- | --- |
| POST | `/user/register` | `{name, password}` | 注册 |
| POST | `/user/login` | `{name, password}` | 返回 `data: {user, token}` |
| GET | `/user/{id}` | — | 查用户 |
| GET | `/message` | — | 留言树（主留言 + 多级 `children`） |
| POST | `/message` | `{content, token}` | 发布（作者由后端从 token 解析） |
| GET | `/message/page?pageNum=1&pageSize=10` | — | 主留言分页，每条带完整回复树 |
| POST | `/message/reply` | `{parentId, content, token}` | 回复任意一条留言（父留言必须存在） |
| GET | `/message/{id}` | — | 查单条 |
| PUT | `/message/{id}` | `{content, token}` | 修改，仅本人，内容不能为空 |
| DELETE | `/message/{id}` | `{token}` | 删除，仅本人，级联删掉下面的回复 |

注意：token 放在**请求体**的 `token` 字段，不是 `Authorization` 请求头。
业务错误（重名、空内容、父留言不存在等）统一返回 `{code: 400, msg: "..."}`；留言与回复按 `id` 排序，修改旧留言不会改变顺序。

## 部署提示

- `vite.config.ts` 的 `/api` 代理**只在 `npm run dev` 生效**，构建后的静态文件没有代理。
- 若把 `message-vue/dist/` 放进 `src/main/resources/static/` 一起打包成 jar，前后端同源，不需要 CORS。
- 若前端单独部署到别的域名，需把 `src/api/http.ts` 的 `baseURL` 改成真实后端地址（建议用 `import.meta.env.VITE_API_BASE`），并且**后端必须配置 CORS**。
- 本项目仅用于学习：token 是可解码的 Base64（非 JWT），公网部署前请替换鉴权方案；密码已用 BCrypt 哈希存储，业务异常统一返回 `{code, msg}`。

## Git 忽略说明

`target/`、`node_modules/`、`dist/`、`.idea/`、`.DS_Store` 以及 `application-local.yaml` 均不会上传；`package-lock.json` 会上传以锁定依赖版本。
