$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')
if (!(Test-Path '.env')) {
  $bytes = New-Object byte[] 32
  $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
  $rng.GetBytes($bytes)
  $rng.Dispose()
  $key = [BitConverter]::ToString($bytes).Replace('-', '').ToLower()
  Set-Content -Encoding ascii -Path '.env' -Value "INTERNAL_KEY=$key"
}
docker compose up -d --build
if ($LASTEXITCODE -ne 0) { throw 'Docker Compose failed' }
Write-Host 'Open http://localhost:8080 after services start.'
