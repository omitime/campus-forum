-- MySQL dump 10.13  Distrib 8.4.9, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: campus_forum
-- ------------------------------------------------------
-- Server version	8.4.9

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `campus_forum`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `campus_forum` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `campus_forum`;

--
-- Table structure for table `t_board`
--

DROP TABLE IF EXISTS `t_board`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_board` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(50) NOT NULL COMMENT '版块名',
  `description` varchar(200) NOT NULL DEFAULT '' COMMENT '版块描述',
  `sort_order` int NOT NULL DEFAULT '0' COMMENT '排序（越小越靠前）',
  `post_count` int NOT NULL DEFAULT '0' COMMENT '帖子数（冗余统计）',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='版块表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `t_board`
--

LOCK TABLES `t_board` WRITE;
/*!40000 ALTER TABLE `t_board` DISABLE KEYS */;
INSERT INTO `t_board` VALUES (1,'学习交流','课程讨论、复习资料、考试经验分享',1,13),(2,'二手闲置','教材、数码和生活用品的转让与求购',2,6),(3,'失物招领','捡到东西、丢了东西，都来这里找一找',3,3),(4,'校园生活','食堂、宿舍、社团与身边事',4,3),(5,'社团活动','社团招新、活动预告与回顾',5,3),(6,'意见建议','对校园服务与论坛建设的建议',6,2);
/*!40000 ALTER TABLE `t_board` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `t_post`
--

DROP TABLE IF EXISTS `t_post`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_post` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `board_id` bigint NOT NULL COMMENT '所属版块',
  `title` varchar(200) NOT NULL COMMENT '标题',
  `content` text NOT NULL COMMENT '正文',
  `author_id` bigint NOT NULL COMMENT '作者（用户 id）',
  `pinned` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否置顶',
  `featured` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否加精',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否软删除',
  `reply_count` int NOT NULL DEFAULT '0' COMMENT '回复数',
  `view_count` int NOT NULL DEFAULT '0' COMMENT '浏览数',
  `delete_reason` varchar(200) DEFAULT NULL COMMENT '删除原因',
  `deleted_by_name` varchar(50) DEFAULT NULL COMMENT '删除人昵称',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发帖时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_board` (`board_id`,`deleted`,`pinned`,`created_at`),
  KEY `idx_author` (`author_id`),
  KEY `idx_search` (`title`,`content`(191))
) ENGINE=InnoDB AUTO_INCREMENT=101 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='帖子表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `t_post`
--

LOCK TABLES `t_post` WRITE;
/*!40000 ALTER TABLE `t_post` DISABLE KEYS */;
INSERT INTO `t_post` VALUES (1,1,'校园论坛社区发帖规范（必读）','欢迎来到校园论坛社区！\n\n为维护良好的讨论氛围，请遵守以下约定：\n1. 按版块发帖，标题写清主题；\n2. 不发布广告、代写代考等违规信息；\n3. 尊重他人，理性讨论，不人身攻击；\n4. 优质帖子会被置顶或加精，违规帖子管理员有权删除。',1,1,1,0,2,12,NULL,NULL,'2026-11-21 22:31:46','2026-12-21 22:31:46'),(2,1,'高等数学（上）期末复习提纲整理（2026 秋）','整理了一份高数期末复习提纲，按章节梳理重点公式和常见题型：\n第一章 函数与极限：两个重要极限、等价无穷小；\n第二章 导数与微分：复合函数求导、隐函数求导；\n第三章 中值定理与导数应用：拉格朗日中值定理、洛必达法则；\n第四章 不定积分：换元积分法、分部积分法。\n希望对大家有帮助，祝期末顺利！',2,0,1,0,3,25,NULL,NULL,'2026-12-16 22:31:46','2026-12-21 22:44:05'),(3,1,'数据结构实验三大家卡在哪了？','实验三的二叉树遍历一直报空指针，递归的返回条件检查了好几遍。有没有同学已经调通的，求指点一下思路？',3,0,0,0,2,26,NULL,NULL,'2026-12-20 16:31:46','2026-12-21 22:31:46'),(4,1,'四级听力怎么练？求过来人经验','最近在准备四级听力，总是跟不上节奏。大家有什么好用的练习方法或者资料推荐吗？',4,0,0,0,2,33,NULL,NULL,'2026-12-20 20:31:46','2026-12-21 22:31:46'),(5,1,'分享一个背单词的好方法','用艾宾浩斯记忆曲线安排复习，每天新词加旧词滚动背，坚持下来效果很明显。大家可以试试。',5,0,0,0,1,40,NULL,NULL,'2026-12-21 00:31:46','2026-12-21 22:31:46'),(6,1,'计算机组成原理有往年题吗？','下周就要考计组了，有没有学长学姐能分享一下往年的试卷或者复习重点？',2,0,0,0,1,47,NULL,NULL,'2026-12-21 04:31:46','2026-12-21 22:31:46'),(7,1,'图书馆四楼自习室还有位置吗','想下午去自习，问一下现在图书馆四楼还有没有空位。',3,0,0,0,1,54,NULL,NULL,'2026-12-21 08:31:46','2026-12-21 22:31:46'),(8,1,'线性代数第三章最后一题怎么解','课后习题第三章最后一题，矩阵相似对角化那一步卡住了，求详细过程。',4,0,0,0,0,61,NULL,NULL,'2026-12-21 12:31:46','2026-12-21 22:31:46'),(9,1,'JavaWeb 课程设计有没有一起组队的','准备做校园论坛社区的题目，Servlet + JSP 那一套，有没有同学想一起组队交流？',5,0,0,0,2,8,NULL,NULL,'2026-12-21 14:31:46','2026-12-21 22:31:46'),(10,1,'期末周约图书馆自习','期末周打算天天泡图书馆，有没有一起的，互相监督。',2,0,0,0,0,15,NULL,NULL,'2026-12-21 16:31:46','2026-12-21 22:31:46'),(11,1,'有没有一起报计算机二级的','报了今年下半年的计算机二级，想找人一起复习刷题。',3,0,0,0,0,22,NULL,NULL,'2026-12-21 17:31:46','2026-12-21 22:31:46'),(12,1,'Linux 虚拟机装好了，记录一下踩坑','在虚拟机里装好了 Ubuntu，记录几个踩过的坑：\n1. 安装时记得勾上“安装时联网更新”；\n2. 共享文件夹要在虚拟机设置里手动添加；\n3. 分辨率不对就装一下增强功能。',4,0,0,0,1,29,NULL,NULL,'2026-12-21 18:31:46','2026-12-21 22:31:46'),(13,1,'求推荐算法入门的书','想利用假期学一点算法，有没有适合零基础入门的书或者网课推荐？',5,0,0,0,0,36,NULL,NULL,'2026-12-21 19:31:46','2026-12-21 22:31:46'),(14,2,'出九成新《数据结构（C 语言版）》','大一下用的教材，九成新，没有笔记。15 元带走，图书馆门口面交。',2,0,0,0,1,45,NULL,NULL,'2026-12-21 02:31:46','2026-12-21 23:03:43'),(15,2,'求购一台二手显示器','想要一台 24 寸左右的二手显示器，预算 300 以内，有出的同学请留言。',3,0,0,0,0,50,NULL,NULL,'2026-12-21 06:31:46','2026-12-21 22:31:46'),(16,2,'毕业学姐出一辆自行车','毕业了，自行车便宜出。车况良好，带车锁，欢迎试骑。',4,0,0,0,1,57,NULL,NULL,'2026-12-21 10:31:46','2026-12-21 22:31:46'),(17,2,'全新四级真题卷，5 元出','买多了，全新没拆封，5 元一本，有意者私聊。',5,0,0,0,0,64,NULL,NULL,'2026-12-21 13:31:46','2026-12-21 22:31:46'),(18,2,'收纳箱、台灯低价出','宿舍整理出来的闲置：收纳箱 10 元，台灯 15 元，两个一起 20 元。',2,0,0,0,0,11,NULL,NULL,'2026-12-21 15:31:46','2026-12-21 22:31:46'),(19,2,'求购高等数学教材','求购同济版《高等数学》上下册，有笔记也没关系，谢谢。',3,0,0,0,0,18,NULL,NULL,'2026-12-21 16:31:46','2026-12-21 22:31:46'),(20,3,'捡到一张校园卡，失主请联系我','在一食堂门口捡到一张校园卡，姓名不方便公开。请失主描述一下卡面信息，我在图书馆一楼等你。',2,0,0,0,1,28,NULL,NULL,'2026-12-21 10:31:46','2026-12-21 23:04:56'),(21,3,'篮球场丢了钥匙，有人看到吗','昨晚在篮球场打球丢了一串钥匙，上面挂着一个蓝色挂件，有捡到的同学麻烦留言。',3,0,0,0,0,32,NULL,NULL,'2026-12-21 14:31:46','2026-12-21 22:31:46'),(22,3,'图书馆二楼捡到一副耳机','图书二楼靠窗的位置捡到一副白色耳机，已交到图书馆前台。',4,0,0,0,0,39,NULL,NULL,'2026-12-21 17:31:46','2026-12-21 22:31:46'),(23,4,'二食堂新出的麻辣香锅测评','今天中午去试了二食堂新开的麻辣香锅，味道很不错，量大实惠，推荐微辣。',5,0,0,0,1,46,NULL,NULL,'2026-12-21 16:31:46','2026-12-21 22:31:46'),(24,4,'宿舍熄灯后太吵怎么办','室友熄灯后还在打游戏开黑，外放声音很大。大家有没有好的沟通办法？',2,0,0,0,0,53,NULL,NULL,'2026-12-21 17:31:46','2026-12-21 22:31:46'),(25,4,'校园秋景随手拍','秋天的校园真的很美，银杏大道黄了一整条，随手拍了几张，大家看看。',3,0,0,0,0,60,NULL,NULL,'2026-12-21 18:31:46','2026-12-21 22:31:46'),(26,5,'计算机协会本学期招新啦','计算机协会本学期开始招新，有编程、设计、运维三个方向，欢迎有兴趣的同学报名参加。',1,0,1,0,1,7,NULL,NULL,'2026-12-20 16:31:46','2026-12-21 22:31:46'),(27,5,'周末羽毛球社团活动报名','本周六下午三点，体育馆羽毛球社团有活动，有意参加的同学在下面留言报名。',3,0,0,0,0,14,NULL,NULL,'2026-12-21 12:31:46','2026-12-21 22:31:46'),(28,5,'话剧社年度公演《雷雨》预告','话剧社年度公演《雷雨》将于下周五晚七点在大学生活动中心举行为大家带来精彩的演出，欢迎观看。',2,0,0,0,0,21,NULL,NULL,'2026-12-21 16:31:46','2026-12-21 22:31:46'),(29,6,'建议增加自习室插座','图书馆自习室的座位很多没有插座，电脑和手机不方便充电，建议学校在自习室增加一些插座。',4,0,0,0,1,28,NULL,NULL,'2026-12-21 10:31:46','2026-12-21 22:31:46'),(30,6,'关于食堂排队问题的一点建议','午饭高峰期二食堂排队太久，建议增加窗口或者错峰供应，希望学校考虑一下。',5,0,0,0,0,35,NULL,NULL,'2026-12-21 14:31:46','2026-12-21 22:31:46'),(100,1,'1','1',2,0,0,0,1,6,NULL,NULL,'2026-12-21 19:05:10','2026-12-21 22:43:46');
/*!40000 ALTER TABLE `t_post` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `t_post_like`
--

DROP TABLE IF EXISTS `t_post_like`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_post_like` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `post_id` bigint NOT NULL COMMENT '帖子 id',
  `user_id` bigint NOT NULL COMMENT '点赞人（用户 id）',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_like` (`post_id`,`user_id`),
  KEY `idx_like_user` (`user_id`),
  KEY `idx_like_time` (`created_at`)
) ENGINE=InnoDB AUTO_INCREMENT=102 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='帖子点赞表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `t_post_like`
--

LOCK TABLES `t_post_like` WRITE;
/*!40000 ALTER TABLE `t_post_like` DISABLE KEYS */;
INSERT INTO `t_post_like` VALUES (1,2,3,'2026-12-17 18:31:46'),(2,2,4,'2026-12-17 19:31:46'),(3,2,5,'2026-12-17 20:31:46'),(4,14,3,'2026-12-21 04:31:46'),(5,14,5,'2026-12-21 05:31:46'),(6,26,4,'2026-12-20 18:31:46'),(7,1,2,'2026-11-22 18:31:46'),(8,1,3,'2026-11-23 04:31:46'),(9,3,2,'2026-12-20 16:31:46'),(10,4,2,'2026-12-21 02:31:46'),(101,100,2,'2026-12-21 22:43:40');
/*!40000 ALTER TABLE `t_post_like` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `t_post_watch`
--

DROP TABLE IF EXISTS `t_post_watch`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_post_watch` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `post_id` bigint NOT NULL COMMENT '帖子 id',
  `user_id` bigint NOT NULL COMMENT '插眼人（用户 id）',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '插眼时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_post_watch` (`post_id`,`user_id`),
  KEY `idx_watch_user` (`user_id`),
  KEY `idx_watch_time` (`created_at`)
) ENGINE=InnoDB AUTO_INCREMENT=102 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='帖子插眼表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `t_post_watch`
--

