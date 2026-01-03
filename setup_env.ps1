$ErrorActionPreference = "Stop"
$toolsDir = Join-Path $PSScriptRoot "tools"
if (!(Test-Path $toolsDir)) { New-Item -ItemType Directory -Path $toolsDir | Out-Null }

# JDK Setup
$jdkDir = Join-Path $toolsDir "jdk"
if (!(Test-Path $jdkDir)) {
    Write-Host "Downloading OpenJDK 8..."
    # Using specific version to ensure stability, or latest LTS
    $jdkUrl = "https://api.adoptium.net/v3/binary/latest/8/ga/windows/x64/jdk/hotspot/normal/eclipse?project=jdk"
    $jdkZip = Join-Path $toolsDir "jdk.zip"
    
    try {
        [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
        Invoke-WebRequest -Uri $jdkUrl -OutFile $jdkZip -UseBasicParsing
    } catch {
        Write-Error "Failed to download JDK: $_"
        exit 1
    }
    
    Write-Host "Extracting JDK..."
    Expand-Archive -Path $jdkZip -DestinationPath $toolsDir -Force
    
    # Rename extract folder (e.g., jdk8u412-b08) to 'jdk'
    $extractedJdk = Get-ChildItem -Path $toolsDir -Directory | Where-Object { $_.Name -match "^jdk.*" -and $_.Name -ne "jdk" } | Select-Object -First 1
    if ($extractedJdk) {
        Rename-Item -Path $extractedJdk.FullName -NewName "jdk"
    } else {
        Write-Error "Could not find extracted JDK folder. Contents of tools:"
        Get-ChildItem $toolsDir | ForEach-Object { Write-Host $_.Name }
        exit 1
    }
    Remove-Item $jdkZip
    Write-Host "JDK setup complete."
} else {
    Write-Host "JDK already installed."
}

# Maven Setup
$mavenDir = Join-Path $toolsDir "maven"
if (!(Test-Path $mavenDir)) {
    Write-Host "Downloading Maven 3.9.6..."
    $mavenUrl = "https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip"
    $mavenZip = Join-Path $toolsDir "maven.zip"
    
    try {
        Invoke-WebRequest -Uri $mavenUrl -OutFile $mavenZip -UseBasicParsing
    } catch {
        Write-Error "Failed to download Maven: $_"
        exit 1
    }
    
    Write-Host "Extracting Maven..."
    Expand-Archive -Path $mavenZip -DestinationPath $toolsDir -Force
    
    $extractedMaven = Get-ChildItem -Path $toolsDir -Directory | Where-Object { $_.Name -like "apache-maven*" } | Select-Object -First 1
    if ($extractedMaven) {
        Rename-Item -Path $extractedMaven.FullName -NewName "maven"
    } else {
        Write-Error "Could not find extracted Maven folder."
        exit 1
    }
    Remove-Item $mavenZip
    Write-Host "Maven setup complete."
} else {
    Write-Host "Maven already installed."
}
