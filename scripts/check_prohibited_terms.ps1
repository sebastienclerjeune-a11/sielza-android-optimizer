param([string]$path)

# Define the prohibited terms
$prohibited_terms = @(
    'root temporal universal',
    '120/144 FPS guaranteed',
    'optimization false/placebo',
    'advantage competitive in games'
)

# Search for the terms in all files
Get-ChildItem -Path $path -Recurse -File | ForEach-Object {
    if ($_.FullName.ToLower().Contains([string]::Join('|', $prohibited_terms))) {
        Write-Output "Found prohibited term in $($_.FullName)
" | Out-File -FilePath $path\check_prohibited_terms_log.txt -Append
    }
}