LOCK TABLES `t_post_watch` WRITE;
/*!40000 ALTER TABLE `t_post_watch` DISABLE KEYS */;
INSERT INTO `t_post_watch` VALUES (1,2,3,'2026-12-17 23:31:46'),(2,2,5,'2026-12-18 00:31:46'),(3,14,4,'2026-12-21 06:31:46'),(4,26,3,'2026-12-20 19:31:46'),(5,26,5,'2026-12-20 20:31:46'),(6,1,2,'2026-11-22 18:31:46'),(7,3,4,'2026-12-20 17:31:46'),(101,100,2,'2026-12-21 22:43:41');
/*!40000 ALTER TABLE `t_post_watch` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `t_private_message`
--

DROP TABLE IF EXISTS `t_private_message`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_private_message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `from_user_id` bigint NOT NULL COMMENT '发送人（用户 id）',
  `to_user_id` bigint NOT NULL COMMENT '接收人（用户 id）',
  `content` varchar(1000) NOT NULL COMMENT '私信内容',
  `is_read` tinyint(1) NOT NULL DEFAULT '0' COMMENT '接收人是否已读',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  PRIMARY KEY (`id`),
  KEY `idx_private_dialog` (`from_user_id`,`to_user_id`,`created_at`),
  KEY `idx_private_to` (`to_user_id`,`is_read`)
) ENGINE=InnoDB AUTO_INCREMENT=101 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='私信表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `t_private_message`
--

LOCK TABLES `t_private_message` WRITE;
/*!40000 ALTER TABLE `t_private_message` DISABLE KEYS */;
INSERT INTO `t_private_message` VALUES (1,2,3,'高数复习提纲能发我一份吗？',1,'2026-12-21 19:31:46'),(2,3,2,'同学，你的高数复习提纲还有吗？',1,'2026-12-21 20:31:46'),(3,4,2,'周六下午图书馆门口交易可以吗',1,'2026-12-21 17:31:46'),(4,5,2,'我加一下你微信，发个定位',1,'2026-12-21 03:31:46'),(5,2,5,'好的，没问题',1,'2026-12-21 02:31:46'),(100,2,3,'Happy',0,'2026-12-21 21:47:23');
/*!40000 ALTER TABLE `t_private_message` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `t_reply`
--

DROP TABLE IF EXISTS `t_reply`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_reply` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `post_id` bigint NOT NULL COMMENT '所属帖子',
  `author_id` bigint NOT NULL COMMENT '回复人（用户 id）',
  `content` varchar(2000) NOT NULL COMMENT '回复内容',
  `floor` int NOT NULL DEFAULT '1' COMMENT '楼层号',
  `deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否软删除',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '回复时间',
  PRIMARY KEY (`id`),
  KEY `idx_post` (`post_id`,`deleted`,`created_at`),
  KEY `idx_author` (`author_id`)
) ENGINE=InnoDB AUTO_INCREMENT=101 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='回复表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `t_reply`
--

LOCK TABLES `t_reply` WRITE;
/*!40000 ALTER TABLE `t_reply` DISABLE KEYS */;
INSERT INTO `t_reply` VALUES (1,1,2,'已认真阅读，一定遵守论坛规范。',1,0,'2026-11-22 18:31:46'),(2,1,3,'支持！希望论坛越办越好。',2,0,'2026-11-23 04:31:46'),(3,2,3,'太及时了，正好要期末了，谢谢楼主！',1,0,'2026-12-17 08:31:46'),(4,2,4,'第三章的证明题总结得很清楚，已收藏。',2,0,'2026-12-17 18:31:46'),(5,2,5,'有没有线性代数的版本呀？',3,0,'2026-12-18 04:31:46'),(6,3,2,'可以先检查一下递归的终止条件，尤其是 root == null 的判断。',1,0,'2026-12-20 18:31:46'),(7,3,5,'我也是卡在这里，蹲一个答案。',2,0,'2026-12-20 20:31:46'),(8,4,3,'每天精听一篇真题听力，坚持一个月就有感觉。',1,0,'2026-12-21 02:31:46'),(9,4,2,'推荐先做真题，再精听错题。',2,0,'2026-12-21 04:31:46'),(10,5,4,'我用的艾宾浩斯记忆曲线，亲测有效。',1,0,'2026-12-21 02:31:46'),(11,6,4,'图书馆三楼有卖往年卷的，可以去找找。',1,0,'2026-12-21 06:31:46'),(12,7,5,'现在是下午，人不多，抓紧来。',1,0,'2026-12-21 10:31:46'),(13,9,2,'我也是 JavaWeb，可以一起！',1,0,'2026-12-21 15:31:46'),(14,9,3,'算我一个。',2,0,'2026-12-21 16:31:46'),(15,12,2,'感谢分享，收藏了。',1,0,'2026-12-21 19:31:46'),(16,14,5,'书还在吗？想要。',1,0,'2026-12-21 04:31:46'),(17,16,3,'自行车什么价格？',1,0,'2026-12-21 12:31:46'),(18,20,4,'同学你好，我丢的，已私信。',1,0,'2026-12-21 11:31:46'),(19,23,2,'明天去试试！',1,0,'2026-12-21 17:31:46'),(20,26,2,'计算机协会的活动不错，去年参加过。',1,0,'2026-12-20 21:31:46'),(21,29,2,'支持，自习室插座确实不够。',1,0,'2026-12-21 12:31:46'),(100,100,2,'2',1,0,'2026-12-21 22:43:46');
/*!40000 ALTER TABLE `t_reply` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `t_sensitive_word`
--

DROP TABLE IF EXISTS `t_sensitive_word`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_sensitive_word` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `word` varchar(50) NOT NULL COMMENT '敏感词',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_word` (`word`)
) ENGINE=InnoDB AUTO_INCREMENT=100 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='敏感词表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `t_sensitive_word`
--

LOCK TABLES `t_sensitive_word` WRITE;
/*!40000 ALTER TABLE `t_sensitive_word` DISABLE KEYS */;
INSERT INTO `t_sensitive_word` VALUES (1,'代考','2026-12-21 22:31:46'),(2,'替考','2026-12-21 22:31:46'),(3,'代写论文','2026-12-21 22:31:46'),(4,'刷单','2026-12-21 22:31:46'),(5,'博彩','2026-12-21 22:31:46'),(6,'赌博','2026-12-21 22:31:46'),(7,'网贷','2026-12-21 22:31:46'),(8,'套现','2026-12-21 22:31:46'),(9,'传销','2026-12-21 22:31:46'),(10,'办证','2026-12-21 22:31:46'),(11,'售卖答案','2026-12-21 22:31:46'),(12,'枪支','2026-12-21 22:31:46');
/*!40000 ALTER TABLE `t_sensitive_word` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `t_user`
--

DROP TABLE IF EXISTS `t_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `t_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(50) NOT NULL COMMENT '登录名，唯一',
  `password_hash` varchar(128) NOT NULL COMMENT '密码哈希（SHA-256）',
  `nickname` varchar(50) NOT NULL COMMENT '昵称',
  `role` varchar(10) NOT NULL DEFAULT 'USER' COMMENT '角色 USER/ADMIN',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=101 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `t_user`
--

LOCK TABLES `t_user` WRITE;
/*!40000 ALTER TABLE `t_user` DISABLE KEYS */;
INSERT INTO `t_user` VALUES (1,'admin','cf23fc7ba8c3296a9e0830fca5744559f9de0dda389f3600e43c1777a5143462','论坛管家','ADMIN','2026-12-21 22:31:46'),(2,'xiaoli','3a66263e3aec99a5b946abaabb78a6a69213f982d46b4898df1d15b70d41e13c','李同学','USER','2026-12-21 22:31:46'),(3,'xiaowang','3a66263e3aec99a5b946abaabb78a6a69213f982d46b4898df1d15b70d41e13c','王同学','USER','2026-12-21 22:31:46'),(4,'xiaozhang','3a66263e3aec99a5b946abaabb78a6a69213f982d46b4898df1d15b70d41e13c','张同学','USER','2026-12-21 22:31:46'),(5,'chenchen','3a66263e3aec99a5b946abaabb78a6a69213f982d46b4898df1d15b70d41e13c','陈同学','USER','2026-12-21 22:31:46'),(100,'123','3a66263e3aec99a5b946abaabb78a6a69213f982d46b4898df1d15b70d41e13c','12','USER','2026-12-22 09:45:13');
/*!40000 ALTER TABLE `t_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'campus_forum'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-22  9:59:56
