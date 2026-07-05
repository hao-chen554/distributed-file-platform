# 分布式大文件处理平台

面向百万行文本/CSV、日志清洗、批量文件解析的数据处理平台。项目覆盖分片上传、MD5 秒传、断点续传、MinIO 存储、异步任务、分片执行、失败重试、断点续跑、执行器心跳、调度锁、线程池隔离和 Vue 管理后台。

## 技术栈

- 后端：Java 17、Spring Boot 3.3、Maven、MyBatis-Plus、Spring Security、JWT、MySQL 8、Redis、MinIO、Knife4j、JUnit 5
- 前端：Vue 3、TypeScript、Vite、Element Plus、Axios、Pinia、ECharts
- 部署：Docker Compose 启动 MySQL、Redis、MinIO

## 架构图

```mermaid
flowchart LR
  Web["Vue 管理后台"] --> API["Spring Boot API"]
  API --> Auth["Security + JWT"]
  API --> Upload["分片上传服务"]
  Upload --> Chunk["本地临时分片"]
  Upload --> MinIO["MinIO 原始文件/结果文件"]
  API --> Scheduler["调度中心"]
  Scheduler --> Redis["Redis 分布式锁"]
  Scheduler --> Executor["执行器注册表/路由"]
  Executor --> Worker["文件处理线程池"]
  Worker --> MySQL["MySQL 元数据/任务/日志"]
  Worker --> MinIO
```

## 快速启动

1. 启动基础设施：

```powershell
docker compose up -d
```

2. 启动后端：

```powershell
cd backend
..\.tools\apache-maven-3.9.9\bin\mvn.cmd spring-boot:run
```

如果本机已有 Maven，也可以执行：

```powershell
cd backend
mvn spring-boot:run
```

3. 启动前端：

```powershell
cd frontend
npm install
npm run dev
```

4. 访问地址：

- 前端：http://localhost:5173
- 后端 API：http://localhost:8081
- Knife4j：http://localhost:8081/doc.html
- MinIO Console：http://localhost:9001，账号 `minioadmin / minioadmin`

项目专用 MySQL 暴露在本机 `3307` 端口，避免和你电脑已有的 MySQL `3306` 冲突。后端默认连接：

```text
jdbc:mysql://localhost:3307/file_platform
root / root123456
```

项目专用 Redis 暴露在本机 `6380` 端口，避免和本机已有 Redis `6379` 冲突。

测试账号：

- 管理员：`admin / admin123`
- 普通用户：`demo / user123`

## 目录结构

```text
backend/                 Spring Boot 后端
frontend/                Vue 3 管理后台
scripts/schema.sql       MySQL 初始化脚本和测试账号
scripts/demo-data/       演示 CSV 文件
docs/api.md              接口摘要
docs/resume.md           简历描述和面试题
docker-compose.yml       MySQL、Redis、MinIO
```

## 核心功能

- 用户注册登录：JWT 鉴权，普通用户和管理员角色。
- 文件上传：初始化上传、MD5 秒传、分片上传、断点续传、上传进度、异步合并。
- 文件存储：原始文件和结果文件写入 MinIO，提供下载接口。
- 任务处理：支持 `LINE_COUNT`、`KEYWORD_FILTER`、`CSV_VALIDATE` 三种任务。
- 调度中心：扫描等待任务，Redis 锁防止重复调度，支持优先级。
- 分片执行：按行切分子任务，并行执行，失败重试，断点续跑。
- 执行器模型：注册、心跳、在线/忙碌状态，轮询和最少负载路由。
- 可观测性：任务日志、子任务日志、失败原因、成功率、平均耗时、趋势图。

## 数据库设计

关键表：

- `sys_user`：用户、密码、角色。
- `file_metadata`：文件元数据、MD5、分片数、MinIO object。
- `upload_chunk`：已上传分片，唯一约束 `file_id + chunk_index`。
- `process_task`：任务状态机、优先级、路由策略、统计结果。
- `sub_task`：分片任务状态、行号范围、重试次数、执行器。
- `task_log`：任务和子任务执行日志。
- `executor_node`：执行器注册、心跳、负载。

所有关键表都有 `create_time`、`update_time`、`deleted`，索引和唯一约束见 [scripts/schema.sql](scripts/schema.sql)。

## 线程池设计

- `mergeExecutor`：上传合并线程池，避免大文件合并阻塞 Web 请求线程。
- `processExecutor`：文件处理线程池，承载子任务并行执行。
- `scheduleExecutor`：预留任务调度线程池，便于扩展复杂扫描和派发逻辑。

拒绝策略使用 `CallerRunsPolicy`，当队列满时让提交线程参与执行，形成自然背压，避免任务无限堆积。

## 核心难点

- 分片上传：初始化接口返回已上传分片，前端跳过已存在分片，实现断点续传。
- 秒传：同 MD5 且已完成的文件直接返回完成状态，避免重复上传。
- 状态机：任务状态包含等待中、运行中、部分成功、成功、失败、已取消；子任务包含等待、运行、成功、失败。
- 断点续跑：调度器只扫描 `PENDING/FAILED` 子任务，成功分片不重复执行。
- 调度锁：Redis `SETNX + TTL` 防止多个调度线程同时派发同一批任务。
- 执行器分离：单体项目中仍保留调度中心、执行器注册表、路由策略，便于讲清楚分布式扩展方案。

## 验证记录

已在当前工作区完成：

```powershell
cd frontend
npm run build

cd backend
..\.tools\apache-maven-3.9.9\bin\mvn.cmd test
```

结果：

- 前端 TypeScript + Vite 构建通过。
- 后端 JUnit 5 测试通过：3 tests，0 failures。

## 简历与面试

简历描述和面试问题见 [docs/resume.md](docs/resume.md)。
