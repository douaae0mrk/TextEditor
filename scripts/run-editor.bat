@echo off
java -cp "%~dp0text-editor.jar;%~dp0lib\*" com.texteditor.Launcher

if errorlevel 1 pause