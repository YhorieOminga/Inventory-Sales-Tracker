@echo off
cd /d "%~dp0"
for %%f in (dist\*.jar) do (
    java --enable-native-access=ALL-UNNAMED -jar "%%f"
    goto :done
)
echo Could not find a .jar file in the dist folder.
echo Open the project in NetBeans and choose Clean and Build first.
:done
pause