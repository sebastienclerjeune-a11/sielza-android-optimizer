$ErrorActionPreference = 'Stop'
Set-Location 'C:\Users\Sebastian\Documents\Default Project\sielza-android-optimizer'
$prompt = [System.IO.File]::ReadAllText((Join-Path $PWD 'docs\revisiones\_prompt_gemma_revision.md'), [System.Text.Encoding]::UTF8)
$body = @{
  model = 'google/gemma-4-e4b'
  max_tokens = 1800
  temperature = 0.3
  messages = @(@{ role = 'user'; content = $prompt })
} | ConvertTo-Json -Depth 6
$bytes = [System.Text.Encoding]::UTF8.GetBytes($body)
$r = Invoke-RestMethod -Uri 'http://localhost:1234/v1/chat/completions' -Method Post -ContentType 'application/json; charset=utf-8' -Body $bytes -TimeoutSec 900
$out = $r.choices[0].message.content
if ([string]::IsNullOrWhiteSpace($out)) {
  $out = "SIN CONTENIDO FINAL" + [Environment]::NewLine + [Environment]::NewLine + "--- RAZONAMIENTO ---" + [Environment]::NewLine + $r.choices[0].message.reasoning_content
}
$header = "# Revision local - Gemma 4 (LM Studio)" + [Environment]::NewLine + [Environment]::NewLine + "Modelo: google/gemma-4-e4b" + [Environment]::NewLine + [Environment]::NewLine
$header + $out | Out-File -Encoding utf8 'docs\revisiones\GEMMA_REVISION.md'
