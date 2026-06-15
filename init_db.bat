@echo off
chcp 65001 >nul

echo ====================================
echo TTMS - Database Initialization
echo ====================================
echo.

set PROJECT_DIR=%~dp0
set MYSQL_USER=root
set MYSQL_PASS=aA123456

echo.
echo Dropping existing database...
mysql -u root -p%MYSQL_PASS% -e "DROP DATABASE IF EXISTS ttms" 2>nul
echo [OK] Dropped existing database

echo Creating database...
mysql -u root -p%MYSQL_PASS% -e "CREATE DATABASE ttms" 2>nul
echo [OK] Created database ttms

echo Initializing tables...
mysql -u root -p%MYSQL_PASS% ttms -e "source %PROJECT_DIR%sql\init.sql" 2>nul
echo [OK] Database initialized

echo.
echo ====================================
echo  Database initialization complete
echo ====================================
echo.
pause
