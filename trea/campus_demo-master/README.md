# 校内个人闲置互捐平台

基于 `Spring Boot + MySQL + Vue 3 + Vuex + Vuetify` 的前后端分离项目，支持：

- 用户注册 / 登录
- 发布闲置物品
- 查看互捐大厅并搜索
- 申请互捐
- 物品所有者审批申请（通过/拒绝）

## 项目结构

```text
.
├─ backend/                         # Spring Boot 后端
│  ├─ src/main/java/com/campus/share
│  │  ├─ controller                # REST API
│  │  ├─ service                   # 业务逻辑
│  │  ├─ repository                # 数据访问
│  │  ├─ entity                    # 实体模型
│  │  ├─ dto                       # 数据传输对象
│  │  ├─ config                    # 全局配置
│  │  └─ exception                 # 统一异常处理
│  └─ src/main/resources/db/migration
│     └─ V1__init_schema.sql       # MySQL 初始化脚本(Flyway)
└─ frontend/                        # Vue 前端
   └─ src
      ├─ api                       # 接口请求
      ├─ store                     # Vuex 状态管理
      ├─ router                    # 路由
      ├─ components                # 可复用组件
      └─ views                     # 页面
```

## 后端启动

1. 创建 MySQL 数据库：

```sql
CREATE DATABASE campus_share CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

2. 修改配置文件 `backend/src/main/resources/application.yml` 中的数据库账号密码。
3. 启动后端：

```bash
cd backend
mvn spring-boot:run
```

后端默认端口：`8080`  
Flyway 会自动执行建表脚本。

## 前端启动

```bash
cd frontend
npm install
npm run dev
```

前端默认端口：`5173`。

## 核心接口

- `POST /api/auth/register` 注册
- `POST /api/auth/login` 登录
- `GET /api/items` 获取大厅物品（支持分页/关键词）
- `POST /api/items` 发布物品
- `GET /api/items/mine?donorId=1` 我的发布
- `POST /api/claims/items/{itemId}` 申请互捐
- `GET /api/claims/mine?requesterId=1` 我的申请
- `GET /api/claims/inbox?ownerId=1` 待我审批
- `PUT /api/claims/{claimId}/approve?ownerId=1` 审批通过
- `PUT /api/claims/{claimId}/reject?ownerId=1` 审批拒绝

## 数据库规范说明

- 字段均使用英文命名，如 `user_id`, `item_name`, `pickup_location`。
- 表关系清晰：`users`、`items`、`claims`。
- 为高频查询增加索引：
  - `idx_items_status_created`
  - `idx_items_donor_created`
  - `idx_claims_requester_created`
  - `idx_claims_owner_lookup`
  - `idx_claims_item_requester_status`

## 验证结果

- 后端编译：`mvn clean compile -DskipTests` 通过
- 前端构建：`npm run build` 通过
