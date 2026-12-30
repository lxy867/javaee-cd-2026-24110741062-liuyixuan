# Java EE 课程设计：班级学生成绩管理系统

| 项 | 内容 |
| --- | --- |
| 学号 / 姓名 | 24110741062 / 刘逸轩 |
| 班级 | 软工二班 |
| 仓库名 | javaee-cd-2026-24110741062-liuyixuan |
| 题目 | 班级学生成绩管理系统 |
| 技术栈 | Java Servlet + JSP + 原生 JDBC + MySQL + Tomcat 9（无 Spring、无 JSTL） |

## 一、必备文件

| 文件 | 说明 |
| --- | --- |
| `README.md` | 本文件，环境、部署步骤、测试账号 |
| `sql/schema.sql` | 数据库脚本（建库建表 + 示例数据） |
| `AI_LOG.md` | AI 协作使用日志（逐条记录提示、产出、修改与验证） |
| `需求文档.md` | 需求规格说明书（角色权限、功能需求、验收标准） |
| `架构与数据库文档.md` | 架构设计、分层职责、接口路由、E-R 与表结构 |

## 二、仓库结构

```
javaee-cd-2026-24110741062-liuyixuan
├── src/com/grade
│   ├── util/DBUtil.java              # 数据访问层：连接、通用查询/更新、资源释放
│   ├── filter/AuthFilter.java        # 登录鉴权：未登录/越权统一跳回登录页
│   └── servlet/
│       ├── LoginServlet.java          # 登录 / 退出
│       ├── StudentServlet.java        # 学生本人成绩与名次
│       └── TeacherServlet.java        # 教师录入成绩、全班排名
├── WebContent
│   ├── WEB-INF/web.xml               # 过滤器与 Servlet 注册和 URL 映射（无注解配置）
│   ├── WEB-INF/lib/                  # 放 mysql 驱动 jar（见第 3 步）
│   ├── css/style.css
│   ├── login.jsp
│   ├── student.jsp
│   ├── teacher.jsp
│   └── error.jsp                      # 数据库／系统异常统一提示页
├── sql/schema.sql                    # 数据库脚本
├── AI_LOG.md
├── 需求文档.md
├── 架构与数据库文档.md
└── .gitignore
```

## 三、功能

- 教师登录后：按学科录入学生成绩（语文/数学/英语），查看全班成绩、平均分与班级排名。
- 学生登录后：查看本人三科成绩、平均分与班级名次。
- 权限：`AuthFilter` 拦截全部请求，未登录访问受保护页面跳回登录页，学生访问教师接口/页面直接拒绝；段落 Servlet 内再校一次 role。
- 异常：数据库连接或 SQL 失败时跳 `error.jsp` 统一提示，不会把故障伪装成「未找到该学生」。

## 四、环境要求

- JDK 8+
- Eclipse（Java EE 版）+ Tomcat 9
- MySQL 5.7 / 8.0

## 五、部署步骤（他机可复现）

### 第 1 步：初始化数据库

在 MySQL 中执行 `sql/schema.sql`，会创建数据库 `grade_db`、表 `teacher`、`student` 及示例数据：

```bash
mysql -uroot -p123456 < sql/schema.sql
```

或用 Navicat / SQLyog 打开 `schema.sql` 直接运行。

### 第 2 步：确认数据库连接配置

打开 `src/com/grade/util/DBUtil.java`，默认配置：

- 数据库：`grade_db`
- 用户名：`root`
- 密码：`123456`

用户名或密码不同时，改 `USER`、`PASSWORD` 两个常量即可；库地址不是本机时改 `URL`。

### 第 3 步：放入 MySQL 驱动 jar

把 `mysql-connector-j-8.0.33.jar` 放进 `WebContent/WEB-INF/lib/`。

> 驱动 jar 未纳入版本库（二进制依赖不进仓库）。可从 Maven 中央仓库下载：`https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.0.33/`

### 第 4 步：导入 Eclipse

1. 新建 **Dynamic Web Project**（项目名 `GradeSystem`），把本仓库 `src`、`WebContent` 两个目录内容原样拷入（仓库未提交 `.project` / `.classpath`，不能直接 Existing Projects 导入）。
2. `Window → Preferences → Server → Runtime Environments` 添加 Tomcat 9。

### 第 5 步：部署运行

右键项目 → `Run As → Run on Server`，选择 Tomcat 9，上下文路径设为 `/GradeSystem`。

### 第 6 步：访问

```
http://localhost:8080/GradeSystem/login.jsp
```

### 测试账号

| 身份 | 账号 | 密码 |
| --- | --- | --- |
| 教师 | t001 | 123456 |
| 学生 | 2021001（张三） | 123456 |

## 六、常见问题

- **中文乱码**：JSP 已设 UTF-8，Servlet 已 `setCharacterEncoding("UTF-8")`，库表为 utf8mb4。
- **连不上数据库**：确认 MySQL 已启动、`DBUtil` 账号密码正确、驱动 jar 已放入 lib；连接失败时页面会跳 `error.jsp` 并给出排查提示。
- **时区错误**：URL 已带 `serverTimezone=Asia/Shanghai`。
- **找不到驱动**：代码已做 5.x/8.x 双驱动兼容（先 `com.mysql.cj.jdbc.Driver`，失败回退 `com.mysql.jdbc.Driver`）。
- **一打开就跳回登录页**：这是 `AuthFilter` 的正常行为，请先用对应身份登录，或确认 `WEB-INF/web.xml` 中过滤器映射未被改动。

## 七、AI 使用声明

本项目在设计与实现过程中使用 AI 工具辅助（环境排错、模板代码、文档草稿），全部过程逐条记录于 `AI_LOG.md`，记录含提示要点、AI 产出、本人修改与验证结果；未采纳的方案及原因也在日志中说明。所有提交代码均经本人阅读、运行验证，可现场解释实现细节。
