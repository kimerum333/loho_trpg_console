@echo off
setlocal

docker compose -p loho-trpg-console-test -f docker-compose.test.yml down --volumes --remove-orphans
