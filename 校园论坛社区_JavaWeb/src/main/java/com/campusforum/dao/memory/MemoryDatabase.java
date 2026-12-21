package com.campusforum.dao.memory;

import com.campusforum.entity.Board;
import com.campusforum.entity.Post;
import com.campusforum.entity.Reply;
import com.campusforum.entity.SensitiveWord;
import com.campusforum.entity.User;
import com.campusforum.util.PasswordUtil;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 内存数据仓库 —— 本期“先不做数据库”的临时数据层。
 *
 * 整个进程一份（单例），Tomcat 运行期间数据保存在内存里，重启即恢复种子数据。
 * 它只被 dao.memory 下的 MemoryXxxDao 使用；Service 层只认 DAO 接口。
 *
 * 【下一阶段】接入 JDBC + MySQL 后，这个类连同 dao.memory 包整个删除即可。
 */
public final class MemoryDatabase {

    private static final MemoryDatabase INSTANCE = new MemoryDatabase();

    private final List<User> users = new ArrayList<>();
    private final List<Board> boards = new ArrayList<>();
    private final List<Post> posts = new ArrayList<>();
    private final List<Reply> replies = new ArrayList<>();
    private final List<SensitiveWord> words = new ArrayList<>();

    private long userSeq = 0;
    private long boardSeq = 0;
    private long postSeq = 0;
    private long replySeq = 0;
    private long wordSeq = 0;

    private MemoryDatabase() {
        seed();
    }

    public static MemoryDatabase getInstance() {
        return INSTANCE;
    }

    public List<User> users() {
        return users;
    }

    public List<Board> boards() {
        return boards;
    }

    public List<Post> posts() {
        return posts;
    }

    public List<Reply> replies() {
        return replies;
    }

    public List<SensitiveWord> words() {
        return words;
    }

    public long nextUserId() {
        return ++userSeq;
    }

    public long nextBoardId() {
        return ++boardSeq;
    }

    public long nextPostId() {
        return ++postSeq;
    }

    public long nextReplyId() {
        return ++replySeq;
    }

    public long nextWordId() {
        return ++wordSeq;
    }

    // ------------------------------------------------------------------
    // 种子数据（演示用，方便打开页面就能看到内容）
    // ------------------------------------------------------------------

