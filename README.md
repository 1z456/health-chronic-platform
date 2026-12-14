# 居民健康管理与慢病干预平台

> Community Health & Chronic Disease Management Platform — 面向社区卫生服务中心，覆盖「居民建档 → 体检测量 → 慢病登记 → 随访计划 → 数据看板」的完整闭环。

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.3-6DB33F?logo=springboot&logoColor=white)
![JDK](https://img.shields.io/badge/JDK-21-ED8B00?logo=openjdk&logoColor=white)
![MyBatis-Plus](https://img.shields.io/badge/MyBatis--Plus-3.5.18.1-2C2C2C)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)
![Vue](https://img.shields.io/badge/Vue-3.5-4FC08D?logo=vuedotjs&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-blue)

前后端分离架构：后端 Spring Boot + MyBatis-Plus + MySQL + Spring Security(JWT)，前端 Vue 3 + Element Plus + ECharts + Axios。

---

## 目录

- [功能概览](#功能概览)
- [技术栈](#技术栈)
- [系统架构](#系统架构)
- [数据库设计](#数据库设计)
- [快速开始](#快速开始)
- [接口一览](#接口一览)
- [实现要点](#实现要点)
- [已知限制](#已知限制)
- [Roadmap](#roadmap)

---

## 功能概览

| 模块 | 能力 | 状态 |
|---|---|---|
| 登录认证 | 注册 / 登录，密码 BCrypt 加盐哈希，登录签发 JWT，前端路由守卫 + Axios 拦截器统一携带 Token | ✅ |
| 居民档案 | 姓名/身份证/性别/出生日期/血型/过敏史/家族病史等建档，分页检索、按身份证模糊搜索、编辑、逻辑删除 | ✅ |
| 慢病档案 | 高血压 / 糖尿病登记，按病种筛选，关联居民与责任医生，分页管理 | ✅ |
| 体检测量 | 身高、体重、血压、空腹血糖录入，**服务端自动计算 BMI**，按居民维度查询历史测量 | ✅ |
| 随访计划 | 随访计划登记、修改、删除，状态 `PENDING / DONE / OVERDUE`，一键「完成随访」 | ✅ |
| 数据看板 | 居民总数、高血压/糖尿病患病人数、待随访数量统计 + ECharts 饼图 | ✅ |
| 统一响应 | `Result<T>` 统一响应体 + 全局异常处理 + 参数校验 | ✅ |

## 技术栈

| 层次 | 技术 | 版本 | 说明 |
|---|---|---|---|
| 后端框架 | Spring Boot | 4.1.3 | 要求 JDK 21+ |
| 持久层 | MyBatis-Plus | 3.5.18.1 | 分页插件、逻辑删除、无 XML 单表 CRUD |
| 数据库 | MySQL | 8.0.x | 5 张核心业务表 |
| 安全 | Spring Security + JJWT | 0.12.6 | 无状态 JWT 鉴权，BCrypt 存储密码 |
| 参数校验 | Jakarta Validation | — | `@Valid` + 全局异常捕获 |
| 工具 | Lombok | — | `@Data` 简化实体 |
| 前端框架 | Vue | 3.5.13 | Composition API + `<script setup>` |
| 路由 / 状态 | Vue Router / Pinia | 4.5.0 / 2.2.8 | 路由守卫 + 用户态管理 |
| UI / 图表 | Element Plus / ECharts | 2.14.1 / 6.0.0 | 后台布局与看板可视化 |
| 构建 | Maven / Vite | — / 6.3.5 | — |

## 系统架构

```mermaid
flowchart LR
    subgraph Browser["浏览器 · Vue 3 SPA"]
        V[views 页面] --> R[router 守卫]
        V --> A[api / Axios 拦截器]
        R --> P[Pinia store]
    end

    A -- "HTTP + Bearer JWT" --> F

    subgraph Backend["Spring Boot 4 · /api"]
        F[JwtAuthenticationFilter] --> C[Controller 6 个]
        C --> S[Service 业务层]
        S --> M[Mapper · MyBatis-Plus]
        C -. 统一响应 .-> Res[Result&lt;T&gt; / 全局异常处理]
    end

    M --> DB[(MySQL 8<br/>health_chronic)]
```

请求链路：`Axios 拦截器` 注入 Token → `JwtAuthenticationFilter` 解析并写入 SecurityContext → `Controller` 参数校验 → `Service` 业务 → `Mapper` 持久化 → `Result<T>` 统一返回；前端拦截器再按业务码统一提示/跳登录。

## 数据库设计

| 表 | 作用 | 关键字段 |
|---|---|---|
| `admin_user` | 系统用户 | `username`、`password`(BCrypt)、`role` |
| `resident` | 居民健康档案 | `id_card`(唯一)、`name`、`birth_date`、`allergic_history`、`doctor_id` |
| `chronic_disease` | 慢病登记 | `resident_id`、`disease_type`、`severity`、`medication` |
| `examination` | 体检 / 测量记录 | `resident_id`、`height`、`weight`、`bmi`、`systolic`、`diastolic`、`blood_sugar` |
| `followup_plan` | 随访计划 | `resident_id`、`plan_date`、`status`、`content` |

所有业务表统一带 `create_time` / `update_time` / `deleted`，由 MyBatis-Plus `@TableLogic` 实现逻辑删除，避免物理删除造成档案断链。

## 目录结构

```
health-chronic-platform/
├── backend/                              # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/java/com/community/health/
│       ├── HealthApplication.java
│       ├── common/                       # Result<T>、业务异常、全局异常处理
│       ├── config/                       # Security、PasswordEncoder、MyBatis-Plus 分页
│       ├── controller/                   # Auth / Resident / Chronic / Examination / Followup / Dashboard
│       ├── service/ + service/impl/       # 业务层，接口与实现分离
│       ├── mapper/                       # MyBatis-Plus Mapper
│       ├── entity/                       # 数据库实体（含 @TableLogic）
│       └── security/                     # JwtUtil + JwtAuthenticationFilter
├── frontend/                             # Vue 3 前端
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── api/                          # 按模块封装接口
│       ├── views/                        # login / dashboard / residents / chronic / examination / followup / system
│       ├── layout/                       # 后台整体布局
│       ├── router/                       # 路由 + 登录守卫
│       ├── store/                        # Pinia 用户态
│       └── utils/request.js              # Axios 实例与拦截器
└── sql/schema.sql                        # 建库建表 + 初始管理员
```

## 快速开始

**环境要求**：JDK 21、Maven 3.9+、MySQL 8、Node 18+

```bash
# 1) 初始化数据库（会创建 health_chronic 库与 5 张表）
mysql -uroot -p < sql/schema.sql

# 2) 启动后端，密码与 JWT 密钥通过环境变量注入，不写进配置文件
export DB_USERNAME=root
export DB_PASSWORD='你的本地数据库密码'
export JWT_SECRET='至少 32 字节的随机字符串'
cd backend && mvn spring-boot:run          # http://localhost:8080/api

# 3) 启动前端
cd frontend && npm install && npm run dev  # http://localhost:5173
```

初始管理员账号：`admin` / `admin123`（`schema.sql` 中已预置 BCrypt 哈希；如需修改，用 `BCryptPasswordEncoder.encode(...)` 生成新哈希替换即可）。

> `.env`、`application-local.yml` 等本地配置已在 `.gitignore` 中排除，不会被提交。

## 接口一览

| 模块 | 方法 | 路径 | 说明 |
|---|---|---|---|
| 认证 | POST | `/api/auth/register` | 注册（BCrypt 加密存储） |
| 认证 | POST | `/api/auth/login` | 登录，返回 JWT |
| 居民 | GET | `/api/resident/page` | 分页 + 关键字检索 |
| 居民 | GET | `/api/resident/{id}` | 详情 |
| 居民 | POST / PUT | `/api/resident` | 新增 / 修改 |
| 居民 | DELETE | `/api/resident/{id}` | 逻辑删除 |
| 慢病 | GET | `/api/chronic/page` | 分页，可按病种筛选 |
| 慢病 | GET / POST / PUT / DELETE | `/api/chronic...` | 详情 / 新增 / 修改 / 删除 |
| 体检 | GET | `/api/examination/page` | 分页，可按 `residentId` 过滤 |
| 体检 | POST / PUT / DELETE | `/api/examination...` | 录入（自动算 BMI）/ 修改 / 删除 |
| 随访 | GET | `/api/followup/page` | 分页 |
| 随访 | PUT | `/api/followup/done/{id}` | 标记为已完成 |
| 看板 | GET | `/api/dashboard/stats` | 各类统计数 |

## 实现要点

1. **Spring Boot 4 + MyBatis-Plus 3.5.18 适配**（本项目踩坑记录）
   - MP 3.5.17 起 `IService` / `ServiceImpl` 包路径由 `com.baomidou.mybatisplus.extension.service` 迁至 `com.baomidou.mybatisplus.spring.service(.impl)`，本仓库已全部使用新包路径；
   - `mybatis-plus-spring-boot4-starter` 不再传递 `mybatis-plus-extension`（Page、分页拦截器）与 `mybatis-plus-jsqlparser`，需在 `pom.xml` 显式引入，否则编译期缺类；
   - Boot 4 全面 Jakarta 命名空间，过滤器使用 `jakarta.servlet.*`，无 `javax.*` 残留。
2. **无状态 JWT 鉴权**：登录签发 Token → 自定义 `OncePerRequestFilter` 校验并写入 `SecurityContextHolder` → Security 放行 `/auth/**`、拦截其余请求；前端由 Axios 请求拦截器统一附加 `Authorization` 头，响应拦截器统一处理 401 跳转。
3. **统一响应与异常收敛**：`Result<T>` 承载 `code/message/data`；`@RestControllerAdvice` 统一捕获参数校验失败与业务异常，Controller 层不再写 try-catch。
4. **BMI 在服务端计算**：避免前端传值被篡改，`ExaminationController` 依据身高体重计算并保留两位小数。
5. **逻辑删除**：实体 `deleted` 字段配合 `@TableLogic`，MyBatis-Plus 自动改写为 `UPDATE ... SET deleted = 1`，查询自动附加 `deleted = 0`。

## 已知限制

项目仍在迭代，以下为当前实现边界（也是后续改进方向）：

- **权限控制粒度**：目前为「登录即可访问」，`admin_user.role` 字段已预留，但尚未实现接口级 `@RequireRole` / 菜单级鉴权；
- **测试覆盖**：暂无单元测试与接口测试；
- **随访状态**：`OVERDUE` 需人工置位，尚无定时任务按 `plan_date` 自动刷新；
- **数据导出**：Excel 导入导出（Apache POI）尚未接入；
- **前端构建**：未配置生产环境打包产物与 Nginx 部署脚本。

## Roadmap

- [ ] 基于 `role` 的接口级鉴权（`ADMIN` / `DOCTOR` / `NURSE`）与菜单权限联动
- [ ] 随访逾期定时任务（`@Scheduled` 每日扫描并置为 `OVERDUE`）
- [ ] Excel 批量导入体检数据（POI + 逐行校验 + 错误明细汇总）
- [ ] 居民详情页：档案 + 血压/血糖历史曲线（ECharts）
- [ ] 补充 Service 层单元测试与 Controller 切片测试

## License

[MIT](LICENSE) © 2026 赵复兴
