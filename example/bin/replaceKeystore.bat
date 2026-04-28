@ECHO OFF
IF "%1" == "" GOTO NO-FILE
IF NOT EXIST myKeystore GOTO KEYTOOL
DEL myKeystore

:KEYTOOL
keytool -import -alias trustedCert -file %1 -keystore myKeystore -storepass password -noprompt
GOTO END

:NO-FILE
    ECHO Please supply a valid filename: e.g. "replaceKeystore.bat mycert.crt"

:END

