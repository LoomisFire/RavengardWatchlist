$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$prism = "$env:APPDATA\PrismLauncher"
$bin = "$prism\java\java-runtime-epsilon\bin"
$libs = "$prism\libraries"
$api = (Get-Item "$prism\instances\26.4\minecraft\mods\fabric-api-*+26.4*.jar" | Select-Object -First 1).FullName
$tmp = Join-Path ([IO.Path]::GetTempPath()) ("watchlist-" + [guid]::NewGuid())
$jar = 'RavengardWatchlist-1.0.0+26.4.jar'
New-Item "$tmp\classes" -ItemType Directory -Force | Out-Null
try {
    & "$bin\jar.exe" xf $api -C $tmp META-INF/jars
    if ($LASTEXITCODE) { throw 'Cannot unpack Fabric API' }
    $cp = @("$libs\com\mojang\minecraft\26.4\minecraft-26.4-client.jar",
            "$libs\net\fabricmc\fabric-loader\0.20.1\fabric-loader-0.20.1.jar",
            "$tmp\META-INF\jars\*")
    $cp += (Get-ChildItem $libs -Recurse -Filter *.jar | Where-Object Name -Match '^(brigadier-1.3.11|datafixerupper-11|guava-33.8|authlib-13|joml-1.10.9|jspecify-1.0.1|fastutil-8.5|slf4j-api-2|gson-2.1)').FullName
    & "$bin\javac.exe" -encoding UTF-8 -proc:none -cp ($cp -join ';') -d "$tmp\classes" (Get-ChildItem src\*.java).FullName
    if ($LASTEXITCODE) { throw 'Compilation failed' }
    & "$bin\jar.exe" cf "$tmp\$jar" -C "$tmp\classes" . -C resources . -C . LICENSE
    if ($LASTEXITCODE) { throw 'Packaging failed' }
    & "$bin\java.exe" -cp "$tmp\$jar" test\Check.java
    if ($LASTEXITCODE) { throw 'Check failed' }
    Copy-Item "$tmp\$jar" $jar
    Write-Host "Built $jar"
} finally { Remove-Item -Recurse -Force $tmp }
