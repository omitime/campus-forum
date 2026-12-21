param(
    [string]$BaseUrl = 'http://127.0.0.1:8080/campusforum'
)

# 冒烟测试：需要 Tomcat 已启动并在 $BaseUrl 部署本项目（建议刚重启，数据为种子状态）。
# 只依赖 PowerShell 5.1 + curl.exe，不依赖额外工具。

$ErrorActionPreference = 'Stop'
$script:pass = 0
$script:fail = 0

function Check($name, $condition) {
    if ($condition) { $script:pass++; Write-Host "PASS  $name" }
    else { $script:fail++; Write-Host "FAIL  $name" -ForegroundColor Red }
}

function PostForm($path, $pairs, $session) {
    $parts = @()
    foreach ($k in $pairs.Keys) {
        $parts += ($k + '=' + [System.Uri]::EscapeDataString([string]$pairs[$k]))
    }
    $body = $parts -join '&'
    return Invoke-WebRequest -Uri ($BaseUrl + $path) -Method Post -Body $body `
        -ContentType 'application/x-www-form-urlencoded; charset=UTF-8' `
        -WebSession $session -UseBasicParsing -TimeoutSec 30
}

function StatusOf($path, $session) {
    try {
        $r = Invoke-WebRequest -Uri ($BaseUrl + $path) -WebSession $session -UseBasicParsing -ErrorAction Stop
        return [int]$r.StatusCode
    } catch {
        if ($_.Exception.Response) { return [int]$_.Exception.Response.StatusCode }
        return -1
    }
}

$homePage = Invoke-WebRequest -Uri "$BaseUrl/home" -UseBasicParsing -TimeoutSec 30
Check '首页 200' ($homePage.StatusCode -eq 200)
Check '首页含版块' ($homePage.Content.Contains('学习交流') -and $homePage.Content.Contains('二手闲置'))
Check '首页中文正确' ($homePage.Content.Contains('校园论坛社区'))

$p1 = Invoke-WebRequest -Uri "$BaseUrl/post/list?boardId=1&page=1" -UseBasicParsing -TimeoutSec 30
Check '列表页 200' ($p1.StatusCode -eq 200)
Check '第 1 页 10 条' ([regex]::Matches($p1.Content, '<article class="post-item').Count -eq 10)
Check '第 1 页有置顶徽章' ($p1.Content.Contains('badge-pin'))
Check '第 1 页有精华徽章' ($p1.Content.Contains('badge-feature'))
$firstTitle = [regex]::Match($p1.Content, '<a class="post-title"[^>]*>([^<]*)</a>').Groups[1].Value
Check '置顶帖排第一' ($firstTitle -eq '校园论坛社区发帖规范（必读）')
Check '显示总条数 13' ($p1.Content.Contains('共 13 篇帖子'))
Check '有分页导航' ($p1.Content.Contains('第 1 / 2 页'))

$p2 = Invoke-WebRequest -Uri "$BaseUrl/post/list?boardId=1&page=2" -UseBasicParsing -TimeoutSec 30
Check '第 2 页 3 条' ([regex]::Matches($p2.Content, '<article class="post-item').Count -eq 3)
$p99 = Invoke-WebRequest -Uri "$BaseUrl/post/list?boardId=1&page=99" -UseBasicParsing -TimeoutSec 30
Check '超界页码归一化到末页' ($p99.Content.Contains('第 2 / 2 页'))

$d1 = Invoke-WebRequest -Uri "$BaseUrl/post/detail?id=1" -UseBasicParsing -TimeoutSec 30
Check '详情页 200' ($d1.StatusCode -eq 200)
Check '详情页有回复' ($d1.Content.Contains('已认真阅读，一定遵守论坛规范'))
$dmiss = & curl.exe -s -o NUL -w '%{http_code}' "$BaseUrl/post/detail?id=99999"
Check '不存在的帖子 404' ($dmiss -eq '404')
$redir = & curl.exe -s -o NUL -w '%{http_code} %{redirect_url}' "$BaseUrl/post/new"
Check '未登录访问发帖页被拦截' ($redir -match '^302 .*auth/login')

