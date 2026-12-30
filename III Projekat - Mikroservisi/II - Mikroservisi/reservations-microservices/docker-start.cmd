@echo off
REM Pokrece CEO sistem u Docker-u: MariaDB, RabbitMQ, 4 servisa i gateway.
REM Prvi put traje duze: preuzimaju se image-i i Maven biblioteke i kompajlira se kod.
cd /d "%~dp0"
docker compose --profile app up -d --build
echo.
docker compose --profile app ps
echo.
echo Gateway:            http://localhost:8080
echo RabbitMQ konzola:   http://localhost:15672  (guest / guest)
echo Logovi jednog servisa: docker compose logs -f reservation-service
pause
