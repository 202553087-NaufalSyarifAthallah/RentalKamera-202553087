@echo off
if not exist bin call build.bat
java -cp "bin;lib\mssql-jdbc-13.6.0.jre11.jar" rentalkamera.Main
pause
