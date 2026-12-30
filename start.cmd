@echo off
setlocal
cd /d "%~dp0"
chcp 65001 >nul
set "fx=%USERPROFILE%\.m2\repository\org\openjfx"
set "v=21.0.6"
set "mp=%fx%\javafx-base\%v%\javafx-base-%v%-win.jar;%fx%\javafx-graphics\%v%\javafx-graphics-%v%-win.jar"
set "mp=%mp%;%fx%\javafx-controls\%v%\javafx-controls-%v%-win.jar;%fx%\javafx-fxml\%v%\javafx-fxml-%v%-win.jar"
for %%M in (base graphics controls fxml) do if not exist "%fx%\javafx-%%M\%v%\javafx-%%M-%v%-win.jar" goto maven
javac --release 17 -encoding UTF-8 --module-path "%mp%" -d target\classes src\main\java\module-info.java src\main\java\ru\kochedykovdev\translator\*.java
if errorlevel 1 goto failed
copy /y "src\main\resources\ru\kochedykovdev\translator\main-view.fxml" "target\classes\ru\kochedykovdev\translator\" >nul
if errorlevel 1 goto failed
if /i "%~1"=="build" exit /b 0
java --enable-native-access=javafx.graphics --module-path "%mp%;target\classes" -m ru.kochedykovdev.translator/ru.kochedykovdev.translator.MainApplication
if errorlevel 1 goto failed
exit /b 0
:maven
where mvn >nul 2>nul
if errorlevel 1 (
    echo Откройте pom.xml в IntelliJ IDEA и загрузите зависимости Maven. Нужен JDK 17 или новее.
    goto failed
)
if /i "%~1"=="build" (
    call mvn compile
) else (
    call mvn javafx:run
)
if errorlevel 1 goto failed
exit /b 0
:failed
pause
exit /b 1
