$ErrorActionPreference = 'Stop'

$propertiesPath = Join-Path $PSScriptRoot 'maven-wrapper.properties'
$properties = ConvertFrom-StringData (Get-Content -Raw -Path $propertiesPath)
$distributionUrl = $properties['distributionUrl']
$expectedSha512 = $properties['distributionSha512Sum']
$archiveName = [System.IO.Path]::GetFileName($distributionUrl)
$archiveBase = $archiveName -replace '\.zip$', ''
$version = $archiveBase -replace '^apache-maven-', '' -replace '-bin$', ''
$distributionCache = Join-Path $env:USERPROFILE ".m2\wrapper\dists\apache-maven-$version"
$mavenHome = Join-Path $distributionCache "apache-maven-$version"
$mavenCommand = Join-Path $mavenHome 'bin\mvn.cmd'

if (-not (Test-Path -LiteralPath $mavenCommand -PathType Leaf)) {
    New-Item -ItemType Directory -Path $distributionCache -Force | Out-Null
    $archivePath = Join-Path $distributionCache $archiveName
    if (-not (Test-Path -LiteralPath $archivePath -PathType Leaf)) {
        Write-Host "Downloading Apache Maven $version..."
        Invoke-WebRequest -Uri $distributionUrl -OutFile $archivePath -UseBasicParsing
    }

    if ($expectedSha512) {
        $actualSha512 = (Get-FileHash -LiteralPath $archivePath -Algorithm SHA512).Hash.ToLowerInvariant()
        if ($actualSha512 -ne $expectedSha512.ToLowerInvariant()) {
            throw 'Maven distribution SHA-512 check failed. Delete the cached archive and retry.'
        }
    }

    Expand-Archive -LiteralPath $archivePath -DestinationPath $distributionCache -Force
}

if (-not (Test-Path -LiteralPath $mavenCommand -PathType Leaf)) {
    throw "Maven executable was not found at $mavenCommand"
}

& $mavenCommand @args
exit $LASTEXITCODE
