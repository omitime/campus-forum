-- =====================================================================
-- 校园论坛社区 · 种子数据（与 dao.memory.MemoryDatabase 完全一致）
-- 密码哈希算法：SHA-256("campus-forum:" + 明文)，小写十六进制
--   admin123 -> cf23fc7ba8c3296a9e0830fca5744559f9de0dda389f3600e43c1777a5143462
--   123456   -> 3a66263e3aec99a5b946abaabb78a6a69213f982d46b4898df1d15b70d41e13c
-- 用法：mysql -u root -p campus_forum < 02_seed.sql
-- =====================================================================

USE campus_forum;

-- 清空（保证可重复执行）
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE t_private_message;
TRUNCATE TABLE t_post_watch;
TRUNCATE TABLE t_post_like;
TRUNCATE TABLE t_reply;
TRUNCATE TABLE t_post;
TRUNCATE TABLE t_sensitive_word;
TRUNCATE TABLE t_board;
TRUNCATE TABLE t_user;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- 用户（5 个：1 管理员 + 4 学生）
-- ---------------------------------------------------------------------
INSERT INTO t_user (id, username, password_hash, nickname, role) VALUES
  (1, 'admin',     'cf23fc7ba8c3296a9e0830fca5744559f9de0dda389f3600e43c1777a5143462', '论坛管家', 'ADMIN'),
  (2, 'xiaoli',    '3a66263e3aec99a5b946abaabb78a6a69213f982d46b4898df1d15b70d41e13c', '李同学',   'USER'),
  (3, 'xiaowang',  '3a66263e3aec99a5b946abaabb78a6a69213f982d46b4898df1d15b70d41e13c', '王同学',   'USER'),
  (4, 'xiaozhang', '3a66263e3aec99a5b946abaabb78a6a69213f982d46b4898df1d15b70d41e13c', '张同学',   'USER'),
  (5, 'chenchen',  '3a66263e3aec99a5b946abaabb78a6a69213f982d46b4898df1d15b70d41e13c', '陈同学',   'USER');

-- ---------------------------------------------------------------------
-- 版块（6 个）
-- ---------------------------------------------------------------------
INSERT INTO t_board (id, name, description, sort_order) VALUES
  (1, '学习交流', '课程讨论、复习资料、考试经验分享', 1),
  (2, '二手闲置', '教材、数码和生活用品的转让与求购', 2),
  (3, '失物招领', '捡到东西、丢了东西，都来这里找一找', 3),
  (4, '校园生活', '食堂、宿舍、社团与身边事', 4),
  (5, '社团活动', '社团招新、活动预告与回顾', 5),
  (6, '意见建议', '对校园服务与论坛建设的建议', 6);

