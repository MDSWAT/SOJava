@echo off
rem Lab 3 SO - Administrarea Windows (Windows 7). Rulare: cmd ca Administrator, apoi D:\LAB3.BAT
setlocal EnableDelayedExpansion
set R=C:\LL3_rezultate
if not exist %R% mkdir %R%
mode con: cols=110 lines=45
color 07

cls
echo ===== PREGATIRE: politica de parole (complexitate, minim 8 caractere, expira la 30 zile) =====
secedit /configure /db %TEMP%\lab3.sdb /cfg "%~dp0POLITICA.INF" /areas SECURITYPOLICY /quiet
net accounts
echo.
echo ===== PAROLE: introduse de student (minim 8 caractere, litere mari+mici+cifre, ex: Lab3Sist2026) =====
echo --- Student1 ---
net user Student1 * /add /fullname:"Student Unu" /comment:"Lab3 SO"
echo --- Student2 ---
net user Student2 * /add /fullname:"Student Doi" /comment:"Lab3 SO"
echo --- Student3 ---
net user Student3 * /add /fullname:"Student Trei" /comment:"Lab3 SO"
pause
cls

echo ===== SARCINA 1: Crearea utilizatorilor noi (Student1, Student2) =====
net user Student1 /logonpasswordchg:yes >nul
net user > %R%\01.txt
net user Student1 | findstr /i /c:"User name" /c:"Full Name" /c:"Account active" /c:"Password expires" /c:"User may change" /c:"Local Group" >> %R%\01.txt
type %R%\01.txt
echo.
echo (Student1 este obligat sa schimbe parola la prima logare: /logonpasswordchg:yes)
pause
cls

echo ===== SARCINA 2: Student1 devine Administrator, Student2 se sterge =====
net localgroup Administrators Student1 /add
net user Student2 /delete
echo.
net localgroup Administrators > %R%\02.txt
net user >> %R%\02.txt
type %R%\02.txt
pause
cls

echo ===== SARCINA 3: Parola complexa (Student3) si expirare la 30 de zile =====
net accounts > %R%\03.txt
net user Student3 | findstr /i /c:"User name" /c:"Password last set" /c:"Password expires" >> %R%\03.txt
type %R%\03.txt
echo.
echo Politica aplicata cu secedit: PasswordComplexity=1, MinimumPasswordLength=8, MaximumPasswordAge=30
pause
cls

echo ===== SARCINA 4: Grupul Laborator cu Student1 si Student3 =====
net localgroup Laborator /add /comment:"Grup Lab3 SO"
net localgroup Laborator Student1 Student3 /add
echo.
net localgroup Laborator > %R%\04.txt
type %R%\04.txt
pause
cls

echo ===== SARCINA 5: Restrictii pentru grupul Laborator =====
if not exist C:\DateAdmin mkdir C:\DateAdmin
echo Date administrative > C:\DateAdmin\secret.txt
icacls C:\DateAdmin /deny Laborator:(OI)(CI)F >nul
if not exist C:\Instalari mkdir C:\Instalari
icacls C:\Instalari /deny Laborator:(OI)(CI)(W,WD,AD) >nul
echo Folderul C:\DateAdmin - acces interzis grupului Laborator:
icacls C:\DateAdmin > %R%\05.txt
echo Folderul C:\Instalari - grupul Laborator nu poate scrie/instala aici: >> %R%\05.txt
icacls C:\Instalari >> %R%\05.txt
type %R%\05.txt
pause
cls

echo ===== SARCINA 6: Monitorizarea logarilor (Security log, ID 4624 = logare, 4634 = deconectare) =====
wevtutil qe Security /q:"*[System[(EventID=4624 or EventID=4634)]]" /c:6 /rd:true /f:text > %R%\06_evenimente.txt
findstr /i /c:"Date:" /c:"Event ID:" /c:"Account Name:" /c:"Logon Type:" %R%\06_evenimente.txt
wevtutil epl Security %R%\06_securitate.evtx /ow:true
echo.
echo Export complet: %R%\06_securitate.evtx (se deschide in Event Viewer)
pause
cls

