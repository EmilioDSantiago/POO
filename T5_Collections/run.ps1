# Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
Set-Location "D:\Eldic\POO\remote\POO\T5_Collections"
javac -d out .\src\TransportesIteso\*.java
java -cp out TransportesIteso.AppTransportes