-- ---------------------------------------------------------------------
-- 帖子（30 个，与内存种子一致）
-- 注：board_id / author_id / pinned / featured 均按内存实现还原；
--     created_at 按内存种子的 hoursAgo 偏移还原：DATE_SUB(NOW(), INTERVAL x HOUR)。
-- ---------------------------------------------------------------------
INSERT INTO t_post (id, board_id, title, content, author_id, pinned, featured, created_at) VALUES
  (1, 1, '校园论坛社区发帖规范（必读）', '欢迎来到校园论坛社区！\n\n为维护良好的讨论氛围，请遵守以下约定：\n1. 按版块发帖，标题写清主题；\n2. 不发布广告、代写代考等违规信息；\n3. 尊重他人，理性讨论，不人身攻击；\n4. 优质帖子会被置顶或加精，违规帖子管理员有权删除。', 1, 1, 1, DATE_SUB(NOW(), INTERVAL 720 HOUR)),
  (2, 1, '高等数学（上）期末复习提纲整理（2026 秋）', '整理了一份高数期末复习提纲，按章节梳理重点公式和常见题型：\n第一章 函数与极限：两个重要极限、等价无穷小；\n第二章 导数与微分：复合函数求导、隐函数求导；\n第三章 中值定理与导数应用：拉格朗日中值定理、洛必达法则；\n第四章 不定积分：换元积分法、分部积分法。\n希望对大家有帮助，祝期末顺利！', 2, 0, 1, DATE_SUB(NOW(), INTERVAL 120 HOUR)),
  (3, 1, '数据结构实验三大家卡在哪了？', '实验三的二叉树遍历一直报空指针，递归的返回条件检查了好几遍。有没有同学已经调通的，求指点一下思路？', 3, 0, 0, DATE_SUB(NOW(), INTERVAL 30 HOUR)),
  (4, 1, '四级听力怎么练？求过来人经验', '最近在准备四级听力，总是跟不上节奏。大家有什么好用的练习方法或者资料推荐吗？', 4, 0, 0, DATE_SUB(NOW(), INTERVAL 26 HOUR)),
  (5, 1, '分享一个背单词的好方法', '用艾宾浩斯记忆曲线安排复习，每天新词加旧词滚动背，坚持下来效果很明显。大家可以试试。', 5, 0, 0, DATE_SUB(NOW(), INTERVAL 22 HOUR)),
  (6, 1, '计算机组成原理有往年题吗？', '下周就要考计组了，有没有学长学姐能分享一下往年的试卷或者复习重点？', 2, 0, 0, DATE_SUB(NOW(), INTERVAL 18 HOUR)),
  (7, 1, '图书馆四楼自习室还有位置吗', '想下午去自习，问一下现在图书馆四楼还有没有空位。', 3, 0, 0, DATE_SUB(NOW(), INTERVAL 14 HOUR)),
  (8, 1, '线性代数第三章最后一题怎么解', '课后习题第三章最后一题，矩阵相似对角化那一步卡住了，求详细过程。', 4, 0, 0, DATE_SUB(NOW(), INTERVAL 10 HOUR)),
  (9, 1, 'JavaWeb 课程设计有没有一起组队的', '准备做校园论坛社区的题目，Servlet + JSP 那一套，有没有同学想一起组队交流？', 5, 0, 0, DATE_SUB(NOW(), INTERVAL 8 HOUR)),
  (10, 1, '期末周约图书馆自习', '期末周打算天天泡图书馆，有没有一起的，互相监督。', 2, 0, 0, DATE_SUB(NOW(), INTERVAL 6 HOUR)),
  (11, 1, '有没有一起报计算机二级的', '报了今年下半年的计算机二级，想找人一起复习刷题。', 3, 0, 0, DATE_SUB(NOW(), INTERVAL 5 HOUR)),
  (12, 1, 'Linux 虚拟机装好了，记录一下踩坑', '在虚拟机里装好了 Ubuntu，记录几个踩过的坑：\n1. 安装时记得勾上“安装时联网更新”；\n2. 共享文件夹要在虚拟机设置里手动添加；\n3. 分辨率不对就装一下增强功能。', 4, 0, 0, DATE_SUB(NOW(), INTERVAL 4 HOUR)),
  (13, 1, '求推荐算法入门的书', '想利用假期学一点算法，有没有适合零基础入门的书或者网课推荐？', 5, 0, 0, DATE_SUB(NOW(), INTERVAL 3 HOUR)),
  (14, 2, '出九成新《数据结构（C 语言版）》', '大一下用的教材，九成新，没有笔记。15 元带走，图书馆门口面交。', 2, 0, 0, DATE_SUB(NOW(), INTERVAL 20 HOUR)),
  (15, 2, '求购一台二手显示器', '想要一台 24 寸左右的二手显示器，预算 300 以内，有出的同学请留言。', 3, 0, 0, DATE_SUB(NOW(), INTERVAL 16 HOUR)),
  (16, 2, '毕业学姐出一辆自行车', '毕业了，自行车便宜出。车况良好，带车锁，欢迎试骑。', 4, 0, 0, DATE_SUB(NOW(), INTERVAL 12 HOUR)),
  (17, 2, '全新四级真题卷，5 元出', '买多了，全新没拆封，5 元一本，有意者私聊。', 5, 0, 0, DATE_SUB(NOW(), INTERVAL 9 HOUR)),
  (18, 2, '收纳箱、台灯低价出', '宿舍整理出来的闲置：收纳箱 10 元，台灯 15 元，两个一起 20 元。', 2, 0, 0, DATE_SUB(NOW(), INTERVAL 7 HOUR)),
  (19, 2, '求购高等数学教材', '求购同济版《高等数学》上下册，有笔记也没关系，谢谢。', 3, 0, 0, DATE_SUB(NOW(), INTERVAL 6 HOUR)),
  (20, 3, '捡到一张校园卡，失主请联系我', '在一食堂门口捡到一张校园卡，姓名不方便公开。请失主描述一下卡面信息，我在图书馆一楼等你。', 2, 0, 0, DATE_SUB(NOW(), INTERVAL 12 HOUR)),
  (21, 3, '篮球场丢了钥匙，有人看到吗', '昨晚在篮球场打球丢了一串钥匙，上面挂着一个蓝色挂件，有捡到的同学麻烦留言。', 3, 0, 0, DATE_SUB(NOW(), INTERVAL 8 HOUR)),
  (22, 3, '图书馆二楼捡到一副耳机', '图书二楼靠窗的位置捡到一副白色耳机，已交到图书馆前台。', 4, 0, 0, DATE_SUB(NOW(), INTERVAL 5 HOUR)),
  (23, 4, '二食堂新出的麻辣香锅测评', '今天中午去试了二食堂新开的麻辣香锅，味道很不错，量大实惠，推荐微辣。', 5, 0, 0, DATE_SUB(NOW(), INTERVAL 6 HOUR)),
  (24, 4, '宿舍熄灯后太吵怎么办', '室友熄灯后还在打游戏开黑，外放声音很大。大家有没有好的沟通办法？', 2, 0, 0, DATE_SUB(NOW(), INTERVAL 5 HOUR)),
  (25, 4, '校园秋景随手拍', '秋天的校园真的很美，银杏大道黄了一整条，随手拍了几张，大家看看。', 3, 0, 0, DATE_SUB(NOW(), INTERVAL 4 HOUR)),
  (26, 5, '计算机协会本学期招新啦', '计算机协会本学期开始招新，有编程、设计、运维三个方向，欢迎有兴趣的同学报名参加。', 1, 0, 1, DATE_SUB(NOW(), INTERVAL 30 HOUR)),
  (27, 5, '周末羽毛球社团活动报名', '本周六下午三点，体育馆羽毛球社团有活动，有意参加的同学在下面留言报名。', 3, 0, 0, DATE_SUB(NOW(), INTERVAL 10 HOUR)),
  (28, 5, '话剧社年度公演《雷雨》预告', '话剧社年度公演《雷雨》将于下周五晚七点在大学生活动中心举行为大家带来精彩的演出，欢迎观看。', 2, 0, 0, DATE_SUB(NOW(), INTERVAL 6 HOUR)),
  (29, 6, '建议增加自习室插座', '图书馆自习室的座位很多没有插座，电脑和手机不方便充电，建议学校在自习室增加一些插座。', 4, 0, 0, DATE_SUB(NOW(), INTERVAL 12 HOUR)),
  (30, 6, '关于食堂排队问题的一点建议', '午饭高峰期二食堂排队太久，建议增加窗口或者错峰供应，希望学校考虑一下。', 5, 0, 0, DATE_SUB(NOW(), INTERVAL 8 HOUR));