    private void seed() {
        User admin = seedUser("admin", "admin123", "论坛管家", User.ROLE_ADMIN);
        User li = seedUser("xiaoli", "123456", "李同学", User.ROLE_USER);
        User wang = seedUser("xiaowang", "123456", "王同学", User.ROLE_USER);
        User zhang = seedUser("xiaozhang", "123456", "张同学", User.ROLE_USER);
        User chen = seedUser("chenchen", "123456", "陈同学", User.ROLE_USER);

        Board study = seedBoard("学习交流", "课程讨论、复习资料、考试经验分享", 1);
        Board market = seedBoard("二手闲置", "教材、数码和生活用品的转让与求购", 2);
        Board lost = seedBoard("失物招领", "捡到东西、丢了东西，都来这里找一找", 3);
        Board life = seedBoard("校园生活", "食堂、宿舍、社团与身边事", 4);
        Board club = seedBoard("社团活动", "社团招新、活动预告与回顾", 5);
        Board advice = seedBoard("意见建议", "对校园服务与论坛建设的建议", 6);

        long p1 = seedPost(study.getId(), admin.getId(), "校园论坛社区发帖规范（必读）",
                "欢迎来到校园论坛社区！\n\n为维护良好的讨论氛围，请遵守以下约定：\n1. 按版块发帖，标题写清主题；\n2. 不发布广告、代写代考等违规信息；\n3. 尊重他人，理性讨论，不人身攻击；\n4. 优质帖子会被置顶或加精，违规帖子管理员有权删除。",
                720, true, true);
        long p2 = seedPost(study.getId(), li.getId(), "高等数学（上）期末复习提纲整理（2026 秋）",
                "整理了一份高数期末复习提纲，按章节梳理重点公式和常见题型：\n第一章 函数与极限：两个重要极限、等价无穷小；\n第二章 导数与微分：复合函数求导、隐函数求导；\n第三章 中值定理与导数应用：拉格朗日中值定理、洛必达法则；\n第四章 不定积分：换元积分法、分部积分法。\n希望对大家有帮助，祝期末顺利！",
                120, false, true);
        long p3 = seedPost(study.getId(), wang.getId(), "数据结构实验三大家卡在哪了？",
                "实验三的二叉树遍历一直报空指针，递归的返回条件检查了好几遍。有没有同学已经调通的，求指点一下思路？",
                30, false, false);
        long p4 = seedPost(study.getId(), zhang.getId(), "四级听力怎么练？求过来人经验",
                "最近在准备四级听力，总是跟不上节奏。大家有什么好用的练习方法或者资料推荐吗？",
                26, false, false);
        long p5 = seedPost(study.getId(), chen.getId(), "分享一个背单词的好方法",
                "用艾宾浩斯记忆曲线安排复习，每天新词加旧词滚动背，坚持下来效果很明显。大家可以试试。",
                22, false, false);
        long p6 = seedPost(study.getId(), li.getId(), "计算机组成原理有往年题吗？",
                "下周就要考计组了，有没有学长学姐能分享一下往年的试卷或者复习重点？",
                18, false, false);
        long p7 = seedPost(study.getId(), wang.getId(), "图书馆四楼自习室还有位置吗",
                "想下午去自习，问一下现在图书馆四楼还有没有空位。",
                14, false, false);
        long p8 = seedPost(study.getId(), zhang.getId(), "线性代数第三章最后一题怎么解",
                "课后习题第三章最后一题，矩阵相似对角化那一步卡住了，求详细过程。",
                10, false, false);
        long p9 = seedPost(study.getId(), chen.getId(), "JavaWeb 课程设计有没有一起组队的",
                "准备做校园论坛社区的题目，Servlet + JSP 那一套，有没有同学想一起组队交流？",
                8, false, false);
        long p10 = seedPost(study.getId(), li.getId(), "期末周约图书馆自习",
                "期末周打算天天泡图书馆，有没有一起的，互相监督。",
                6, false, false);
        long p11 = seedPost(study.getId(), wang.getId(), "有没有一起报计算机二级的",
                "报了今年下半年的计算机二级，想找人一起复习刷题。",
                5, false, false);
        long p12 = seedPost(study.getId(), zhang.getId(), "Linux 虚拟机装好了，记录一下踩坑",
                "在虚拟机里装好了 Ubuntu，记录几个踩过的坑：\n1. 安装时记得勾上“安装时联网更新”；\n2. 共享文件夹要在虚拟机设置里手动添加；\n3. 分辨率不对就装一下增强功能。",
                4, false, false);
        long p13 = seedPost(study.getId(), chen.getId(), "求推荐算法入门的书",
                "想利用假期学一点算法，有没有适合零基础入门的书或者网课推荐？",
                3, false, false);

        long p14 = seedPost(market.getId(), li.getId(), "出九成新《数据结构（C 语言版）》",
                "大一下用的教材，九成新，没有笔记。15 元带走，图书馆门口面交。",
                20, false, false);
        long p15 = seedPost(market.getId(), wang.getId(), "求购一台二手显示器",
                "想要一台 24 寸左右的二手显示器，预算 300 以内，有出的同学请留言。",
                16, false, false);
        long p16 = seedPost(market.getId(), zhang.getId(), "毕业学姐出一辆自行车",
                "毕业了，自行车便宜出。车况良好，带车锁，欢迎试骑。",
                12, false, false);
        long p17 = seedPost(market.getId(), chen.getId(), "全新四级真题卷，5 元出",
                "买多了，全新没拆封，5 元一本，有意者私聊。",
                9, false, false);
        long p18 = seedPost(market.getId(), li.getId(), "收纳箱、台灯低价出",
                "宿舍整理出来的闲置：收纳箱 10 元，台灯 15 元，两个一起 20 元。",
                7, false, false);
        long p19 = seedPost(market.getId(), wang.getId(), "求购高等数学教材",
                "求购同济版《高等数学》上下册，有笔记也没关系，谢谢。",
                6, false, false);

        long p20 = seedPost(lost.getId(), li.getId(), "捡到一张校园卡，失主请联系我",
                "在一食堂门口捡到一张校园卡，姓名不方便公开。请失主描述一下卡面信息，我在图书馆一楼等你。",
                12, false, false);
        long p21 = seedPost(lost.getId(), wang.getId(), "篮球场丢了钥匙，有人看到吗",
                "昨晚在篮球场打球丢了一串钥匙，上面挂着一个蓝色挂件，有捡到的同学麻烦留言。",
                8, false, false);
        long p22 = seedPost(lost.getId(), zhang.getId(), "图书馆二楼捡到一副耳机",
                "图书二楼靠窗的位置捡到一副白色耳机，已交到图书馆前台。",
                5, false, false);

        long p23 = seedPost(life.getId(), chen.getId(), "二食堂新出的麻辣香锅测评",
                "今天中午去试了二食堂新开的麻辣香锅，味道很不错，量大实惠，推荐微辣。",
                6, false, false);
        long p24 = seedPost(life.getId(), li.getId(), "宿舍熄灯后太吵怎么办",
                "室友熄灯后还在打游戏开黑，外放声音很大。大家有没有好的沟通办法？",
                5, false, false);
        long p25 = seedPost(life.getId(), wang.getId(), "校园秋景随手拍",
                "秋天的校园真的很美，银杏大道黄了一整条，随手拍了几张，大家看看。",
                4, false, false);

        long p26 = seedPost(club.getId(), admin.getId(), "计算机协会本学期招新啦",
                "计算机协会本学期开始招新，有编程、设计、运维三个方向，欢迎有兴趣的同学报名参加。",
                30, false, true);
        long p27 = seedPost(club.getId(), wang.getId(), "周末羽毛球社团活动报名",
                "本周六下午三点，体育馆羽毛球社团有活动，有意参加的同学在下面留言报名。",
                10, false, false);
        long p28 = seedPost(club.getId(), li.getId(), "话剧社年度公演《雷雨》预告",
                "话剧社年度公演《雷雨》将于下周五晚七点在大学生活动中心举行为大家带来精彩的演出，欢迎观看。",
                6, false, false);

        long p29 = seedPost(advice.getId(), zhang.getId(), "建议增加自习室插座",
                "图书馆自习室的座位很多没有插座，电脑和手机不方便充电，建议学校在自习室增加一些插座。",
                12, false, false);
        long p30 = seedPost(advice.getId(), chen.getId(), "关于食堂排队问题的一点建议",
                "午饭高峰期二食堂排队太久，建议增加窗口或者错峰供应，希望学校考虑一下。",
                8, false, false);

        // ---------------- 种子回复 ----------------
        seedReply(p1, li.getId(), "已认真阅读，一定遵守论坛规范。", 700);
        seedReply(p1, wang.getId(), "支持！希望论坛越办越好。", 690);
        seedReply(p2, wang.getId(), "太及时了，正好要期末了，谢谢楼主！", 110);
        seedReply(p2, zhang.getId(), "第三章的证明题总结得很清楚，已收藏。", 100);
        seedReply(p2, chen.getId(), "有没有线性代数的版本呀？", 90);
        seedReply(p3, li.getId(), "可以先检查一下递归的终止条件，尤其是 root == null 的判断。", 28);
        seedReply(p3, chen.getId(), "我也是卡在这里，蹲一个答案。", 26);
        seedReply(p4, wang.getId(), "每天精听一篇真题听力，坚持一个月就有感觉。", 20);
        seedReply(p4, li.getId(), "推荐先做真题，再精听错题。", 18);
        seedReply(p5, zhang.getId(), "我用的艾宾浩斯记忆曲线，亲测有效。", 20);
        seedReply(p6, zhang.getId(), "图书馆三楼有卖往年卷的，可以去找找。", 16);
        seedReply(p7, chen.getId(), "现在是下午，人不多，抓紧来。", 12);
        seedReply(p9, li.getId(), "我也是 JavaWeb，可以一起！", 7);
        seedReply(p9, wang.getId(), "算我一个。", 6);
        seedReply(p12, li.getId(), "感谢分享，收藏了。", 3);
        seedReply(p14, chen.getId(), "书还在吗？想要。", 18);
        seedReply(p16, wang.getId(), "自行车什么价格？", 10);
        seedReply(p20, zhang.getId(), "同学你好，我丢的，已私信。", 11);
        seedReply(p23, li.getId(), "明天去试试！", 5);
        seedReply(p26, li.getId(), "计算机协会的活动不错，去年参加过。", 25);
        seedReply(p29, li.getId(), "支持，自习室插座确实不够。", 10);

        seedWord("代考");
        seedWord("替考");
        seedWord("代写论文");
        seedWord("刷单");
        seedWord("博彩");
        seedWord("赌博");
        seedWord("网贷");
        seedWord("套现");
        seedWord("传销");
        seedWord("办证");
        seedWord("售卖答案");
        seedWord("枪支");
    }

