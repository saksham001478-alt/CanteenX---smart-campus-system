@echo off
echo ============================================================
echo               Starting CanteenX Application
echo ============================================================

REM Check if classes exist, if not compile with Java 17 compatibility
if not exist "target\classes\com\canteenx\Main.class" (
    echo Compiling Java source files with Java 17 compatibility...
    if not exist "target\classes" mkdir target\classes
    javac --release 17 -cp "lib\mysql-connector-j-8.0.33.jar" -d target\classes src\main\java\com\canteenx\Main.java src\main\java\com\canteenx\model\*.java src\main\java\com\canteenx\dao\*.java src\main\java\com\canteenx\service\*.java src\main\java\com\canteenx\database\*.java src\main\java\com\canteenx\exceptions\*.java src\main\java\com\canteenx\util\*.java src\main\java\com\canteenx\ui\*.java
    copy src\main\resources\db.properties target\classes\db.properties >nul
)

REM Run the main class
java -cp "target\classes;lib\mysql-connector-j-8.0.33.jar" com.canteenx.Main

pause
