@echo off
setlocal

docker compose -p loho-cms-test -f docker-compose.test.yml down --volumes --remove-orphans
