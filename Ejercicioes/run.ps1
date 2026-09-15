# Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
Set-Location "D:\Eldic\POO\remote\POO\T2_Arrays"
javac -d out .\src\App.java .\src\shapes2d\Rectangle.java
java -cp out shapes2d.App
