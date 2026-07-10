@echo off
cd /d C:\Users\asus\OneDrive\Desktop\SmartCampus\backend
.\[mvnw.cmd](mvnw.cmd) compile > compile_full.log 2>&1
echo Exit code: %ERRORLEVEL%
type compile_full.log
