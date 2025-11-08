@echo off
setlocal
cd /d %~dp0
if not exist out mkdir out
dir /s /b src\main\java\*.java > sources.txt
javac -d out @sources.txt
if errorlevel 1 goto :eof
set CP=out
if exist lib\mysql-connector-j.jar set CP=out;lib\mysql-connector-j.jar
java -cp %CP% com.attendance.app.Application