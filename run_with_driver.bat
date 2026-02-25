@echo off
REM Run TestCompte with PostgreSQL JDBC driver placed in lib\ directory
REM If the driver jar is missing, try to download a known version from Maven Central.

if not exist lib (
  mkdir lib
)

rem Check for any postgresql JDBC jar in lib
set FOUND=0
for %%f in (lib\postgresql-*.jar) do (
  set FOUND=1
  goto :foundJar
)
:foundJar
if "%FOUND%"=="1" (
  echo PostgreSQL JDBC driver found in lib.
) else (
  echo No PostgreSQL JDBC driver found in lib.
  echo Attempting to download postgresql-42.6.0.jar from Maven Central using PowerShell...
  powershell -Command "try { Invoke-WebRequest -Uri 'https://repo1.maven.org/maven2/org/postgresql/postgresql/42.6.0/postgresql-42.6.0.jar' -OutFile 'lib\\postgresql-42.6.0.jar' -UseBasicParsing; exit 0 } catch { exit 1 }"
  if %ERRORLEVEL% NEQ 0 (
    echo Automatic download failed. Please download the driver manually:
    echo   https://jdbc.postgresql.org/download.html
    echo and place the jar ^(e.g. postgresql-42.x.x.jar^) into the lib directory.
    if "%NO_PAUSE%"=="" pause
    exit /b 1
  ) else (
    echo Download succeeded.
  )
)

rem Prompt for DB connection settings if not already set in environment
if "%DB_HOST%"=="" (
  set /p DB_HOST=DB host (default localhost):
  if "%DB_HOST%"=="" set DB_HOST=localhost
)
if "%DB_PORT%"=="" (
  set /p DB_PORT=DB port (default 5432):
  if "%DB_PORT%"=="" set DB_PORT=5432
)
if "%DB_NAME%"=="" (
  set /p DB_NAME=DB name (default testdb):
  if "%DB_NAME%"=="" set DB_NAME=testdb
)
if "%DB_USER%"=="" (
  set /p DB_USER=DB user (default postgres):
  if "%DB_USER%"=="" set DB_USER=postgres
)
if "%DB_PASS%"=="" (
  set /p DB_PASS=DB password:
)

rem If psql available, try to create the database (no-op if exists)
where psql >nul 2>&1
if %ERRORLEVEL%==0 (
  echo psql found — attempting to create database %DB_NAME% if needed...
  set PGPASSWORD=%DB_PASS%
  psql -h %DB_HOST% -p %DB_PORT% -U %DB_USER% -c "CREATE DATABASE \"%DB_NAME%\";" 2>nul || echo (create DB may have failed or already exists)
  set PGPASSWORD=
) else (
  echo psql not found in PATH; skipping automatic DB creation.
)

set CLASSPATH=.;lib\*
echo Running TestCompte with classpath %CLASSPATH%
java -cp %CLASSPATH% TestCompte
if "%NO_PAUSE%"=="" pause