-- ---------------------------------------------------------------------
-- 回复（21 条，与内存种子一致）
-- ---------------------------------------------------------------------
INSERT INTO t_reply (id, post_id, author_id, content, floor, created_at) VALUES
  (1, 1, 2, '已认真阅读，一定遵守论坛规范。', 1, DATE_SUB(NOW(), INTERVAL 700 HOUR)),
  (2, 1, 3, '支持！希望论坛越办越好。', 2, DATE_SUB(NOW(), INTERVAL 690 HOUR)),
  (3, 2, 3, '太及时了，正好要期末了，谢谢楼主！', 1, DATE_SUB(NOW(), INTERVAL 110 HOUR)),
  (4, 2, 4, '第三章的证明题总结得很清楚，已收藏。', 2, DATE_SUB(NOW(), INTERVAL 100 HOUR)),
  (5, 2, 5, '有没有线性代数的版本呀？', 3, DATE_SUB(NOW(), INTERVAL 90 HOUR)),
  (6, 3, 2, '可以先检查一下递归的终止条件，尤其是 root == null 的判断。', 1, DATE_SUB(NOW(), INTERVAL 28 HOUR)),
  (7, 3, 5, '我也是卡在这里，蹲一个答案。', 2, DATE_SUB(NOW(), INTERVAL 26 HOUR)),
  (8, 4, 3, '每天精听一篇真题听力，坚持一个月就有感觉。', 1, DATE_SUB(NOW(), INTERVAL 20 HOUR)),
  (9, 4, 2, '推荐先做真题，再精听错题。', 2, DATE_SUB(NOW(), INTERVAL 18 HOUR)),
  (10, 5, 4, '我用的艾宾浩斯记忆曲线，亲测有效。', 1, DATE_SUB(NOW(), INTERVAL 20 HOUR)),
  (11, 6, 4, '图书馆三楼有卖往年卷的，可以去找找。', 1, DATE_SUB(NOW(), INTERVAL 16 HOUR)),
  (12, 7, 5, '现在是下午，人不多，抓紧来。', 1, DATE_SUB(NOW(), INTERVAL 12 HOUR)),
  (13, 9, 2, '我也是 JavaWeb，可以一起！', 1, DATE_SUB(NOW(), INTERVAL 7 HOUR)),
  (14, 9, 3, '算我一个。', 2, DATE_SUB(NOW(), INTERVAL 6 HOUR)),
  (15, 12, 2, '感谢分享，收藏了。', 1, DATE_SUB(NOW(), INTERVAL 3 HOUR)),
  (16, 14, 5, '书还在吗？想要。', 1, DATE_SUB(NOW(), INTERVAL 18 HOUR)),
  (17, 16, 3, '自行车什么价格？', 1, DATE_SUB(NOW(), INTERVAL 10 HOUR)),
  (18, 20, 4, '同学你好，我丢的，已私信。', 1, DATE_SUB(NOW(), INTERVAL 11 HOUR)),
  (19, 23, 2, '明天去试试！', 1, DATE_SUB(NOW(), INTERVAL 5 HOUR)),
  (20, 26, 2, '计算机协会的活动不错，去年参加过。', 1, DATE_SUB(NOW(), INTERVAL 25 HOUR)),
  (21, 29, 2, '支持，自习室插座确实不够。', 1, DATE_SUB(NOW(), INTERVAL 10 HOUR));

