@echo off
REM Zaustavlja i brise kontejnere celog sistema. Podaci baze ostaju u volumenu mariadb-data.
cd /d "%~dp0"
docker compose --profile app down
pause
