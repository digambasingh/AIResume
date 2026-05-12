@echo off
echo Starting Resume Builder Microservices...

echo Starting Eureka Service...
start "Eureka Service" /D "eureka-service" mvn spring-boot:run
timeout /t 15

echo Starting API Gateway...
start "API Gateway" /D "api-gateway" mvn spring-boot:run

echo Starting Auth Service...
start "Auth Service" /D "auth-service" mvn spring-boot:run

echo Starting Resume Service...
start "Resume Service" /D "resume-service" mvn spring-boot:run

echo Starting Feedback Service...
start "Feedback Service" /D "feedback-service" mvn spring-boot:run

echo Starting Job Match Service...
start "Job Match Service" /D "jobmatch-service" mvn spring-boot:run

echo All services started in separate windows.
pause
