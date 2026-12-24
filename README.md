
MRK-FILE
File manager Android con gestione dei file locali, connessioni a server personali e widget personalizzabili
================================================================================

PANORAMICA
----------

MrK-File è un file manager Android nativo sviluppato in Kotlin con Jetpack Compose.

Il progetto riunisce in un'unica applicazione l'esplorazione della memoria del dispositivo, la gestione dei file e delle cartelle, l'accesso a server personali e un sistema di widget configurabili. L'interfaccia è progettata per essere personalizzabile e per offrire strumenti rapidi di organizzazione e accesso ai contenuti.

STATO DEL PROGETTO
------------------

Il progetto è attualmente in sviluppo. Funzionalità, interfaccia e compatibilità possono cambiare tra una versione e l'altra. Prima di utilizzare l'applicazione per operazioni importanti, verificare il comportamento della versione installata e mantenere copie di sicurezza dei propri dati.

FUNZIONALITÀ
-----------

1. GESTIONE DEI FILE LOCALI

- Navigazione tra cartelle e memoria del dispositivo.
- Ricerca di file e cartelle.
- Creazione di cartelle e file di testo.
- Copia, taglia, incolla e spostamento degli elementi.
- Rinomina ed eliminazione di file e cartelle.
- Selezione multipla degli elementi.
- Condivisione dei file tramite altre applicazioni.
- Apertura dei file con le applicazioni compatibili installate sul dispositivo.
- Gestione dei preferiti per raggiungere rapidamente le cartelle utilizzate più spesso.
- Ordinamento dei contenuti e scelta della modalità di visualizzazione.
- Visualizzazione delle informazioni e anteprima dei contenuti supportati.
- Gestione delle miniature PDF, ove supportata.

La disponibilità di alcune operazioni dipende dai permessi concessi all'applicazione e dalle limitazioni imposte dalla versione di Android.

2. CONNESSIONI A SERVER PERSONALI

Il progetto include funzionalità per collegarsi a server personali e consultare file archiviati in remoto.

- Profili di connessione salvabili.
- Supporto implementato per i protocolli SFTP e WebDAV.
- Navigazione delle cartelle remote.
- Operazioni di trasferimento tra dispositivo e server, secondo le funzioni disponibili.
- Schermate dedicate alla gestione dei server e dei trasferimenti.
- Gestione delle credenziali tramite un componente dedicato di archiviazione protetta.

La disponibilità delle singole operazioni remote può dipendere dal protocollo, dalle autorizzazioni configurate sul server e dalla versione dell'applicazione. Prima di trasferire o modificare dati, verificare attentamente il server selezionato.

3. WIDGET ANDROID

MrK-File include diverse famiglie di widget per rendere più rapido l'accesso a file, cartelle e informazioni.

Tra le tipologie previste dal progetto sono presenti:

- Widget per collegamenti a file e cartelle.
- Widget per l'accesso ai preferiti.
- Layout di dimensioni differenti.
- Widget di stato.
- Editor e schermate di configurazione.
- Moduli visuali personalizzabili in stile cyberpunk.

Il sistema di widget è pensato per consentire la personalizzazione dell'aspetto e dei contenuti visualizzati. Le opzioni effettivamente disponibili possono variare in base al tipo di widget e alla versione installata.

4. PERSONALIZZAZIONE DELL'INTERFACCIA

- Temi e preset grafici.
- Schermate dedicate alla personalizzazione dell'aspetto.
- Impostazioni e preferenze persistenti.
- Componenti e moduli visuali configurabili, dove supportati.

TECNOLOGIE UTILIZZATE
---------------------

Il progetto utilizza le seguenti tecnologie e librerie:

- Kotlin come linguaggio principale.
- Jetpack Compose per la realizzazione dell'interfaccia.
- Material 3 per i componenti grafici.
- AndroidX per le librerie di supporto Android.
- Room per la persistenza dei dati locali.
- DataStore per la gestione delle preferenze.
- Kotlin Coroutines per le operazioni asincrone.
- OkHttp per le comunicazioni di rete.
- JSch per il supporto SFTP.
- Coil per il caricamento delle immagini.
- Gradle Kotlin DSL per la configurazione della build.
- KSP per la generazione del codice.

