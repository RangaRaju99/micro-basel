param(
    [Parameter(Mandatory=$true)]
    [string]$EnvFile
)

if (-not (Test-Path -LiteralPath $EnvFile)) {
    throw "Environment credential file was not found"
}

Get-Content -LiteralPath $EnvFile | ForEach-Object {
    $line = $_.Trim()
    if ($line -eq "" -or $line.StartsWith("#")) {
        return
    }
    $parts = $line.Split("=", 2)
    if ($parts.Count -eq 2) {
        $name = $parts[0].Trim()
        $value = $parts[1].Trim()
        if ($name -notmatch '^[A-Za-z_][A-Za-z0-9_]*$') {
            throw "Invalid environment variable name"
        }
        [Environment]::SetEnvironmentVariable($name, $value, "Process")
    }
}