    private User seedUser(String username, String rawPassword, String nickname, String role) {
        User u = new User();
        u.setId(nextUserId());
        u.setUsername(username);
        u.setPasswordHash(PasswordUtil.hash(rawPassword));
        u.setNickname(nickname);
        u.setRole(role);
        u.setCreatedAt(ago(1000 + users.size() * 10));
        users.add(u);
        return u;
    }

    private Board seedBoard(String name, String description, int sortOrder) {
        Board b = new Board();
        b.setId(nextBoardId());
        b.setName(name);
        b.setDescription(description);
        b.setSortOrder(sortOrder);
        boards.add(b);
        return b;
    }

    private long seedPost(long boardId, long authorId, String title, String content,
                          double hoursAgo, boolean pinned, boolean featured) {
        Post p = new Post();
        p.setId(nextPostId());
        p.setBoardId(boardId);
        p.setTitle(title);
        p.setContent(content);
        p.setAuthorId(authorId);
        p.setAuthorName(nicknameOf(authorId));
        p.setPinned(pinned);
        p.setFeatured(featured);
        p.setDeleted(false);
        p.setReplyCount(0);
        p.setViewCount(5 + (int) (p.getId() * 7 % 60));
        Date d = ago(hoursAgo);
        p.setCreatedAt(d);
        p.setUpdatedAt(d);
        posts.add(p);
        return p.getId();
    }

