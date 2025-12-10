# NettyMltsclient


🔐 mTLS Setup Commands
Generate certificates, keystores, and truststores (step-by-step)
Run the following commands in order. Replace passwords, CN, and IPs with your values.
👤 Server Side
✅ 1. Generate Server Keystore (server.p12)— Windows example:
"C:\Program Files\Amazon Corretto\jdk17.0.16_8\bin\keytool.exe" ^ -genkeypair -alias server -keyalg RSA -keysize 2048 -validity 3650 ^ -dname "CN=192.168.1.100, OU=IT, O=Imark, L=Kathmandu, ST=Bagmati, C=NP" ^ -storetype PKCS12 -keystore server.p12 -storepass qwertyuiop -keypass qwertyuiop ^ -ext SAN=IP:192.168.18.12
✅ 2. Export Server Certificate (server.crt)
"C:\Program Files\Amazon Corretto\jdk17.0.16_8\bin\keytool.exe" ^ -exportcert -alias server -keystore server.p12 -storepass qwertyuiop -rfc -file server.crt
✅ 3. Create **Server Truststore (server-truststore.p12) with Client Cert
 Later we’ll import `client.crt` here. For now, skip until client cert is generated.
👤 Client Side
✅ 4. Generate Client Keystore (client.p12)
"C:\Program Files\Amazon Corretto\jdk17.0.16_8\bin\keytool.exe" ^ -genkeypair -alias client -keyalg RSA -keysize 2048 -validity 3650 ^ -dname "CN=192.168.1.101, OU=IT, O=Imark, L=Kathmandu, ST=Bagmati, C=NP" ^ -storetype PKCS12 -keystore client.p12 -storepass qwertyuiop -keypass qwertyuiop ^ -ext SAN=IP:192.168.18.12
✅ 5. Export Client Certificate (client.crt)
"C:\Program Files\Amazon Corretto\jdk17.0.16_8\bin\keytool.exe" ^ -exportcert -alias client -keystore client.p12 -storepass qwertyuiop -rfc -file client.crt
✅ 6. Create Client Truststore (client-truststore.p12) with Server Cert
"C:\Program Files\Amazon Corretto\jdk17.0.16_8\bin\keytool.exe" ^ -importcert -alias server -file server.crt ^ -keystore client-truststore.p12 -storetype PKCS12 -storepass qwertyuiop -noprompt
🔄 Back to Server
✅ 7. Create **Server Truststore (server-truststore.p12)** with **Client Cert**
"C:\Program Files\Amazon Corretto\jdk17.0.16_8\bin\keytool.exe" ^ -importcert -alias client -file client.crt ^ -keystore server-truststore.p12 -storetype PKCS12 -storepass qwertyuiop -noprompt
1️⃣ Server CA Certificate
From your server keystore (server.p12):
"C:\Program Files\Amazon Corretto\jdk17.0.16_8\bin\keytool.exe" ^ -exportcert -alias server -keystore server.p12 -storepass qwertyuiop -rfc -file server-ca.crt
 Output: server-ca.crt
 Use this as the trusted CA certificate on the client side.
2️⃣ Client CA Certificate
From your client keystore (client.p12):
"C:\Program Files\Amazon Corretto\jdk17.0.16_8\bin\keytool.exe" ^ -exportcert -alias client -keystore client.p12 -storepass qwertyuiop -rfc -file client-ca.crt
 Output: client-ca.crt
 Use this as the trusted CA certificate on the server side.