# Comandos para ejecutar T2_Arrays

## 1) Compilar y ejecutar (recomendado)

Desde la carpeta `T2_Arrays`:

```powershell
cd D:\Eldic\POO\remote\POO\T2_Arrays
javac -d out .\src\shapes2d\rectangle.java .\src\App.java
java -cp out shapes2d.App
```

## 2) Si `App.java` está dentro del paquete `shapes2d`

```powershell
cd D:\Eldic\POO\remote\POO\T2_Arrays
javac -d out .\src\shapes2d\*.java
java -cp out shapes2d.App
```

## 3) Versión corta en una sola línea

```powershell
cd D:\Eldic\POO\remote\POO\T2_Arrays; javac -d out .\src\shapes2d\rectangle.java .\src\App.java; java -cp out shapes2d.App
```

## 4) Comando más cómodo con PowerShell

Crea un archivo `run.ps1` con esto:

```powershell
Set-Location "D:\Eldic\POO\remote\POO\T2_Arrays"
javac -d out .\src\shapes2d\rectangle.java .\src\App.java
java -cp out shapes2d.App
```

Y luego solo ejecutas:

```powershell
.\run.ps1
```

## 5) Evita este comando

```powershell
java .\src\App.java
```

Ese comando compila solo ese archivo y no incluye el paquete `shapes2d`, por eso falla.

## 6) Regla rápida

- `javac` compila
- `java` ejecuta
- `-d out` guarda los `.class` en una carpeta `out`
- `-cp out` indica dónde está esa carpeta para ejecutar

Si quieres, también te puedo dejar un `run.ps1` listo para copiar y pegar en esta carpeta.