REQUISITI
---------

Configurazione dichiarata dal progetto:

Piattaforma: Android
Linguaggio: Kotlin
Versione minima Android: Android 7.0 (API 24)
Compile SDK: 37
Target SDK: 37
Versione applicazione: 1.0
Version code: 1

Per compilare il progetto sono necessari Android SDK con la piattaforma API 37 e gli strumenti richiesti dalla versione di Android Gradle Plugin utilizzata dal progetto. È possibile utilizzare Android Studio oppure il Gradle Wrapper incluso nella repository.

COMPILAZIONE DA TERMINALE - UBUNTU E LINUX
-----------------------------------------

1. CLONARE IL REPOSITORY

Clonare il repository GitHub sul proprio computer e accedere alla cartella del progetto.

Comandi da eseguire, sostituendo USERNAME/REPOSITORY con il percorso effettivo del repository:

git clone https://github.com/USERNAME/REPOSITORY.git
cd REPOSITORY

2. CONFIGURARE ANDROID SDK

Se Gradle non individua automaticamente Android SDK, creare nella cartella principale del progetto il file local.properties.

Nel file indicare il percorso dell'SDK installato sul proprio computer. Esempio per Linux:

sdk.dir=/home/UTENTE/Android/Sdk

Sostituire UTENTE con il nome dell'utente Linux e verificare che il percorso corrisponda alla posizione effettiva dell'Android SDK.

Il file local.properties è specifico del computer e non deve essere caricato nel repository GitHub.

3. PREPARARE LA CHIAVE DI DEBUG

La configurazione debug del progetto cerca un file chiamato debug.keystore nella cartella principale del progetto.

Se sul computer è già presente la chiave debug standard di Android, su Linux è normalmente possibile copiarla nella cartella del progetto con il comando:

cp ~/.android/debug.keystore ./debug.keystore

Se il file non esiste, occorre generare una chiave debug tramite gli strumenti Android.

La chiave debug serve per compilare e installare versioni di prova. Non deve essere utilizzata per distribuire una versione release pubblica.

4. COMPILARE LA VERSIONE DEBUG

Dalla cartella principale del progetto, rendere eseguibile il Gradle Wrapper:

chmod +x gradlew

Avviare quindi la compilazione:

./gradlew assembleDebug

Se la compilazione termina correttamente, il file APK viene normalmente generato nel percorso:

app/build/outputs/apk/debug/app-debug.apk

5. INSTALLARE L'APK TRAMITE ADB

Collegare il dispositivo Android al computer, verificare che il debug USB sia autorizzato e che il dispositivo venga riconosciuto da ADB.

Per installare o aggiornare l'applicazione utilizzare:

adb install -r app/build/outputs/apk/debug/app-debug.apk

COMPILAZIONE CON ANDROID STUDIO
-------------------------------

1. Avviare Android Studio.
2. Selezionare Open e scegliere la cartella principale del progetto.
3. Attendere il completamento della sincronizzazione Gradle.
4. Verificare che Android SDK e local.properties siano configurati correttamente.
5. Preparare debug.keystore come descritto nella sezione precedente.
6. Selezionare la configurazione app.
7. Avviare l'applicazione su un dispositivo Android collegato o su un emulatore.

BUILD RELEASE E FIRMA DELL'APPLICAZIONE
---------------------------------------

La configurazione release del progetto utilizza un keystore di distribuzione.

Il percorso del keystore e le password vengono letti dalle seguenti variabili d'ambiente:

KEYSTORE_PATH
STORE_PASSWORD
KEY_PASSWORD

Se KEYSTORE_PATH non è impostata, il progetto cerca il file my-upload-key.jks nella cartella principale. L'alias configurato nel Gradle è upload.

Prima di creare una release:

