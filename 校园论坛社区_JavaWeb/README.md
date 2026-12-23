# 校园论坛社区 · JavaWeb 课程设计

> 选题：**校园论坛社区**　场景：学生按版块发帖回帖，管理员置顶加精、管理违规帖子。
> 技术：Servlet + JSP MVC + JDBC + MySQL 8.4

## 一、这是什么

这是把原来的「校园办」微信小程序思路，按 **JavaWeb 课程设计**的选题与实现要求改造成的
Servlet + JSP 原生 Web 工程：

- 原小程序工程 `D:\desktop\校园办_参赛材料\校园办_参赛材料\校园办_小程序源码工程` 未改动；
  本工程在 `C:\Deep Seek Harness project\校园论坛社区_JavaWeb`，是它的 JavaWeb 版。
- **已接入 MySQL 数据库**：`dao.jdbc` 下 10 个 `JdbcXxxDao` + `DBUtil`，`DaoFactory` 统一使用 JDBC 实现；
   数据库 `campus_forum` 共 10 张表（种子数据：5 用户 / 6 版块 / 30 帖 / 21 回复 / 1091 敏感词 / 5 私信 / 10 点赞 / 7 插眼 / 通知已读 / 系统通知）。
- 已按题目三条逐个落地：① 发帖、回帖与版块浏览；② 帖子分页、置顶与加精；③ 敏感词过滤与管理员删帖。
- 迭代新增：登录后右上角用户胶囊可点 → 我的页面 `/me`（我的发帖、别人对我的回复、修改昵称）；导航「版块广场」文案改为「首页」。
- 迭代新增：导航「消息」→ 消息通知（`/message`）：评论通知 `/message/comments`（收到新评论）和私信分开；私信会话 `/message/chat?peerId=` 可收发私信（`t_private_message` 表）。
- 迭代新增：帖子点赞、插眼（`t_post_like` / `t_post_watch`）；详情页按钮可切换，消息通知里有「点赞」「插眼」两个通知页（`/message/likes`、`/message/watches`）。
- 迭代新增：系统通知（`t_system_notice`）。管理员置顶、加精、删除用户帖子时，在帖子状态变更的同一事务内给作者写一条通知；消息中心 `/message/system` 可查看并标为已读。

## 二、快速运行

### 方式 A：本机 JDK 8 + Tomcat 9（已实测）

