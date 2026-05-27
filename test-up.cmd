@echo off
setlocal

set COMPOSE=docker compose -p loho-trpg-console-test -f docker-compose.test.yml

%COMPOSE% down --remove-orphans
if errorlevel 1 exit /b %errorlevel%

%COMPOSE% up -d --build --wait
if errorlevel 1 exit /b %errorlevel%

echo Loho TRPG Console test stack is ready.
echo Web through test Nginx: http://localhost:18088
echo Backend direct:         http://localhost:18080
echo Frontend direct:        http://localhost:15173
echo PostgreSQL test port:   localhost:15432
