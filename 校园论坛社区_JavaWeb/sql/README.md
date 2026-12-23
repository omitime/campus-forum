# 校园论坛社区数据库脚本

| 文件 | 内容 |
|---|---|
| `01_schema.sql` | 建库 + 10 张表的建表语句（含 `t_notice_read` 通知已读、`t_system_notice` 系统通知） |
| `02_seed.sql` | 初始化种子数据（用户、版块、帖子、回复、私信、点赞、插眼），会清空后重建这些表的数据 |
| `03_sensitive_words.sql` | 1091 条敏感词（由 `scripts/build-sensitive-words.ps1` 生成） |
| `campus_forum.sql` | 当前数据库 `campus_forum` 的完整导出（建表 + 数据，`mysqldump` 生成） |

## 导入方法（Windows 命令提示符，在 `校园论坛社区_JavaWeb` 目录下）

```cmd
mysql -u root < sql\01_schema.sql
mysql -u root < sql\02_seed.sql
mysql -u root < sql\03_sensitive_words.sql
```

或者用完整导出一次导入：

```cmd
mysql -u root < sql\campus_forum.sql
```

PowerShell 里可以这样写（把路径换成你的项目目录）：

```powershell
mysql -h 127.0.0.1 -P 3306 -u root -p -e "SOURCE D:/dsh/codex/git-forum/校园论坛社区_JavaWeb/sql/01_schema.sql"
mysql -h 127.0.0.1 -P 3306 -u root -p -e "SOURCE D:/dsh/codex/git-forum/校园论坛社区_JavaWeb/sql/02_seed.sql"
mysql -h 127.0.0.1 -P 3306 -u root -p -e "SOURCE D:/dsh/codex/git-forum/校园论坛社区_JavaWeb/sql/03_sensitive_words.sql"
```

> 本机连接参数：MySQL 8.0，`127.0.0.1:3306`，用户 `root`，密码 `root`。其它环境请按实际情况修改 `DBUtil.java` 或通过系统属性/环境变量覆盖。
>
> 注意：`01_schema.sql` 会删表重建，`02_seed.sql` 会清空并重置演示数据，答辩前不要随意执行。
