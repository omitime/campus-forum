param(
    [string]$LexiconRepo = (Join-Path $env:TEMP 'Sensitive-lexicon'),
    [string]$OutFile = (Join-Path (Split-Path $PSScriptRoot -Parent) 'sql\03_sensitive_words.sql')
)

$ErrorActionPreference = 'Stop'

if (-not (Test-Path (Join-Path $LexiconRepo 'Vocabulary'))) {
    throw "找不到词库目录: $LexiconRepo\Vocabulary（先 git clone https://github.com/konsheng/Sensitive-lexicon）"
}

$sourceFiles = @(
    '广告类型.txt',
    '色情类型.txt',
    '色情词库.txt',
    '暴恐词库.txt',
    '涉枪涉爆.txt'
)

$baseWords = @'
代考 替考 代写论文 刷单 博彩 赌博 网贷 套现 传销 办证 售卖答案 枪支
'@ -split '\s+' | Where-Object { $_ }

$benign = @'
网络 招聘 兼职 全职 客服 代理 到货 本店 代购 淘宝 微店 调查 崩盘 救市 帮忙点下 帮忙点一下
低价出售 电脑传讯 高清在线 股市圈钱 回复可见 免费使用 免费索取 请点击进入 详情请进入 全集在线
视频来源 下载速度 在线播放 原音铃声 有意者 资金短缺 资金周转 销售热线 免费订购热线 免费二级域名
广告代理 加盟连锁 连锁加盟 专业代理 阿波罗网 中国复兴党 周小川 刘明康 尚福林 孔丹 证监会
出售 销售 专卖 网购 扣扣 买小车 游戏
按摩 技师 桑拿 小姐 全套 包夜 推油 舞女 处男 赤裸 呻吟 阉割 媚外 猛男 咪咪 无耻 少妇
口交 大波
和弦 铃声 限量 刺激 高潮 快感 火辣 白嫩 粉嫩 浑圆 不穿 裸露 脱光 内裤 丝袜 裤袜 美腿
写真 自拍 调教 体位 下体 屁股 屁眼 后庭 后穴 肛门 龟头 乳房 乳沟 乳头 阴部 阴唇 阴蒂
阴阜 阴核 阴户 阴毛 阴道 阴茎 精液 精子 射精 激情 成人电 成人视 成人图 成人文 成人小
成人聊 色电影 色妹妹 色视频 色小说 伦理大 伦理毛 伦理片 乱伦小 乱伦类 少修正 裸舞视 裸聊网
色b 色界 色猫 色盟 色区 色色 亚情 我就色 文做 马勒 奈美
咖啡因 地塞米松 地西泮 地奈德 泼尼松 普萘洛尔 呋塞米 尼可刹米 氯噻嗪 甲睾酮 雄烯二醇 莫达非尼
西布曲明 胰岛素样生长因子 促红细胞生成素 促性腺激素 代血浆 兴奋剂 苯巴比妥 盘古 推背图 推bei图
诸世纪 诺查丹玛斯 根达亚文明 朱瑟里诺 人类灭亡进程表 按照马雅历法 济世灵文 自fen 自sha zi杀
suicide 枪手 枪决女犯 电话交友 电鸡
adrenaline testosterone tamoxifen strychnine androst erythropoietin benzodiazepines titor
'@ -split '\s+' | Where-Object { $_ }

function ConvertTo-Normalized([string]$text) {
    $sb = New-Object System.Text.StringBuilder
    foreach ($ch in $text.ToCharArray()) {
        $code = [int]$ch
        if ($code -ge 0xFF01 -and $code -le 0xFF5E) {
            $ch = [char]($code - 0xFEE0)
        } elseif ($code -eq 0x3000) {
            $ch = ' '
        }
        if ([char]::IsWhiteSpace($ch)) { continue }
        if ($code -in 0x200B, 0x200C, 0x200D, 0x200E, 0x200F, 0xFEFF) { continue }
        [void]$sb.Append([char]::ToLowerInvariant($ch))
    }
    return $sb.ToString()
}

$benignSet = [System.Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
foreach ($word in $benign) {
    [void]$benignSet.Add((ConvertTo-Normalized $word))
}

$words = [System.Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
$stats = [ordered]@{ read = 0; skipped = 0 }

foreach ($word in $baseWords) {
    [void]$words.Add((ConvertTo-Normalized $word))
}

foreach ($file in $sourceFiles) {
    $path = Join-Path $LexiconRepo "Vocabulary\$file"
    foreach ($line in Get-Content $path -Encoding UTF8) {
        $raw = $line.Trim()
        if (-not $raw) { continue }
        $stats.read++
        if ($raw.Contains('*')) { $stats.skipped++; continue }
        foreach ($part in ($raw -split '[|/，,–—]')) {
            $word = ConvertTo-Normalized ($part -replace '[:：=]', '')
            if ($word.Length -lt 2 -or $word.Length -gt 20) { $stats.skipped++; continue }
            if ($word -notmatch '[\p{L}\p{N}]') { $stats.skipped++; continue }
            if ($word -match '^[a-z0-9]+$' -and $word.Length -le 3) { $stats.skipped++; continue }
            if ($benignSet.Contains($word)) { $stats.skipped++; continue }
            [void]$words.Add($word)
        }
    }
}

$sorted = $words | Sort-Object
$builder = New-Object System.Text.StringBuilder
[void]$builder.AppendLine('-- =====================================================================')
[void]$builder.AppendLine('-- 校园论坛社区 · 敏感词库（由 scripts/build-sensitive-words.ps1 生成，勿手改）')
[void]$builder.AppendLine('-- 来源：https://github.com/konsheng/Sensitive-lexicon （MIT License）')
[void]$builder.AppendLine('-- 分类：广告 / 色情 / 暴恐 / 涉枪涉爆；已过滤通用词、短英文词和超长词')
[void]$builder.AppendLine("-- 词条数：$($sorted.Count)")
[void]$builder.AppendLine('-- 用法：mysql -u root -p campus_forum < 03_sensitive_words.sql')
[void]$builder.AppendLine('-- =====================================================================')
[void]$builder.AppendLine()
[void]$builder.AppendLine('USE campus_forum;')
[void]$builder.AppendLine()
[void]$builder.AppendLine('DELETE FROM t_sensitive_word;')
[void]$builder.AppendLine()
[void]$builder.AppendLine('INSERT INTO t_sensitive_word (word) VALUES')

$lines = for ($i = 0; $i -lt $sorted.Count; $i++) {
    $value = $sorted[$i].Replace("'", "''")
    $suffix = if ($i -eq $sorted.Count - 1) { ';' } else { ',' }
    "  ('$value')$suffix"
}
[void]$builder.AppendLine(($lines -join "`r`n"))
[void]$builder.AppendLine()
[void]$builder.AppendLine('ALTER TABLE t_sensitive_word AUTO_INCREMENT = 1000;')

$dir = Split-Path $OutFile -Parent
if (-not (Test-Path $dir)) { New-Item -ItemType Directory -Force -Path $dir | Out-Null }
[System.IO.File]::WriteAllText($OutFile, $builder.ToString(), (New-Object System.Text.UTF8Encoding($false)))

Write-Host "读取 $($stats.read) 行，跳过 $($stats.skipped) 条，输出 $($sorted.Count) 个词"
Write-Host "  $OutFile"
