# Проверка безопасности варианта 5: запуск из корня проекта
$ErrorActionPreference = 'Stop'
Write-Host "=== Network security configuration ==="
$xml = Get-Content 'app/src/main/res/xml/network_security_config.xml' -Raw
if ($xml -match 'cleartextTrafficPermitted="false"') { Write-Host 'PASS: cleartext запрещён' } else { Write-Host 'FAIL: cleartext не запрещён' }
$manifest = Get-Content 'app/src/main/AndroidManifest.xml' -Raw
if ($manifest -match 'android:networkSecurityConfig="@xml/network_security_config"') { Write-Host 'PASS: config указан в манифесте' } else { Write-Host 'FAIL: config не назначен' }
Write-Host "=== Ignoring secrets ==="
if (Get-Command git -ErrorAction SilentlyContinue) {
  git check-ignore -v keystore.properties release.jks 2>$null
  if (Test-Path .git) {
    $tracked = @(git ls-files --cached)
    $sensitive = @($tracked | Where-Object { $_ -match '(^|/)(keystore\.properties|[^/]+\.(jks|keystore|p12|pfx))$' })
    if ($sensitive.Count -eq 0) { Write-Host 'PASS: отслеживаемых ключей и файла паролей не обнаружено' }
    else { Write-Host 'FAIL: в индексе Git есть секреты:'; $sensitive }
  } else { Write-Host 'INFO: Git-репозиторий не создан — содержимое индекса проверить нельзя' }
} else { Write-Host 'INFO: Git не установлен — проверка индекса недоступна' }
Write-Host 'INFO: также вручную проверь историю Git и случайно вставленные ключи в коде.'