-- ---------------------------------------------------------------------
-- 敏感词（12 个，与内存种子一致）
-- ---------------------------------------------------------------------
INSERT INTO t_sensitive_word (id, word) VALUES
  (1,  '代考'),
  (2,  '替考'),
  (3,  '代写论文'),
  (4,  '刷单'),
  (5,  '博彩'),
  (6,  '赌博'),
  (7,  '网贷'),
  (8,  '套现'),
  (9,  '传销'),
  (10, '办证'),
  (11, '售卖答案'),
  (12, '枪支');

-- ---------------------------------------------------------------------
-- 私信（演示数据：三个同学和李同学的私聊，共 3 条未读）
-- ---------------------------------------------------------------------
INSERT INTO t_private_message (id, from_user_id, to_user_id, content, is_read, created_at) VALUES
  (1, 2, 3, '高数复习提纲能发我一份吗？', 1, DATE_SUB(NOW(), INTERVAL 3 HOUR)),
  (2, 3, 2, '同学，你的高数复习提纲还有吗？', 0, DATE_SUB(NOW(), INTERVAL 2 HOUR)),
  (3, 4, 2, '周六下午图书馆门口交易可以吗', 0, DATE_SUB(NOW(), INTERVAL 5 HOUR)),
  (4, 5, 2, '我加一下你微信，发个定位', 0, DATE_SUB(NOW(), INTERVAL 19 HOUR)),
  (5, 2, 5, '好的，没问题', 1, DATE_SUB(NOW(), INTERVAL 20 HOUR));

