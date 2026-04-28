if [ -f "$1" ]; then
    if [ -f myKeystore ]; then
    	rm myKeystore
    fi
    keytool -import -alias trustedCert -file $1 -keystore myKeystore -storepass password -noprompt
else
    echo "Please supply a valid filename: e.g. \"replaceKeystore.sh mycert.crt\""
fi
