
MrK-File è un'applicazione Android nativa per esplorare e gestire i file presenti sul dispositivo. Il progetto utilizza Kotlin e Jetpack Compose 
propone un'interfaccia moderna, con strumenti per organizzare i contenuti e personalizzare l'esperienza d'uso.

Questa repository contiene il codice sorgente del progetto. L'app è in fase di sviluppo: funzionalità, interfaccia e compatibilità possono cambiare tra una versione e l'altra.
Funzionalità presenti nel progetto
- Esplorazione della memoria locale del dispositivo.
- Navigazione tra cartelle e file.
- Creazione di cartelle e file di testo.
- Operazioni sui file: copia, taglia, incolla, spostamento, rinomina ed eliminazione.
- Ricerca dei contenuti.
- Gestione dei preferiti per raggiungere rapidamente le cartelle.
- Ordinamento e scelta della modalità di visualizzazione.
- Visualizzazione delle informazioni e anteprima dei formati supportati.
- Impostazioni per tema, dimensione delle icone, file nascosti e conferma delle eliminazioni.
- Personalizzazione dell'aspetto e salvataggio delle preferenze.
Le funzionalità effettivamente disponibili possono dipendere dalla versione in uso e dai permessi concessi ad Android.

Stato del progetto
Fase di sviluppo: Fase 1 – File locali.

Il progetto è in evoluzione e non deve essere considerato una versione stabile o definitiva. Le funzioni di rete o di collegamento a server, se previste nella roadmap, 
non sono dichiarate come operative in questa versione.

Requisiti
Per compilare il progetto sono necessari:
- Android Studio compatibile con la toolchain del progetto, oppure JDK e Gradle tramite wrapper.
- Android SDK con compileSdk 37.
- Android SDK Platform 37 e relativi Build Tools.
- Un dispositivo o emulatore con Android 7.0 (API 24) o superiore per l'installazione.
Versioni e dipendenze Android/Kotlin sono definite in gradle/libs.versions.toml.
Compilazione da terminale (Ubuntu/Linux)
Clona la repository:
git clone https://github.com/USERNAME/REPOSITORY.git
cd REPOSITORY
Rendi eseguibile Gradle Wrapper:
chmod +x gradlew
Se Android SDK non viene rilevato automaticamente, crea local.properties nella cartella principale del progetto indicando il percorso corretto. Esempio:
echo "sdk.dir=$HOME/Android/Sdk" > local.properties
Compila la versione Debug:
./gradlew assembleDebug
Al termine, se la compilazione è riuscita, l'APK si trova normalmente in:
app/build/outputs/apk/debug/app-debug.apk
Per individuare il file:
find app/build/outputs/apk -type f -name "*.apk"
Compilazione con Android Studio
1. Apri Android Studio.
2. Seleziona Open e scegli la cartella della repository.
3. Attendi la sincronizzazione Gradle e l'installazione degli eventuali componenti SDK richiesti.
4. Seleziona la configurazione app.
5. Avvia l'app su un emulatore o su un dispositivo Android collegato.
Configurazione e firma
- local.properties contiene il percorso locale dell'Android SDK: non va condiviso nella repository.
- La configurazione Debug del progetto cerca debug.keystore nella cartella principale. Per una build locale puoi usare la chiave debug standard di Android, copiandola nel progetto:
  cp ~/.android/debug.keystore ./debug.keystore
- Non pubblicare mai keystore personali, password o chiavi private.
- La configurazione Release richiede un keystore di upload e le relative variabili d'ambiente (KEYSTORE_PATH, STORE_PASSWORD e KEY_PASSWORD). Non usare la chiave Debug per distribuire una release.
- Il progetto include il plugin Google Services con strategia WARN in assenza di google-services.json. Se in futuro vengono abilitate integrazioni Google/Firebase che lo richiedono, occorrerà configurare il file corretto per l'app; non inserire file di configurazione appartenenti ad altre applicazioni.
Permessi Android
Per la gestione dei file il manifest dichiara permessi di accesso allo spazio di archiviazione, incluso MANAGE_EXTERNAL_STORAGE. Android limita questo accesso e può richiedere un'autorizzazione esplicita nelle impostazioni di sistema.

Concedi soltanto i permessi necessari e verifica il comportamento sul dispositivo e sulla versione Android utilizzati.
Struttura del progetto
.
├── app/
│   └── src/main/
│       ├── java/com/example/
│       │   ├── data/       # Repository, impostazioni e persistenza
│       │   ├── model/      # Modelli dati
│       │   └── ui/         # Interfaccia, schermate e ViewModel
│       └── res/            # Risorse Android
├── gradle/
│   └── libs.versions.toml  # Versioni e dipendenze
├── build.gradle.kts
├── settings.gradle.kts
└── gradlew
Test
Per eseguire i test unitari:

./gradlew test

Per eseguire anche i test strumentali è necessario un dispositivo o emulatore configurato:

./gradlew connectedAndroidTest

Segnalazioni e contributi
Bug, suggerimenti e proposte possono essere segnalati tramite la sezione Issues della repository.

Prima di aprire una segnalazione, indica:
- versione dell'app;
- modello del dispositivo e versione Android;
- passaggi per riprodurre il problema;
- eventuali messaggi di errore o log pertinenti.
Licenza
La licenza non è specificata in questa repository. Finché non viene aggiunto un file LICENSE, non presumere che il codice possa essere riutilizzato, modificato o ridistribuito liberamente.
<p align="center">MrK-File · Progetto in sviluppo</p>