    private void seedReply(long postId, long authorId, String content, double hoursAgo) {
        Reply r = new Reply();
        r.setId(nextReplyId());
        r.setPostId(postId);
        r.setAuthorId(authorId);
        r.setAuthorName(nicknameOf(authorId));
        r.setContent(content);
        r.setFloor(nextFloor(postId));
        r.setDeleted(false);
        r.setCreatedAt(ago(hoursAgo));
        replies.add(r);

        Post p = postOf(postId);
        if (p != null) {
            p.setReplyCount(p.getReplyCount() + 1);
        }
    }

    private int nextFloor(long postId) {
        int floor = 1;
        for (Reply r : replies) {
            if (r.getPostId() == postId && !r.isDeleted()) {
                floor++;
            }
        }
        return floor;
    }

    private Post postOf(long postId) {
        for (Post p : posts) {
            if (p.getId() == postId) {
                return p;
            }
        }
        return null;
    }

    private String nicknameOf(long userId) {
        for (User u : users) {
            if (u.getId() == userId) {
                return u.getNickname();
            }
        }
        return "匿名同学";
    }

    private void seedWord(String word) {
        SensitiveWord w = new SensitiveWord();
        w.setId(nextWordId());
        w.setWord(word);
        w.setCreatedAt(ago(500));
        words.add(w);
    }

    private static Date ago(double hours) {
        return new Date(System.currentTimeMillis() - (long) (hours * 3600_000L));
    }
}
