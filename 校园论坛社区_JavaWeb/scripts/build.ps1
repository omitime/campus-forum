param(
    [string]$TomcatHome = 'C:\Tomcat\apache-tomcat-9.0.123-windows-x64\apache-tomcat-9.0.123',
    [string]$JdkHome = 'C:\Java\jdk1.8.0_201'
)

$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$classes = Join-Path $root 'build\classes'
$webapp = Join-Path $root 'build\webapp'
$dist = Join-Path $root 'dist'

if (Test-Path $classes) { Remove-Item -Recurse -Force $classes }
New-Item -ItemType Directory -Force -Path $classes | Out-Null

$servletApi = Join-Path $TomcatHome 'lib\servlet-api.jar'
$jspApi = Join-Path $TomcatHome 'lib\jsp-api.jar'
$files = Get-ChildItem (Join-Path $root 'src\main\java') -Recurse -Filter *.java | ForEach-Object { $_.FullName }

Write-Host "javac $($files.Count) files ..."
& (Join-Path $JdkHome 'bin\javac.exe') -encoding UTF-8 -source 1.8 -target 1.8 `
    -cp "$servletApi;$jspApi" -d $classes $files
if ($LASTEXITCODE -ne 0) { throw "javac failed: $LASTEXITCODE" }

if (Test-Path $webapp) { Remove-Item -Recurse -Force $webapp }
Copy-Item -Recurse -Path (Join-Path $root 'src\main\webapp') -Destination $webapp
Copy-Item -Recurse -Path $classes -Destination (Join-Path $webapp 'WEB-INF\classes')

New-Item -ItemType Directory -Force -Path $dist | Out-Null
$war = Join-Path $dist 'campus-forum.war'
if (Test-Path $war) { Remove-Item -Force $war }
& (Join-Path $JdkHome 'bin\jar.exe') cf $war -C $webapp .
if ($LASTEXITCODE -ne 0) { throw "jar failed: $LASTEXITCODE" }

Write-Host "BUILD OK"
Write-Host "  classes : $classes"
Write-Host "  webapp  : $webapp"
Write-Host "  war     : $war"
