@echo off
if not exist bin mkdir bin
javac --release 17 -encoding UTF-8 -cp "lib\mssql-jdbc-13.6.0.jre11.jar" -d bin ^
  src\rentalkamera\model\*.java ^
  src\rentalkamera\util\*.java ^
  src\rentalkamera\dao\*.java ^
  src\rentalkamera\service\*.java ^
  src\rentalkamera\view\*.java ^
  src\rentalkamera\Main.java
if %errorlevel% equ 0 (echo Build berhasil.) else (echo Build gagal.)
pause