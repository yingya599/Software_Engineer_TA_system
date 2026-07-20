@echo off

REM Compile all Java files
javac -d bin com\smartta\main\Main.java com\smartta\model\*.java com\smartta\dao\*.java com\smartta\controller\*.java com\smartta\view\*.java

REM Run the application
java -cp bin com.smartta.main.Main

pause