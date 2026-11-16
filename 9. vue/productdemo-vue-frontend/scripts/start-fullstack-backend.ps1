$ErrorActionPreference = 'Stop'

if (-not $env:DB_PASSWORD -and $env:FULLSTACK_DB_PASSWORD) {
    $env:DB_PASSWORD = $env:FULLSTACK_DB_PASSWORD
}

if (-not $env:DB_PASSWORD) {
    throw '启动真实全栈 E2E 后端失败：请设置 FULLSTACK_DB_PASSWORD 或 DB_PASSWORD。'
}

$backendPom = Join-Path $PSScriptRoot '..\..\..\8. ReactorAndWebFlux\productdemo-webflux-r2dbc\pom.xml'
if (-not (Test-Path -LiteralPath $backendPom)) {
    throw "找不到后端 pom.xml：$backendPom"
}

if (-not $env:JAVA_HOME) {
    $jdkRoot = Join-Path $env:USERPROFILE '.jdks'
    if (Test-Path $jdkRoot) {
        $jdk = Get-ChildItem $jdkRoot -Directory |
            Where-Object Name -Like 'corretto-21*' |
            Sort-Object Name -Descending |
            Select-Object -First 1
        if ($jdk) {
            $env:JAVA_HOME = $jdk.FullName
        }
    }
}

if ($env:JAVA_HOME) {
    $env:Path = "$env:JAVA_HOME\bin;$env:Path"
}

$maven = $env:MAVEN_CMD
if ([string]::IsNullOrWhiteSpace($maven)) {
    $mavenCommand = Get-Command mvn.cmd -ErrorAction SilentlyContinue
    if ($mavenCommand) {
        $maven = $mavenCommand.Source
    }
}

if ([string]::IsNullOrWhiteSpace($maven)) {
    $ideaMaven = 'C:\Program Files\JetBrains\IntelliJ IDEA 2026.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd'
    if (Test-Path $ideaMaven) {
        $maven = $ideaMaven
    }
}

if ([string]::IsNullOrWhiteSpace($maven)) {
    throw '找不到 Maven。请设置 MAVEN_CMD 指向 mvn.cmd；本项目不使用 Maven Wrapper。'
}

$repository = $env:MAVEN_REPO_LOCAL
if ([string]::IsNullOrWhiteSpace($repository)) {
    $repository = Join-Path $env:USERPROFILE '.m2\repository'
}

Write-Host 'Starting Spring Boot full-stack E2E backend...'
Write-Host "Maven: $maven"
Write-Host "Java:  $env:JAVA_HOME"
Write-Host "DB:    $env:DB_HOST`:$env:DB_PORT/$env:DB_NAME"

& $maven "-Dmaven.repo.local=$repository" -f $backendPom spring-boot:run
exit $LASTEXITCODE
