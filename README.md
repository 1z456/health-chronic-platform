# 居民健康管理与慢病干预平台

面向社区卫生服务中心的信息化平台，覆盖「建档 → 体检 → 异常预警 → 慢病建档 → 随访计划 → 随访执行 → 干预处置 → 效果评估」全流程闭环，前后端分离，可直接在本机运行。

## 技术栈

| 层 | 技术 | 版本 |
| --- | --- | --- |
| 后端 | Spring Boot | 4.1.3（JDK 21） |
| ORM | MyBatis-Plus | 3.5.18.1 |
| 数据库 | MySQL | 8.0 |
| 鉴权 | JWT（jjwt 0.13.0）+ BCrypt | 8 小时有效期 |
| 报表导出 | Apache POI | 5.5.1 |
| 前端 | Vue | 3.5 |
| UI | Element Plus | 2.14 |
| 图表 | ECharts | 6.1 |
| 路由 / 状态 | Vue Router 5 / Pinia 4 | — |
| 构建 | Vite 8 | — |
| 请求 | Axios | 1.21 |

## 功能模块

| 编号 | 模块 | 说明 |
| --- | --- | --- |
| F1 | 认证与权限 | 账号登录、JWT 鉴权、角色菜单、动态路由、修改密码 |
| F2 | 居民健康档案 | 建档、编辑、分页检索、按档案编号查询、档案详情聚合 |
| F3 | 体检数据管理 | 指标录入、异常自动判定、Excel 批量导入、模板下载、趋势图 |
| F4 | 慢病管理 | 高血压/糖尿病建档、分级分期、管理状态 |
| F5 | 随访计划 | 按周期制定计划、到期提醒、中止、状态统计 |
| F6 | 随访记录与干预 | 随访结果登记、自动回写下次随访日期、干预措施留痕 |
| F7 | 统计看板 | 建档数、在管患者、随访完成率、待处置预警、病种分布、控制率对比、异常 TOP |
| F8 | 系统管理 | 用户、角色与菜单授权、数据字典、操作日志（AOP 自动记录） |

四类角色：`ADMIN` 系统管理员、`DOCTOR` 社区医生、`MANAGER` 慢病管理专员、`STATISTIC` 统计管理人员。

项目规模：13 张表、15 个 Controller、65 个 HTTP 接口。

## 项目分工

小组 3 人（后端 2 人 + 前端 1 人）协作完成。日常开发与代码托管在 Gitee 协作，本 GitHub 仓库由赵复兴整理后单独上传。

- **后端框架与公共层、体征入库主链路**：分层骨架与公共层（统一响应 `Result`、`BusinessException` 与全局异常处理、参数校验、分页、逻辑删除与公共字段自动填充）、`JwtInterceptor` + `@RequireRole` + `UserContext` 鉴权、`OpLogAspect` 操作日志、`IndicatorEvaluator` 指标判定、体征录入（含 Excel 批量导入）到预警生成与处置、前后端接口约定。
- **其余后端模块**：居民健康档案、慢病建档、随访计划与记录、统计看板、系统管理（用户 / 角色 / 菜单 / 字典）。
- **前端**：Vue 3 页面与交互、路由守卫与接口封装。

## 目录结构

```
居民健康管理与慢病干预平台/
├── backend/                     # Spring Boot 后端
│   ├── src/main/java/com/community/health/
│   │   ├── common/              # 统一响应、异常、分页、上下文
│   │   ├── config/              # MyBatis-Plus、Web、密码器
│   │   ├── security/            # JWT 工具、拦截器、@RequireRole
│   │   ├── aspect/              # 操作日志切面
│   │   ├── entity/ mapper/ service/ controller/ dto/ vo/
│   │   └── util/                # 指标判定器
│   └── src/main/resources/
│       ├── application.yml
│       └── mapper/StatsMapper.xml   # 复杂统计 SQL
├── frontend/                    # Vue 3 前端
│   └── src/{api,components,layout,router,stores,styles,utils,views}
├── sql/
│   ├── 01-schema.sql            # 13 张表结构
│   └── 02-data.sql              # 演示数据（可重复执行）
├── deploy/                      # Nginx 配置
├── docs/                        # 设计文档与架构图
├── docker-compose.yml
└── README.md
```

## 快速启动

### 1. 准备环境

- JDK 21、Maven 3.9+
- Node.js 20+（Vite 8 要求）
- MySQL 8.0

### 2. 初始化数据库

```bash
mysql -uroot -p < sql/01-schema.sql
mysql -uroot -p < sql/02-data.sql
```

### 3. 启动后端

```bash
cd backend
export DB_PASSWORD=你的数据库密码
export SERVER_PORT=8080
mvn spring-boot:run
# 或：mvn -DskipTests package && java -jar target/community-health-1.0.0.jar
```

健康检查：`GET http://localhost:8080/api/health`

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

浏览器访问 `http://localhost:5173`。若后端不在 8080，可通过 `VITE_PROXY_TARGET=http://localhost:18099 npm run dev` 覆盖代理地址。

### 5. 演示账号

| 账号 | 密码 | 角色 |
| --- | --- | --- |
| admin | 123456 | 系统管理员 |
| doctor | 123456 | 社区医生 |
| manager | 123456 | 慢病管理专员 |
| statistic | 123456 | 统计管理人员 |

## 关键设计

- 统一响应体 `{ code, message, data }`，分页返回 `records / total / size / current / pages`。
- 主键使用雪花 ID（19 位），序列化为字符串返回，避免前端精度丢失。
- 逻辑删除 `deleted`、创建/更新时间自动填充。
- 登录签发 JWT（8 小时），拦截器校验并注入 `UserContext`；接口通过 `@RequireRole` 做角色校验，越权返回 403。
- 体检录入后按《国家基本公共卫生服务规范》参考值判定异常，生成高/中/低三级预警。
- 随访记录提交后自动计算并更新计划的 `next_date`，计划完成自动置为「已完成」。
- 统计类 SQL 集中在 `StatsMapper.xml`，包含每人最新体检的相关子查询。

## 界面预览

| 统计分析看板 | 居民档案详情 |
| --- | --- |
| ![看板](docs/screenshots/01-dashboard.png) | ![档案详情](docs/screenshots/02-resident-detail.png) |

| 随访计划 | 健康预警 |
| --- | --- |
| ![随访计划](docs/screenshots/03-followup-plan.png) | ![健康预警](docs/screenshots/04-health-alert.png) |

角色菜单授权：

![角色授权](docs/screenshots/05-role-permission.png)

## 文档

- `docs/01-需求分析与设计说明.md`
- `docs/02-数据库设计说明.md`
- `docs/03-接口文档.md`
- `docs/04-部署与运行手册.md`
- `docs/05-业务逻辑审查报告.md`（业务规则与数据一致性审查、修复清单与回归结果）
- `docs/architecture.html`（可视化架构图，浏览器直接打开）

## 常见问题

1. **后端启动报数据库连接失败**：确认 MySQL 已启动、`community_health` 库已导入，`DB_PASSWORD` 与实际密码一致。
2. **前端接口 403**：多为跨域或 token 失效。默认已放开跨域；若仍报错，检查请求头是否带 `Authorization: Bearer <token>`。
3. **登录后菜单为空**：该角色的菜单授权为空，用 admin 在「角色管理 → 菜单授权」中勾选后重新登录。