- Generare un keystore personale destinato alla distribuzione.
- Configurare correttamente il percorso e le variabili d'ambiente richieste.
- Conservare il keystore in un luogo sicuro.
- Conservare una copia di sicurezza del keystore e delle informazioni necessarie per utilizzarlo.
- Non caricare su GitHub keystore, password o chiavi private.
- Non utilizzare la chiave debug per firmare una versione destinata alla distribuzione.

La perdita del keystore di distribuzione può impedire la pubblicazione di aggiornamenti compatibili con una versione già distribuita.

GOOGLE SERVICES
---------------

Il progetto include il plugin Google Services. In assenza del file google-services.json è prevista una gestione di avviso nella configurazione descritta dal progetto.

Se in futuro vengono abilitate integrazioni Google o Firebase che richiedono tale file, sarà necessario configurare quello corretto per questa applicazione. Non utilizzare file di configurazione appartenenti ad altre applicazioni.

PERMESSI E PRIVACY
------------------

Per esplorare e gestire i file locali, l'applicazione dichiara permessi Android relativi alla lettura e alla scrittura dello spazio di archiviazione, incluso MANAGE_EXTERNAL_STORAGE.

Android può richiedere un'autorizzazione specifica dell'utente per l'accesso esteso ai file. La disponibilità e le modalità di concessione dipendono dalla versione del sistema operativo e dalle relative policy.

Concedere i permessi solo dopo averne compreso la funzione. Le connessioni ai server richiedono inoltre l'accesso alla rete.

Quando si configura una connessione remota, verificare sempre indirizzo del server, protocollo, certificati e credenziali. Non condividere screenshot o log contenenti password, token, indirizzi privati o altri dati riservati.

TEST
----

Il progetto contiene test unitari e test strumentali.

Per eseguire i test unitari utilizzare:

./gradlew test

Per eseguire i test strumentali è necessario disporre di un dispositivo Android o di un emulatore configurato:

./gradlew connectedAndroidTest

STRUTTURA DEL PROGETTO
----------------------

La struttura principale del repository è organizzata indicativamente nel modo seguente:

cartella principale
|
+-- app/
|   |
|   +-- src/
|       |
|       +-- main/
|       |   |
|       |   +-- java/com/example/
|       |   |   |
|       |   |   +-- data/       Repository, database e accesso ai dati
|       |   |   +-- model/      Modelli dati
|       |   |   +-- ui/         Schermate, componenti e ViewModel
|       |   |   +-- widget/     Widget Android
|       |   |   +-- widgets/    Motore e moduli dei widget personalizzati
|       |   |
|       |   +-- res/            Risorse Android
|       |
|       +-- test/               Test unitari
|       +-- androidTest/        Test strumentali
|
+-- gradle/
+-- build.gradle.kts
+-- settings.gradle.kts
+-- gradlew

La struttura può evolvere durante lo sviluppo del progetto.

SEGNALAZIONE DI PROBLEMI
------------------------

Per segnalare un problema, utilizzare la sezione Issues del repository GitHub.

Una segnalazione utile dovrebbe includere:

- Versione dell'applicazione.
- Modello del dispositivo.
- Versione Android.
- Descrizione del problema.
- Passaggi necessari per riprodurre il problema.
- Comportamento atteso.
- Comportamento effettivamente osservato.
- Eventuali messaggi di errore o log pertinenti.

Prima di allegare screenshot o log, rimuovere dati personali, credenziali, token, indirizzi dei server e qualsiasi altra informazione riservata.

CONTRIBUTI
----------

Suggerimenti, segnalazioni e proposte di miglioramento possono essere inviati tramite GitHub Issues.

Prima di proporre modifiche importanti, è consigliabile descrivere il problema o la funzionalità desiderata, così da poter valutare la compatibilità con l'architettura e gli obiettivi del progetto.

LICENZA
-------

Al momento il repository non dichiara una licenza.

In assenza di un file LICENSE, non si deve presumere che il codice possa essere riutilizzato, modificato o ridistribuito liberamente. La licenza dovrà essere scelta e aggiunta dal titolare del progetto.

MRK-FILE
Progetto in sviluppo