echo ===== SARCINA 7 (Nivel 1): citire / creare / modificare in Registru =====
echo -- Citire: versiunea Windows --
reg query "HKLM\SOFTWARE\Microsoft\Windows NT\CurrentVersion" /v ProductName
reg query "HKLM\SOFTWARE\Microsoft\Windows NT\CurrentVersion" /v CurrentBuild
echo -- Creare: HKCU\Software\LabSO3 --
reg add HKCU\Software\LabSO3 /v Student /t REG_SZ /d "Nume Prenume" /f >nul
reg add HKCU\Software\LabSO3 /v Nota /t REG_DWORD /d 8 /f >nul
reg query HKCU\Software\LabSO3
echo -- Modificare: Nota 8 -^> 10 --
reg add HKCU\Software\LabSO3 /v Nota /t REG_DWORD /d 10 /f >nul
reg query HKCU\Software\LabSO3 /v Nota
reg query HKCU\Software\LabSO3 > %R%\07.txt
pause
cls

echo ===== SARCINA 8 (Nivel 2): stergere, Multi-String, copie de siguranta =====
reg add HKCU\Software\LabSO3\DeSters /f >nul
echo -- Inainte de stergere --
reg query HKCU\Software\LabSO3 /k /f DeSters
reg delete HKCU\Software\LabSO3\DeSters /f >nul
echo -- Dupa stergere --
reg query HKCU\Software\LabSO3 /k /f DeSters
echo -- Parametru REG_MULTI_SZ --
reg add HKCU\Software\LabSO3 /v Discipline /t REG_MULTI_SZ /d "Sisteme de operare\0Retele\0Baze de date" /f >nul
reg query HKCU\Software\LabSO3 /v Discipline
echo -- Backup (export .reg) --
reg export HKCU\Software\LabSO3 %R%\08_backup_LabSO3.reg /y
dir %R%\08_backup_LabSO3.reg | findstr /i "reg"
pause
cls

echo ===== SARCINA 9 (Nivel 3): automatizare, serviciu, pornire automata =====
echo Acest fisier .bat este automatizarea modificarilor din registru (9.1).
sc create LabSO3Svc binPath= "C:\Windows\System32\notepad.exe" start= demand DisplayName= "Lab3 SO - serviciu test" >nul
reg add HKLM\SYSTEM\CurrentControlSet\Services\LabSO3Svc /v Description /t REG_SZ /d "Serviciu creat pentru Lab3 SO" /f >nul
reg add HKLM\SYSTEM\CurrentControlSet\Services\LabSO3Svc /v Start /t REG_DWORD /d 4 /f >nul
echo -- Serviciul LabSO3Svc dupa modificarea prin registru (Start=4 = Disabled) --
sc qc LabSO3Svc | findstr /i "SERVICE_NAME START_TYPE DISPLAY_NAME"
reg query HKLM\SYSTEM\CurrentControlSet\Services\LabSO3Svc /v Description
echo -- Program la pornire (cheia Run) --
reg add HKCU\Software\Microsoft\Windows\CurrentVersion\Run /v LabSO3_Notepad /t REG_SZ /d "C:\Windows\System32\notepad.exe" /f >nul
reg query HKCU\Software\Microsoft\Windows\CurrentVersion\Run /v LabSO3_Notepad
sc qc LabSO3Svc > %R%\09.txt
pause
cls

echo ===== SARCINILE 10-12: Fisierul de pagina (pagefile.sys) =====
dir /a:h C:\pagefile.sys | findstr /i "pagefile"
echo.
wmic pagefile get Name,AllocatedBaseSize,CurrentUsage,PeakUsage
wmic computersystem get AutomaticManagedPagefile
for /f "tokens=2 delims==" %%a in ('wmic os get TotalVisibleMemorySize /value') do for /f %%b in ("%%a") do set RAMKB=%%b
set /a RAMMB=RAMKB/1024
set /a MIN=RAMMB*3/2
set /a MAX=RAMMB*3
echo RAM: %RAMMB% MB   Recomandat: minim 1,5 x RAM = %MIN% MB, maxim 3 x RAM = %MAX% MB
(wmic pagefile list /format:list & echo RAM=%RAMMB% MB MIN=%MIN% MAX=%MAX%) > %R%\10-12.txt
pause
cls

echo ===== SARCINA 13: Dimensiune personalizata a fisierului de pagina =====
wmic computersystem where name="%COMPUTERNAME%" set AutomaticManagedPagefile=False >nul
wmic pagefileset where name="C:\\pagefile.sys" set InitialSize=2048,MaximumSize=4096 >nul
echo Valori alese: 2048-4096 MB (1,5x-3x RAM ar depasi spatiul liber de pe discul de 20 GB)
wmic pagefileset get Name,InitialSize,MaximumSize
wmic computersystem get AutomaticManagedPagefile
echo Noile valori se aplica dupa repornire.
wmic pagefileset list /format:list > %R%\13.txt
pause
cls
echo GATA. Rezultatele sunt in %R%
dir /b %R%