-- ---------------------------------------------------------------------
-- 帖子点赞（演示数据）：xiaoli 的帖子被点赞 6 次
-- ---------------------------------------------------------------------
INSERT INTO t_post_like (id, post_id, user_id, created_at) VALUES
  (1, 2, 3, DATE_SUB(NOW(), INTERVAL 100 HOUR)),
  (2, 2, 4, DATE_SUB(NOW(), INTERVAL 99 HOUR)),
  (3, 2, 5, DATE_SUB(NOW(), INTERVAL 98 HOUR)),
  (4, 14, 3, DATE_SUB(NOW(), INTERVAL 18 HOUR)),
  (5, 14, 5, DATE_SUB(NOW(), INTERVAL 17 HOUR)),
  (6, 26, 4, DATE_SUB(NOW(), INTERVAL 28 HOUR)),
  (7, 1, 2, DATE_SUB(NOW(), INTERVAL 700 HOUR)),
  (8, 1, 3, DATE_SUB(NOW(), INTERVAL 690 HOUR)),
  (9, 3, 2, DATE_SUB(NOW(), INTERVAL 30 HOUR)),
  (10, 4, 2, DATE_SUB(NOW(), INTERVAL 20 HOUR));

-- ---------------------------------------------------------------------
-- 帖子插眼（演示数据）：xiaoli 的帖子被插眼 5 次
-- ---------------------------------------------------------------------
INSERT INTO t_post_watch (id, post_id, user_id, created_at) VALUES
  (1, 2, 3, DATE_SUB(NOW(), INTERVAL 95 HOUR)),
  (2, 2, 5, DATE_SUB(NOW(), INTERVAL 94 HOUR)),
  (3, 14, 4, DATE_SUB(NOW(), INTERVAL 16 HOUR)),
  (4, 26, 3, DATE_SUB(NOW(), INTERVAL 27 HOUR)),
  (5, 26, 5, DATE_SUB(NOW(), INTERVAL 26 HOUR)),
  (6, 1, 2, DATE_SUB(NOW(), INTERVAL 700 HOUR)),
  (7, 3, 4, DATE_SUB(NOW(), INTERVAL 29 HOUR));

-- ---------------------------------------------------------------------
-- 同步帖子回复数冗余字段（reply_count）
-- ---------------------------------------------------------------------

-- 浏览量按内存种子的公式还原：5 + id * 7 % 60
UPDATE t_post SET view_count = 5 + (id * 7 % 60) WHERE id <= 30;

UPDATE t_post p
  SET p.reply_count = (SELECT COUNT(*) FROM t_reply r WHERE r.post_id = p.id AND r.deleted = 0);

-- ---------------------------------------------------------------------
-- 同步版块帖子数冗余字段（post_count）
-- ---------------------------------------------------------------------
UPDATE t_board b
  SET b.post_count = (SELECT COUNT(*) FROM t_post p WHERE p.board_id = b.id AND p.deleted = 0);

-- ---------------------------------------------------------------------
-- 重置自增（让下次插入从最大值+1 开始，避免与种子 id 冲突）
-- ---------------------------------------------------------------------
ALTER TABLE t_user           AUTO_INCREMENT = 100;
ALTER TABLE t_board          AUTO_INCREMENT = 100;
ALTER TABLE t_post           AUTO_INCREMENT = 100;
ALTER TABLE t_reply          AUTO_INCREMENT = 100;
ALTER TABLE t_sensitive_word AUTO_INCREMENT = 100;
ALTER TABLE t_private_message AUTO_INCREMENT = 100;
ALTER TABLE t_post_like AUTO_INCREMENT = 100;
ALTER TABLE t_post_watch AUTO_INCREMENT = 100;