$stu = New-Object Microsoft.PowerShell.Commands.WebRequestSession
$null = PostForm '/auth/login' @{ username = 'xiaoli'; password = '123456' } $stu
$np = Invoke-WebRequest -Uri "$BaseUrl/post/new" -WebSession $stu -UseBasicParsing -TimeoutSec 30
Check '登录后可进入发帖页' ($np.StatusCode -eq 200 -and $np.Content.Contains('发布新帖'))

$cr = PostForm '/post/create' @{ boardId = '1'; title = '冒烟测试帖 代考'; content = '这是一条 代 考 广告，还有赌博 内容' } $stu
Check '发帖成功并跳到详情' ($cr.Content.Contains('发帖成功'))
Check '敏感词已自动过滤' ($cr.Content.Contains('已自动过滤敏感词') -and $cr.Content.Contains('**'))
$newId = [regex]::Match($cr.BaseResponse.ResponseUri.AbsoluteUri, 'id=(\d+)').Groups[1].Value
Check '拿到新帖 id' ($newId -match '^\d+$')
Check '新帖标题已替换' ($cr.Content.Contains('冒烟测试帖 **'))

$rep = PostForm '/reply/create' @{ postId = $newId; content = '回复测试 代考' } $stu
Check '回帖成功' ($rep.Content.Contains('回复成功'))
Check '回帖敏感词过滤' ($rep.Content.Contains('回复测试 **'))
Check '回复数统计为 1' ($rep.Content.Contains('回复 1'))

Check '学生访问 /admin 403' ((StatusOf '/admin' $stu) -eq 403)
Check '学生调 /post/pin 403' ((StatusOf '/post/pin' $stu) -eq 403)

$adm = New-Object Microsoft.PowerShell.Commands.WebRequestSession
$null = PostForm '/auth/login' @{ username = 'admin'; password = 'admin123' } $adm
$ap = Invoke-WebRequest -Uri "$BaseUrl/admin" -WebSession $adm -UseBasicParsing -TimeoutSec 30
Check '管理员可进后台' ($ap.StatusCode -eq 200 -and $ap.Content.Contains('管理后台'))

$pin = PostForm '/post/pin' @{ id = $newId; pinned = 'true' } $adm
Check '管理员置顶' ($pin.Content.Contains('取消置顶'))
$fe = PostForm '/post/feature' @{ id = $newId; featured = 'true' } $adm
Check '管理员加精' ($fe.Content.Contains('badge-feature'))
$fl = Invoke-WebRequest -Uri "$BaseUrl/post/list?boardId=1&page=1" -UseBasicParsing -TimeoutSec 30
$ft = [regex]::Match($fl.Content, '<a class="post-title"[^>]*>([^<]*)</a>').Groups[1].Value
Check '置顶后新帖排第一' ($ft -eq '冒烟测试帖 **')

$del = PostForm '/post/delete' @{ id = $newId; boardId = '1' } $adm
$after = Invoke-WebRequest -Uri "$BaseUrl/post/list?boardId=1&page=1" -UseBasicParsing -TimeoutSec 30
Check '管理员删帖后列表不可见' (-not $after.Content.Contains('冒烟测试帖'))
Check '删帖后总条数恢复 13' ($after.Content.Contains('共 13 篇帖子'))

$w = Invoke-WebRequest -Uri "$BaseUrl/admin/words" -WebSession $adm -UseBasicParsing -TimeoutSec 30
Check '敏感词管理页 200' ($w.StatusCode -eq 200 -and $w.Content.Contains('敏感词管理'))
$wa = PostForm '/admin/words/add' @{ word = '冒烟敏感词' } $adm
Check '添加敏感词成功' ($wa.Content.Contains('冒烟敏感词'))

Write-Host ''
Write-Host "RESULT: $script:pass passed, $script:fail failed"
if ($script:fail -gt 0) { exit 1 }
