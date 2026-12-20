# Правила R8 для release (TASK-01.05).
# Compose, AppCompat і AndroidX постачають власні правила (consumer rules), тож тут лише те,
# що бібліотеки шукають через рефлексію і що R8 сам не бачить.

# --- Angus Mail (DEC-004), правила перевірено в прототипі (P1, R8) ---
# Діють, коли бібліотеку буде додано (TASK-06.01); доти не знаходять класів і нічого не змінюють.
# Сховища створюються через рефлексію за іменами класів із META-INF/javamail.providers.
-keep class org.eclipse.angus.mail.imap.IMAPStore { public <init>(...); }
-keep class org.eclipse.angus.mail.imap.IMAPSSLStore { public <init>(...); }
-keep class org.eclipse.angus.mail.pop3.POP3Store { public <init>(...); }
-keep class org.eclipse.angus.mail.pop3.POP3SSLStore { public <init>(...); }
# Провайдери з META-INF/services (ServiceLoader).
-keep class * extends jakarta.mail.Provider { public <init>(...); }
-keep class * implements jakarta.mail.util.StreamProvider { public <init>(...); }
-keep class * implements jakarta.activation.spi.MailcapRegistryProvider { public <init>(...); }
-keep class * implements jakarta.activation.spi.MimeTypeRegistryProvider { public <init>(...); }
# На Android немає javax.security.sasl; Angus використовує його лише для SASL (вимкнено).
-dontwarn javax.security.sasl.**
-dontwarn javax.security.auth.callback.NameCallback

# --- Room 3 + SQLCipher (DEC-018) ---
# Правила постачаються разом із бібліотеками (consumer rules); перевірено в прототипі (P7).
