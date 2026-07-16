@echo off
set PATH=C:\Users\Administrator\apache-maven-3.9.6\bin;%PATH%
CD /D C:\Users\Administrator\CodeBuddy\zrm\ai-prototype\backend
echo Starting Spring Boot with profile=dev...
call mvn spring-boot:run -Dspring-boot.run.profiles=dev
