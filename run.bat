@echo off
cls
echo ===================================================
echo     Group 6 - Modern JavaFX Todo Application
echo ===================================================
echo.
echo Please choose an option:
echo [1] Compile and Run Application (with Assertions)
echo [2] Generate HTML Javadocs
echo [3] Compile only
echo [4] Run only
echo [5] Exit
echo.
set /p opt="Enter choice (1-5) [Default is 1]: "
if "%opt%"=="" set opt=1

if "%opt%"=="1" goto compile_and_run
if "%opt%"=="2" goto javadoc
if "%opt%"=="3" goto compile
if "%opt%"=="4" goto run
if "%opt%"=="5" goto exit

:compile_and_run
echo.
echo [+] Creating output directories...
if not exist bin mkdir bin
echo [+] Compiling App.java...
javac --module-path "lib" --add-modules javafx.controls,javafx.fxml -d bin src/App.java
if %errorlevel% neq 0 (
    echo [x] Compilation failed!
    pause
    goto exit
)
echo [+] Compilation successful!
echo [+] Running App with EnableAssertions (-ea) flag...
java -ea --module-path "lib" --add-modules javafx.controls,javafx.fxml -cp bin App
pause
goto exit

:javadoc
echo.
echo [+] Creating docs/ directory...
if not exist docs mkdir docs
echo [+] Generating Javadocs...
javadoc --module-path "lib" --add-modules javafx.controls,javafx.fxml -d docs -sourcepath src src/App.java
if %errorlevel% neq 0 (
    echo [x] Javadoc generation failed!
    pause
    goto exit
)
echo [+] Javadocs generated successfully in docs/ folder!
pause
goto exit

:compile
echo.
echo [+] Creating bin/ directory...
if not exist bin mkdir bin
echo [+] Compiling App.java...
javac --module-path "lib" --add-modules javafx.controls,javafx.fxml -d bin src/App.java
if %errorlevel% neq 0 (
    echo [x] Compilation failed!
    pause
    goto exit
)
echo [+] Compilation successful!
pause
goto exit

:run
echo.
echo [+] Running App with EnableAssertions (-ea) flag...
java -ea --module-path "lib" --add-modules javafx.controls,javafx.fxml -cp bin App
pause
goto exit

:exit
echo.
echo Goodbye!
