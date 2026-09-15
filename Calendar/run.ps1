# Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
Set-Location "D:\Eldic\POO\remote\POO\Calendar"
javac -d out .\src\App.java
java -cp out App