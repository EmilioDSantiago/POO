# Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
Set-Location "D:\Eldic\POO\remote\POO\T3_Clases"
javac -d out .\src\App.java .\src\Videogame\*.java
java -cp out Videogame.App