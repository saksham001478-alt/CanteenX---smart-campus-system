Write-Host "============================================================" -ForegroundColor Cyan
Write-Host "              Starting CanteenX Application                 " -ForegroundColor Cyan
Write-Host "============================================================" -ForegroundColor Cyan

# Compile if classes do not exist with Java 17 release flag
if (-not (Test-Path "target\classes\com\canteenx\Main.class")) {
    Write-Host "Compiling Java source files with Java 17 compatibility..." -ForegroundColor Yellow
    if (-not (Test-Path "target\classes")) { New-Item -ItemType Directory -Path "target\classes" | Out-Null }
    $sources = Get-ChildItem -Path "src\main\java" -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName
    javac --release 17 -cp "lib\mysql-connector-j-8.0.33.jar" -d "target\classes" $sources
    Copy-Item "src\main\resources\db.properties" "target\classes\db.properties" -Force
}

# Run application
java -cp "target\classes;lib\mysql-connector-j-8.0.33.jar" com.canteenx.Main
