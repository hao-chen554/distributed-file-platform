# 接口文档摘要

完整 Swagger/Knife4j 地址：

- Knife4j: http://localhost:8081/doc.html
- OpenAPI JSON: http://localhost:8081/v3/api-docs

## 认证

- `POST /api/auth/register` 注册普通用户
- `POST /api/auth/login` 登录，返回 JWT

## 文件

- `POST /api/files/init` 初始化上传，支持 MD5 秒传和断点续传分片查询
- `POST /api/files/{fileId}/chunks/{chunkIndex}` 上传单个分片，字段名 `chunk`
- `POST /api/files/{fileId}/merge` 触发异步合并并写入 MinIO
- `GET /api/files/{fileId}/progress` 查询上传进度
- `GET /api/files` 文件列表
- `GET /api/files/{fileId}/download` 下载原始文件

## 任务

- `POST /api/tasks` 创建处理任务
- `GET /api/tasks` 任务列表
- `GET /api/tasks/{taskId}` 任务详情
- `GET /api/tasks/{taskId}/subtasks` 子任务列表
- `GET /api/tasks/{taskId}/logs` 执行日志
- `POST /api/tasks/{taskId}/retry` 重试失败分片
- `POST /api/tasks/{taskId}/cancel` 取消任务
- `GET /api/tasks/{taskId}/result` 下载结果
- `GET /api/tasks/dashboard` 数据看板

## 执行器

- `GET /api/executors` 执行器监控列表