1. 编译并打包：
   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File scripts\build.ps1
   ```
   产出 `build\webapp`（可直接当 web 根目录）和 `dist\campus-forum.war`。
2. 在 Tomcat 9 中部署。最简单是新建 `conf\Catalina\localhost\campus_forum.xml`：
   ```xml
   <Context docBase="D:\your-path\校园论坛社区_JavaWeb\build\webapp" reloadable="false" />
   ```
3. 启动 Tomcat，访问 <http://127.0.0.1:8080/campus_forum/>。
4. 冒烟测试（等 Tomcat 启动后）：
   ```powershell
   powershell -NoProfile -ExecutionPolicy Bypass -File scripts\smoke-test.ps1
   ```
   需在**刚重启、数据为种子状态**的 Tomcat 上跑：脚本会创建/删除测试数据。

### 方式 B：Maven

`mvn clean package` 得到 `target/campus-forum.war`，放到 Tomcat 9 的 `webapps/` 即可。
（本机没有装 Maven，pom.xml 已给出，未实跑。）

### 演示账号（内存种子数据）

| 角色 | 用户名 | 密码 | 昵称 |
|---|---|---|---|
| 管理员 | `admin` | `admin123` | 论坛管家 |
| 学生 | `xiaoli` | `123456` | 李同学 |
| 学生 | `xiaowang` | `123456` | 王同学 |
| 学生 | `xiaozhang` | `123456` | 张同学 |
| 学生 | `chenchen` | `123456` | 陈同学 |

## 三、题目要求 → 实现对照

| 题目 | 实现 |
|---|---|
| ① 发帖、回帖与版块浏览 | 首页 `/home` → 全部帖子 `/post/all` / 帖子列表 `/post/list?boardId=&page=` → 详情 `/post/detail?id=` → 发帖 `/post/new` → 回帖 `POST /reply/create` |
| ② 帖子分页、置顶与加精 | `PageResult` 通用分页（每页 10 条，置顶优先 → 时间倒序）；管理员在详情页置顶/取消置顶、设精华/取消精华 |
| ③ 敏感词过滤与管理员删帖 | 发帖标题/正文、回帖均做敏感词替换（等长 `*`）；管理员可删任意帖子，作者可删自己的帖子（软删除） |
| 可能用到的技术：Servlet+JSP MVC | `servlet` 控制 → `service` 业务 → `dao` 数据访问；JSP 只在 `/WEB-INF/views` 展示 |
| JDBC、MySQL | MySQL 8.0 + Connector/J 8.0.33；10 张表，全程 `PreparedStatement`；连接信息见 `dao/jdbc/DBUtil.java` |
| Session | `loginUser` 存 `HttpSession`，登录/退出/登录态判断都走 Session |
| Filter | `EncodingFilter`（全站 UTF-8）→ `LoginFilter`（登录拦截 + 管理员拦截） |
| 实现要点：分页与回复数统计 | `PageResult` + `PostService.pageByBoard`；回复写入/删除与刷新 `t_post.reply_count` 在同一个 JDBC 事务内完成，楼层在事务内加锁取号 |
| 实现要点：查询与异常处理 | 帖子/回复列表 join 用户与版块；点赞/插眼/私信用户批量查询；DAO 统一 `try-with-resources`，SQL 异常抛 `DataAccessException`，不再吞异常返回空数据 |
| 实现要点：敏感词替换 | `SensitiveWordFilter`：归一化（去空白/零宽、全角转半角、小写）→ 白名单短语保护 → 命中 → 等长 `*`；词表预编译后缓存在内存，管理员增删时失效 |
| 实现要点：作者/管理员权限校验 | Filter 级管理员拦截 + Service 级 `requireAdmin` / `canDelete`；JSP 只是不显示按钮，不依赖它 |

## 四、目录结构

```
校园论坛社区_JavaWeb/
├─ README.md
├─ pom.xml                         （可选：Maven 打包）
├─ scripts/
│  ├─ build.ps1                    ← javac 编译 + build/webapp + dist/campus-forum.war
│  └─ smoke-test.ps1               ← 34 项端到端冒烟（实测 34/34 通过）
├─ src/main/java/com/campusforum/
│  ├─ entity/      User Board Post Reply SensitiveWord
│  ├─ dao/         10 个 DAO 接口 + DaoFactory + DataAccessException
│  │  └─ jdbc/     DBUtil + 10 个 JdbcXxxDao（PreparedStatement + try-with-resources）
│  ├─ service/     AuthService BoardService PostService ReplyService MessageService PostInteractionService SensitiveWordService
│  ├─ servlet/     HomeServlet AuthServlet PostServlet ReplyServlet MessageServlet MeServlet AdminServlet WordServlet
│  ├─ filter/      EncodingFilter LoginFilter
│  └─ util/        PageResult PasswordUtil SensitiveWordFilter WebUtil
└─ src/main/webapp/
   ├─ index.jsp
   ├─ static/css/style.css
   └─ WEB-INF/
       ├─ web.xml                  ← 2 个 Filter + 8 个 Servlet 的映射
       ├─ lib/jstl-1.2.jar
       ├─ lib/mysql-connector-j-8.0.33.jar
      └─ views/{home,auth,post,admin,error,common}/*.jsp
```

## 五、分层与关键设计

| 层 | 位置 | 只做 |
|---|---|---|
| 展示 | `src/main/webapp/WEB-INF/views/**/*.jsp` | 用 EL + JSTL 渲染；不写 SQL；页面放在 WEB-INF 下不能直接访问 |
| 控制 | `com.campusforum.servlet.*` | 取参数 → 调 Service → 设 request 属性 → forward/redirect |
| 业务 | `com.campusforum.service.*` | 校验、分页、敏感词替换、权限校验、回复数统计 |
| 数据 | `com.campusforum.dao.*` | 接口；`dao.jdbc` 实现，SQL 只写在这个包里 |

关键点：

1. **全站编码**：`EncodingFilter` 映射 `/*`，在 `web.xml` 里排在第一个；请求/响应 `UTF-8`。
2. **登录拦截**：`LoginFilter` 映射 `/*`。公开白名单（`/home`、`/post/list`、`/post/detail`、`/post/search`、`/auth/*`、`/static/*`）放行；
   其余未登录 → 302 到 `/auth/login?redirect=原地址`；已登录但非管理员访问 `/admin/**`、`/post/pin`、`/post/feature` → 403。
3. **分页**：`PageResult<T>`（data/pageNo/pageSize/totalCount/totalPages/hasPrev/hasNext），
   `PageResult.normalizePageNo` 把页码钳到 [1, totalPages]；每页固定 `PostService.PAGE_SIZE = 10`；
   查询层 `findPageByBoard(boardId, offset, limit)` 的排序：置顶 → `createdAt` 倒序 → id 倒序。
4. **回复数统计与事务**：`JdbcReplyDao.insertAndRefreshPostCount` 在一个事务里锁帖子行、取下一楼层、插回复、按 `count(*)` 刷新 `t_post.reply_count`；
   删回复用 `softDeleteAndRefreshPostCount` 在同一个事务里软删除并刷新计数。版块帖子数不存冗余列，由 `JdbcBoardDao.findAll` 一条 `LEFT JOIN + GROUP BY` 聚合查询算出。
5. **敏感词替换**：`SensitiveWordFilter.filter(text, words)` 先对原文归一化（全角→半角、去空白/零宽、小写），
   用命中下标映射回原文，把命中的字替换为等长 `*`（不拒绝发帖，只替换）；标题、正文、回复都过同一个方法。
6. **权限校验**：管理员操作在 Filter 层先挡（403）；Service 层再 `requireAdmin(...)` / `canDelete(...)` 复查；
   `PostService.delete` 允许「管理员 or 作者本人」，`ReplyService.delete` 同理。仅靠 JSP 隐藏按钮不算校验。
7. **删除**：所有删除都是 `deleted = true` 的软删除；列表/详情/计数统一排除已删。
8. **异常与资源**：DAO 全部用 `try-with-resources` 关闭连接/语句/结果集；SQL 异常包装成 `DataAccessException` 上抛，
   由容器 500 错误页显示，不再把“数据库连不上”伪装成“没有数据”。
9. **避免 N+1**：帖子查询 join 版块/用户；回复查询 join 用户和帖子；版块帖子数一次聚合；
   点赞/插眼用 `IN (...)` 批量统计数量和当前用户状态；私信会话批量查对方用户。
10. **系统通知**：`PostService.setPinned/setFeatured/delete` 生成 `SystemNotice`，
    由 `JdbcPostDao.updatePinned/updateFeatured/softDelete` 在同一个事务里更新帖子并写入 `t_system_notice`；
    只有“置顶 / 加精 / 删除”这三个正向操作通知作者，取消置顶/加精不通知，重复操作也不会重复写通知。

## 六、验证

- `scripts/build.ps1`：javac 编译 51 个 Java 文件 → `BUILD OK`；`dist/campus-forum.war` 已生成。
- `scripts/smoke-test.ps1` 在 JDK 8 + Tomcat 9.0.123 上实测 **34 passed, 0 failed**，覆盖：
  首页/版块、分页与超界页码、置顶排序、详情与回复、未登录拦截、登录→发帖→敏感词替换→回帖→回复数、
  学生 403、管理员置顶/加精/删帖、敏感词管理。
- 另测：注册、重复用户名、密码错误→提示。
- JDBC 接入实测：34/34 冒烟通过；发帖/回帖/敏感词/删帖均落 MySQL，重启 Tomcat 后数据仍在。

## 七、数据库接入说明

本机 MySQL 8.0（`root / root`，`127.0.0.1:3306`）。建库导数据：

```cmd
cd 校园论坛社区_JavaWeb
mysql -u root < sql\01_schema.sql
mysql -u root < sql\02_seed.sql
mysql -u root < sql\03_sensitive_words.sql
```

也可以直接导入 `sql\campus_forum.sql`（当前数据库的完整导出，建表 + 数据一次导入）。
注意 `01_schema.sql` / `02_seed.sql` 会重建或清空表，答辩前不要随意执行。

`03_sensitive_words.sql` 是敏感词库（1091 条），由 `scripts/build-sensitive-words.ps1`
从 [konsheng/Sensitive-lexicon](https://github.com/konsheng/Sensitive-lexicon)（MIT）生成：
取广告、色情、暴恐、涉枪涉爆四类，合并原有 12 个校园场景词，过滤通用词、单字词、超长词和
3 个字母以内的纯英文词（避免 `sm` 命中 `small` 这类误伤）。需要换词库或调整过滤规则时改脚本后重跑：

```powershell
git clone --depth 1 https://github.com/konsheng/Sensitive-lexicon.git $env:TEMP\Sensitive-lexicon
pwsh -NoProfile -File scripts\build-sensitive-words.ps1
```

脚本只生成 `sql/03_sensitive_words.sql`，词表只保留这一份数据源。

连接参数在 `src/main/java/com/campusforum/dao/jdbc/DBUtil.java`，默认 `root / root`，也可用系统属性
`campusforum.db.url/user/password` 或环境变量 `CAMPUS_FORUM_DB_URL/USER/PASSWORD` 覆盖；驱动 jar 已放进
`src/main/webapp/WEB-INF/lib/mysql-connector-j-8.0.33.jar`，`pom.xml` 也加了对应依赖。
