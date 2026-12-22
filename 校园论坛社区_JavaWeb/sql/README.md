# 校园论坛社区数据库脚本

| 文件 | 内容 |
|---|---|
| `01_schema.sql` | 建库 + 8 张表的建表语句 |
| `02_seed.sql` | 初始化种子数据（用户、版块、帖子、回复、敏感词、私信、点赞、插眼） |
| `campus_forum.sql` | 当前数据库 `campus_forum` 的完整导出（建表 + 数据，`mysqldump` 生成） |

## 导入方法（Windows 命令提示符，在 `校园论坛社区_JavaWeb` 目录下）

```cmd
mysql -u root < sql\01_schema.sql
mysql -u root < sql\02_seed.sql
```

或者用完整导出一次导入：

```cmd
mysql -u root < sql\campus_forum.sql
```

PowerShell 里可以这样写：

```powershell
mysql -h 127.0.0.1 -P 3306 -u root -e "SOURCE C:/Deep Seek Harness project/校园论坛社区_JavaWeb/校园论坛社区_JavaWeb/sql/01_schema.sql"
mysql -h 127.0.0.1 -P 3306 -u root -e "SOURCE C:/Deep Seek Harness project/校园论坛社区_JavaWeb/校园论坛社区_JavaWeb/sql/02_seed.sql"
```

> 本机连接参数：MySQL 8.4.9，`127.0.0.1:3306`，用户 `root`，空密码。其它环境请按实际情况修改。
