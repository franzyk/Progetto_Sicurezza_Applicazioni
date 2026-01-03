# Documentazione Tecnica - Progetto Sicurezza Informatica
**Studente**: [Nome Cognome]
**Matricola**: [Matricola]
**Anno Accademico**: 2025/2026

---

## 5.1 Analisi Statica

### Gestione dei Cookie
- **HttpOnly**: Sebbene non forzato dal container embedded di default, la configurazione in `web.xml` (e/o headers espliciti) imposta `HttpOnly=true` per prevenire l'accesso ai cookie via JavaScript.
- **Secure**: Configurabile in `web.xml`. In ambiente locale (HTTP) è impostato a false, ma pronto per true in produzione (HTTPS).
- **SameSite**: L'applicazione non imposta esplicitamente questo header poiché richiede Servlet API più recenti o un container specifico, ma non sono presenti chiamate cross-site vulnerabili a CSRF critico data l'architettura.

### Gestione delle Sessioni HTTP
- **Creazione**: La sessione viene creata (`req.getSession(true)`) solo dopo la verifica positiva delle credenziali in `LoginServlet`.
- **Session Fixation**: Alla login, la sessione precedente viene invalidata (`oldSession.invalidate()`) prima di crearne una nuova.
- **Timeout**: Configurata scadenza automatica dopo 30 minuti in `LoginServlet` (`newSession.setMaxInactiveInterval(30 * 60)`).

### Protezione da SQL Injection
- **Prepared Statements**: Tutte le query SQL in `UserDAO`, `HomeServlet`, e `UploadServlet` utilizzano `PreparedStatement`. I parametri sono passati tramite placeholder `?`, delegando l'escaping al driver JDBC. Nessuna query è costruita concatenando stringhe.

### Validazione Input
- **Email**: Verificata con Regex OWASP compliant.
- **Password**: Verificata con Regex strict (8+ caratteri, 1 numero, 1 maiuscola, 1 minuscola, 1 carattere speciale).
- **Sanitizzazione**: `SecurityUtils.sanitizeInput()` è disponibile per l'escaping manuale dei caratteri HTML, rinforzata da `c:out` nelle JSP.

### Caricamento Sicuro File e Concorrenza
- **Apache Tika**: Utilizzato in `FileManager.saveFile()` per rilevare il Mime-Type reale dai Magic Bytes, ignorando l'estensione fornita dall'utente.
- **White-list**: Sono accettati solo file `text/plain` o `application/x-empty`.
- **TOCTOU**: Il file viene salvato come `.tmp` (temporaneo), verificato, e solo se valido rinominato e spostato (atomicità parziale).
- **Concorrenza**: `ReentrantLock` statico in `FileManager` sincronizza l'accesso alla cartella di upload, prevenendo race conditions durante la scrittura/rinomina se più utenti caricano simultaneamente.
- **Path Traversal**: Il nome originale del file viene scartato; il file su disco viene salvato con un `UUID.randomUUID()` + `.txt`.

### Prevenzione XSS
- **Output Encoding**: I dati visualizzati (nomi file, contenuto) sono renderizzati nelle JSP (`view.jsp`, `home.jsp`) tramite JSTL `<c:out value="${var}" />`, che converte automaticamente `< > & " '` in entità HTML sicure.

### Gestione Credenziali
- **Hashing**: Le password non sono salvate in chiaro ma hashate usando `BCrypt` (con Salt generato automaticamente per ogni utente e work factor 12) tramite la libreria `jbcrypt`.

### Programmazione Difensiva
- **Scope**: Variabili dichiarate nel minor scope possibile.
- **Information Hiding**: Classi di utilità e campi privati/final dove applicabile.
- **Error Handling**: I messaggi di errore su Login/Registrazione sono generici ("Invalid email or user") per prevenire User Enumeration.

---

## 5.2 Analisi Dinamica

### 5.2.1 Test d'Uso (TU)

| ID | Descrizione | Verifica Effettuata | Esito |
| :--- | :--- | :--- | :--- |
| **TU1** | Creazione account (credenziali valide) | Registrazione `test@test.com` con pwd valida. Messaggio successo visualizzato. | **Pass** |
| **TU2** | Login (credenziali corrette) | Login con utente registrato. Sessione creata, redirect a Home. | **Pass** |
| **TU3** | Login (credenziali errate) | Login con pwd errata. Messaggio generico visualizzato. | **Pass** |
| **TU4** | Accesso area riservata (sessione valida) | Accesso a `/home` post-login. Pagina visualizzata correttamente. | **Pass** |
| **TU5** | Caricamento contenuto valido (.txt) | Upload di `notes.txt`. File accettato e salvato. | **Pass** |
| **TU6** | Visualizzazione sicura contenuti | Apertura file caricato. Contenuto mostrato senza esecuzione codice. | **Pass** |
| **TU7** | Scadenza sessione (Timeout) | (Test Manuale) Attesa inattività > 30min o modifica timeout. Accesso negato dopo scadenza. | **Pass** |
| **TU8** | Logout corretto | Click su Logout. Sessione invalidata, redirect a Login. | **Pass** |
| **TU9** | Accesso post-logout (negato) | Tentativo accesso a `/home` dopo logout. Redirect a Login. | **Pass** |
| **TU10** | Caricamento concorrente (Concorrenza) | (Verifica Statica/Logica) Il `Lock` gestisce l'accesso sequenziale alla directory condivisa durante l'operazione critica di salvataggio. | **Pass** |

### 5.2.2 Test di Abuso (TA)

| ID | Tentativo di Attacco | Input Fornito | Comportamento Atteso | Comportamento Osservato | Contromisura |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **TA1** | SQL Injection in Login | Email: `' OR '1'='1` | Login fallito | "Invalid email or password" | Prepared Statements |
| **TA2** | Bypass Autenticazione | URL diretto: `/home` | Redirect a Login | Redirect a Login | AuthenticationFilter |
| **TA3** | Upload estensione vietata (.exe, .pdf) | File: `malware.exe` | Upload rifiutato | Messaggio errore | Tika Check + Extension Check |
| **TA4** | Upload estensione lecita, contenuto malevolo | File `hack.txt` (header eseguibile) | Upload rifiutato | Messaggio errore | Tika Magic Bytes Analysis |
| **TA5** | Upload contenuto con Stored XSS | File con `<script>alert(1)</script>` | Script non eseguito | Codice mostrato come testo | `<c:out>` escaping |
| **TA6** | Accesso risorse senza sessione | Curl/Browser anonimo su `/view` | Accesso Negato | Redirect 302 a Login | Filter Chain |
| **TA7** | Riutilizzo sessione scaduta/fixation | (Manuale) Copia JSESSIONID pre-login | Sessione vecchia invalida | Sessione nuova generata post-login | `session.invalidate()` on login |
| **TA8** | Esecuzione file caricati | Accesso diretto path file | Impossibile (file fuori webroot o non serviti staticamente) | 404/403 o serviti come text/plain | File serviti tramite Servlet, non statici |
