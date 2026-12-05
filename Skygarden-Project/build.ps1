param([switch]$Verify)

$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
$projectClasses = Join-Path $root 'build/classes'
$projectTests = Join-Path $root 'build/tests'
$projectDist = Join-Path $root 'dist'
$projectJar = Join-Path $projectDist 'skygarden.jar'

New-Item -ItemType Directory -Force -Path $projectClasses, $projectDist | Out-Null
$sources = @(Get-ChildItem -LiteralPath (Join-Path $root 'src/skygarden') -Filter '*.java' |
    ForEach-Object { $_.FullName })
& javac --release 17 -encoding UTF-8 -Xlint:all -Werror -d $projectClasses @sources
if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed.' }

if ($Verify) {
    New-Item -ItemType Directory -Force -Path $projectTests | Out-Null
    $testSource = Join-Path $root 'test/skygarden/GameAcceptance.java'
    & javac --release 17 -encoding UTF-8 -Xlint:all -Werror -cp $projectClasses -d $projectTests $testSource
    if ($LASTEXITCODE -ne 0) { throw 'Test compilation failed.' }
    & java -cp "$projectClasses;$projectTests" skygarden.GameAcceptance
    if ($LASTEXITCODE -ne 0) { throw 'Game acceptance failed.' }
}

& jar --create --file $projectJar --main-class skygarden.Skygarden -C $projectClasses . -C (Join-Path $root 'resources') .
if ($LASTEXITCODE -ne 0) { throw 'JAR packaging failed.' }
Write-Output $projectJar
