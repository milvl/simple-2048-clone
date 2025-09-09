# Jednoduchý Android klon hry 2048

> Autor: Milan Vlachovký

## Obsah

- [1. Úvod](#1-úvod)
- [2. Popis hry](#2-popis-hry)
- [3. Architektura systému](#3-architektura-systému)
- [4. Návod na zprovoznění](#4-návod-na-zprovoznění)
- [5. Struktura projektu](#5-struktura-projektu)
- [6. Pohledy uživatelského rozhraní](#6-pohledy-uživatelského-rozhraní)
- [7. Testování](#7-testování)
- [8. Algoritmické a implementační detaily](#8-algoritmické-a-implementační-detaily)
- [9. Závěr](#9-závěr)

## 1. Úvod

Cílem tohoto projektu bylo vytvořit jednoduchý klon hry *&bdquo;2048&ldquo;*. Hra vznikala jako univerzitní projekt, je napsána v jazyce Kotlin a je určena pro běh na platformě Android. Hra je vytvořena tak, aby se pohodlně ovládala v souladu s dnešními standardy pro mobilní hry. Hra je pojata minimalisticky, neboť i původní hra *&bdquo;2048&ldquo;* je velmi jednoduchá a minimalistická. Hra obsahuje i žebříček nejlepších hráču, takže je vhodná pro skupinovou kompetici hráců. Hra je určena pro všechny věkové kategorie a je vhodná pro všechny, kteří mají rádi logické hry. Název projektu je *&bdquo;Simple2048Clone&ldquo;*

## 2. Popis hry

Cílem hry je posouvat číselné dlaždice na čtvercové mřížce o rozměru 4x4 tak, aby se spojily dlaždice se stejnými čísly a vytvořily jednu dlaždici s dvojnásobným číslem. Hráč může posouvat dlaždice ve čtyřech směrech: nahoru, dolů, doleva a doprava. Každým tahem se na náhodné prázdné místo v mřížce přidá nová dlaždice s hodnotou 2 nebo 4.

### Hlavní pravidla hry

- Sloučení dlaždic:
  - Když se dvě stejná čísla dotknou, spojí se do jedné dlaždice, která má hodnotu součtu obou čísel.
  - > Oproti standardní variantě hry *&bdquo;2048&ldquo;* je v této hře možné sloučit i více než dvě dlaždice najednou (např. řádek 2, 2, 2, 2 -> 8 v jednom tahu).
- Generování nových dlaždic:
  - Po každém platném tahu se na náhodném prázdném místě na hrací ploše objeví nová dlaždice s hodnotou 2 nebo 4.<br><br><br>
- Neúspěšný konec hry:
  - Hra končí, když není možné provést žádný tah, což znamená, že žádné dvě vedle sebe ležící dlaždice nemají stejné číslo a neexistuje žádné prázdné místo na hrací ploše.
- Výhra:
  - Hráč vyhrává, když se na hrací ploše objeví dlaždice s hodnotou, kterou si hráč zvolil před začátkem hry. Výchozí hodnota je 2048.
  - Čím menší počet tahů hráč potřebuje k dosažení výherní hodnoty (čím menší nahraje skóre), tím lepší je jeho umístění v žebříčku nejlepších hráčů.

### Ovládání hry

Hra je ovládána pomocí gest na dotykové obrazovce. Hráč může posouvat dlaždice ve čtyřech směrech: nahoru, dolů, doleva a doprava. Hra je optimalizována pro ovládání na mobilních zařízeních s dotykovou obrazovkou. Ostatní interakce je řízena pomocí tlačítek na obrazovce, dialogových oken a základních navigačních prvků systému Android.

## 3. Architektura systému

Aplikace Simple2048Clone se snaží držet architektury MVVM (Model-View-ViewModel), která je ideální pro vývoj aplikací na platformě Android, jelikož podporuje oddělení logiky uživatelského rozhraní od byznys logiky a usnadňuje testování. Většina aplikace byla navržena pomocí [Jetpack Compose](https://developer.android.com/develop/ui/compose), což je moderní nástroj pro deklarativní vytváření uživatelského rozhraní na platformě Android. V duchu Jetpack Compose je aplikace navržena tak, aby byla co nejjednodušší a nejčitelnější. Proto si aplikace vystačí s pouze jednou aktivitou, kdy všechny pohledy jsou vytvářeny pomocí Compose objektů a zobrazovány na základě stavu aplikace. Pro aplikaci tak malého rozsahu je toto řešení dostačující. Díky tomu si aplikace zachovává poslední pohled a stav hry i po změně orientace obrazovky, či minimalizaci aplikace. Při ukončení aplikace se stav hry neukládá a aplikace vždy spustí hlavní menu. Všechna uživatelská nastavení a skóre jsou ukládány do lokální databáze Room Database, která je součástí Android Jetpack, takže je zajištěno, že data jsou trvale uložena i po ukončení aplikace.

### Hlavní komponenty architektury

#### Model

V této vrstvě jsou definovány datové struktury a třídy, které představují herní logiku a stav. Model zahrnuje třídy pro logickou reprezentaci herní desky, dlaždic a herního stavu. Dále obsahuje logiku pro manipulaci s dlaždicemi a kontrolu pravidel hry.

#### View

Uživatelské rozhraní aplikace, které je vytvořeno pomocí [Android Jetpack Compose](https://developer.android.com/develop/ui/compose) a [Material3](https://m3.material.io/develop/android/jetpack-compose). Uživatelské rozhraní zobrazuje hlavní menu, nastavení, žebříček nejlepších hráčů, herní mřížku, skóre a další vizuální prvky.

#### ViewModel

Vrstva, která slouží jako most mezi Modelem a View. ViewModel obsahuje veškerou byznys logiku potřebnou pro UI a zajišťuje, že stav UI je konzistentní i přes změny konfigurace, jako jsou otáčení obrazovky. ViewModel také zpracovává uživatelské vstupy a aktualizuje Model.

### Technologie a knihovny

- [Kotlin](https://kotlinlang.org/)
  - Jazyk Kotlin je použit pro celou aplikaci díky své moderní syntaxi a podpoře pro Android.
- [Android Jetpack Compose](https://developer.android.com/develop/ui/compose)
  - Pro vytváření a správu uživatelského rozhraní.
- [Room Database](https://developer.android.com/jetpack/androidx/releases/room)
  - Pro ukládání informací o skórech a nastaveních hry.
- [Flow State](https://developer.android.com/codelabs/basic-android-kotlin-compose-viewmodel-and-state)
  - Správa stavů různých prvků hry pro reaktivní aktualizace UI v reakci na změny dat.

### Komunikace mezi komponentami

- Data Binding
  - Mezi View a ViewModel se používá data binding pro synchronizaci dat.
- Event Handling
  - Uživatelské vstupy z View jsou odesílány do ViewModelu, který je zpracovává a aktualizuje Model.
- Observers
  - View sleduje (observes) LiveData objekty ve ViewModelu, což umožňuje reagovat na změny v datech bez nutnosti manuálního obnovování UI.

Tato architektura poskytuje robustní základ pro aplikaci, zjednodušuje správu stavů a zlepšuje testovatelnost jednotlivých komponent.

### Požadavky

#### Hardwarové požadavky

- Zařízení
  - Mobilní telefon nebo tablet s dotykovou obrazovkou.
- Vibrační motor
  - Zařízení by mělo mít vibrační motor pro funkci vibrací při herních akcích.

#### Softwarové požadavky

- Operační systém
  - Android OS verze 8.0 (Oreo) nebo novější.
- Minimální verze SDK
  - Android SDK verze 26.
- Cílová verze SDK
  - Android SDK verze 34.
- Podpora Kotlinu
  - Kotlin JVM target 1.8.<br><br><br>

#### Knihovny

- [Jetpack Compose](https://developer.android.com/develop/ui/compose)
  - Pro deklarativní UI, vyžaduje Kotlin compiler extension version 1.5.1.
- [Room Database](https://developer.android.com/jetpack/androidx/releases/room)
  - Pro ukládání dat, verze 2.6.1, včetně podpory pro Kotlin Coroutines.
- [AndroidX Library](https://developer.android.com/jetpack/androidx/releases/lifecycle)
  - Užívání AndroidX knihoven pro modernější a stabilnější komponenty UI a lifecycle management.
- [Material Design 3](https://m3.material.io/develop/android/jetpack-compose)
  - Použití komponent Material Design pro moderní vzhled a funkčnost.

#### Android oprávnění

- Povolení
  - Aplikace vyžaduje povolení pro vibrace (android.permission.VIBRATE).

## 4. Návod na zprovoznění

Stačí do zařízení přenést spustitelný soubor `simple2048clone.apk` a nainstalovat pomocí standardního postupu pro instalaci aplikací na systému Android z neznámých zdrojů (pravděpodobně bude potřeba zapnut vývojářský režim a povolit instalaci z externích zdrojů či podobně). Aplikace je připravena k použití a nemá žádné další požadavky na konfiguraci.

## 5. Struktura projektu

Projekt je organizován do několika balíčků:
> Nyní se jako kořenová složka uvažuje `/app/src/main/java/cz/zcu/mvlach/simple2048clone`.

- *ui*
  - Obsahuje všechny komponenty a pohledy uživatelského rozhraní.
  - V duchu Jetpack Compose jsou zde definovány styly a barvy, které se používají v aplikaci.
- *state*
  - Definice stavů a správa stavů aplikace pro jednotlivé pohledy a logické části aplikace.
- *viewmodel*
  - Definice ViewModelu pro celou hru.
- *game/logic*
  - Herní logika a definice datových tříd pro hru.
  - Moduly z tohoto balíčku představují celou logiku hry a manipulaci s dlaždicemi. Je možné je použít i mimo aplikaci pro testování herní logiky pomocí interakce z příkazové řádky.
- *db*
  - Třídy pro práci s databází, včetně DAO (Data Access Object) a entit.
- *util*
  - Pomocné třídy a funkce (managers pro spouštění zvuků a vibrací)
- *constants*
  - Konstanty pro aplikaci (konfigurace, ...)<br><br>

> Nyní se jako kořenová složka uvažuje `/app/src/main/

Datové zdroje pro aplikaci jsou uloženy v adresáři *res*. Nachází se zde soubory s obrázky, ikonami, zvukovými efekty a dalšími zdroji pro aplikaci (např. XML soubory pro definice řetězců)

Veškerý kód je dokumentován pomocí komentářů v anglickém jazyce. Komentáře jsou psány v souladu s [KDoc](https://kotlinlang.org/docs/kotlin-doc.html) standardem pro Kotlin.

## 6. Pohledy uživatelského rozhraní

Všechny pohledy uživatelského rozhraní jsou vytvořeny pomocí Jetpack Compose a Material Design 3. Aplikace je optimalizována pro mobilní zařízení s dotykovou obrazovkou a podporuje orientaci obrazovky na výšku i na šířku. Pohledy jsou jednoduché, minimalistické a intuitivní, což zajišťuje pohodlné ovládání a snadnou orientaci pro uživatele. Všechny kritické akce jsou doprovázeny dialogovými okny, kde je uživatel informován o důležitých událostech a může potvrdit nebo zrušit akci. Mezi pohledy lze přepínat pomocí tlačítek na obrazovce nebo pomocí navigačních prvků systému Android. Aplikaci lze minimalizovat z hlavního menu.

### Hlavní menu

Hlavní menu je prvním uživatelským rozhraním, které uživatelé uvidí po spuštění aplikace. Obsahuje následující možnosti:

- New Game
  - Zahájí novou hru.
- Settings
  - Umožňuje uživatelům upravit nastavení hry, jako je zvuk, vibrace a dosažitelné skóre.
- Leaderboards
  - Zobrazí žebříček nejlepších hráčů s nastaveným požadovaným skóre (výchozí hodnota je 2048).
  - Skóre jsou seřazena vzestupně.

<img src="img/main_menu_phone.png" alt="Hlavní menu" width="300"/>

<img src="img/main_menu_phone_landscape.png" alt="Hlavní menu na šířku" height="300"/><br><br><br><br>

### Herní obrazovka

Herní obrazovka je hlavní plochou, kde se odehrává hra. Zobrazuje:

- Herní mřížku 4x4
  - Kde se nacházejí všechny herní dlaždice.
- Skóre
  - Aktuální skóre hráče je zobrazeno na horní části obrazovky.
- Nejlepší skóre
  - Nejnižší dosažené skóre z minulých her je zobrazeno vedle aktuálního skóre.

Interakce na této obrazovce zahrnují posouvání dlaždic pomocí gest na dotykové obrazovce, možnost ukončení hry pomocí navigačního tlačítka zpět a možnost zresetování hry pomocí tlačítka na obrazovce. Tyto akce jsou doprovázeny dialogovými okny. Herní interakce je doprovázena zvukovými efekty a vibracemi. Obrazovka se škáluje podle velikosti obrazovky zařízení a podle orientace obrazovky.

<img src="img/game_session.png" alt="Herní obrazovka na výšku" width="300"/> 

<img src="img/game_session_landscape.png" alt="Herní obrazovka na šířku" height="300"/>

<img src="img/game_session_leave_prompt.png" alt="Dialogové okno pro ukončení hry" width="300"/>

Škálování pro tabletová zařízení:

<img src="img/game_session_tablet_landscape.png" alt="Herní obrazovka na tabletu" height="300"/><br><br>

### Obrazovka výhry

Obrazovka výhry se zobrazí, když hráč dosáhne požadovaného skóre. Obsahuje:

- Skóre
- Input pro zadání jména hráče
- Tlačítko pro potvrzení skóre

<img src="img/game_win.png" alt="Obrazovka výhry" width="300"/>

### Obrazovka nastavení

Na obrazovce nastavení mohou uživatelé:

- Zapnout/Vypnout zvuky
  - Přepínač pro zapnutí nebo vypnutí zvukových efektů.
- Vybrat obtížnost
  - Umožňuje uživatelům vybrat požadované skóre pro výhru (výchozí hodnota je 2048).
- Resetovat skóre
  - Tlačítko pro smazání všech dosažených skóre z databáze.

<img src="img/settings_phone.png" alt="Obrazovka nastavení" width="300"/>

<img src="img/settings_prompt.png" alt="Dialogové okno pro resetování skóre" width="300"/>

## Obrazovka Žebříčku nejlepších hráčů

Zobrazuje seznam skóre dosažených ve hře. Každý záznam obsahuje jméno hráče a skóre. Tato obrazovka podporuje motivaci hráčů k zlepšování svých výkonů. Seznamem lze posouvat nahoru a dolů dle potřeby.

<img src="img/leaderboards.png" alt="Obrazovka žebříčku nejlepších hráčů" width="300"/>

Pohled si umí poradit s prázdným seznamem nejlepších hráčů.

<img src="img/leaderboards_empty.png" alt="Obrazovka žebříčku nejlepších hráčů bez záznamů" width="300"/>

## 7. Testování

Aplikace byla testována pouze pomocí manuálních testů. Testování bylo zaměřeno na ověření funkčnosti hry a správného chování herní logiky. V rámci projektu proběhlo testování na 2 virtálních zařízeních:

- Mobilní telefon Pixel 3a
  - Android 14
  - API 34
- Tablet Pixel
  - Android 9
  - API 28

Aplikace byla také testována na fyzickém zařízení Sony Xperia 5 II.

Na všech zařízeních byla aplikace spuštěna a hra byla hrána několikrát. Bylo ověřeno, že hra reaguje na uživatelské vstupy, že herní logika funguje správně a že aplikace správně zobrazuje všechny pohledy uživatelského rozhraní. Bylo také ověřeno, že aplikace správně reaguje na změny orientace obrazovky a že stav hry je zachován i po změně orientace obrazovky a přerušení aplikace (např. hovor, minimalizace). Při ukončení aplikace je stav hry ztracen a aplikace se vždy spustí s hlavním menu. Všechna skóre a uživatelská nastavení jsou ukládány do lokální databáze Room Database a jsou trvale uložena i po ukončení aplikace.

## 8. Algoritmické a implementační detaily

Vstupní bod aplikace je třída `MainActivity.kt`, která obsahuje hlavní logiku pro spuštění aplikace a navigaci mezi jednotlivými pohledy pomocí stavů. Na základě stavu aplikace se výkonná větev kódu *&bdquo;zanořuje&ldquo;* do odpovídajích pohledů kde se děje další logika. V modulu se nejdříve inicializují všechny potřebné zdroje (databáze, zvukový a vibrační manažer, ...) a následně se spouští hlavní pohled aplikace. Interakci s daty zajišťuje `GameViewModel`.

### Logika samotné hry

Herní logika je implementována v balíčku `game/logic`. Obsahuje modul `Game2048Session.kt` kde je implementována veškerá logika hry. Hra je reprezentována dvourozměrným polem integerů (kdy č9slo 0 reprezentuje prázdné pole). Algoritmus pro posuv a sloučení dlaždic funguje na jednoduchém principu procházení pole ve správném směru a postupném posouvání a sloučení dlaždic. Pro zjištění konce hry je simulován pohyb do všech směrů a pokud nedojde k aktualizaci pole, je herní stav nastaven na konec hry.

### Správa stavů

Správa stavů je řešena použitím Flow State, klíčových slov `remember` a používání databáze. Stavy jsou reprezentovány pomocí tříd a objektů, které obsahují veškeré informace o stavu aplikace. Stavy jsou reaktivní a reagují na změny dat. ViewModel obsahuje veškerou byznys logiku a správu stavů pro UI. Při aktualizaci stavů byla potřeba data upravovat na co nejvyšší úrovni (tedy většinou vytvářet upravené kopie dat a přiřazovat je referencím), aby docházelo k reaktivním změnám stavů, které ovlivňují UI.

### Ukládání dat

Data jsou ukládána do lokální databáze Room Database. Pro ukládání skóre a uživatelských nastavení byla vytvořena třída `AppDatabase.kt`, která používá definice entit a DAO, které se nacházejí ve stejném balíčku. Data jsou ukládána do databáze v reálném čase a jsou trvale uložena i po ukončení aplikace. Při spuštění aplikace jsou data načtena z databáze a zobrazena v UI.

### Zvukové efekty a vibrace

Zvukové efekty a vibrace jsou implementovány pomocí tříd `SoundManager.kt` a `VibrationManager.kt`. Zvukové efekty jsou spouštěny při různých herních akcích, jako je posunutí dlaždice, sloučení dlaždic a výhra. Vibrace jsou spouštěny při stejných akcích. Zvukové efekty a vibrace jsou volitelné a mohou být zapnuty nebo vypnuty v nastavení aplikace. Toto nastavení si manažer pamatuje a není potřeba ho kontrolovat v každé části aplikace. Informace o povolení zvukových efektů a vibrací jsou ukládány do lokální databáze a jsou trvale uloženy i po ukončení aplikace.

### Pohledy uživatelského rozhraní

Všechny pohledy uživatelského rozhraní jsou vytvořeny standardním postupem pomocí Jetpack Compose. Každý pohled se skládá z nativních Compose komponent a pokud je příliš složitý, je rozdělen do menších vlastních komponent využívajících nativních Compose komponent. Všechny pohledy shraňují svoje vlastní komponenty. Všechny pohledy se nacházejí v balíčku *ui/screens* a jsou rozděleny do samostatných souborů pro lepší organizaci a čitelnost kódu.

## 9. Závěr

Projekt Simple2048Clone byl úspěšně dokončen s cílem poskytnout uživatelům zábavnou a výzev plnou logickou hru, která je zároveň jednoduchá a přístupná pro všechny věkové kategorie. Vytvořením této aplikace byla dosažena hlubší porozumění moderním principům vývoje aplikací pro platformu Android s využitím Kotlinu a Jetpack Compose, což umožnilo efektivní práci s uživatelským rozhraním a daty. Výsledná aplikace plní všechny autorem stanovené cíle. Také poskytuje základ, na kterém lze stavět další rozšíření. Možnosti budoucího rozvoje zahrnují implementaci animací pro pohyby dlaždic, vylepšení uživatelského rozhraní a přidání dalších funkcí, jako je možnost sdílení skóre pomocí online propojení, atd. Pro aplikaci složitějšího charakteru by bylo vhodné zvážit použití knihoven, či jiného frameworku než Jetpack Compose, který je vhodnější pro jednodušší aplikace. Finální hra poskytuje uživateli standardní herní zážitek hry 2048, umožnuje uživateli na míru nastavit obtížnost (podle požadovaného skóre) a uchovává žebříček nejlepších hráčů, kterým poskytuje kompetetivního ducha soutěže. Aplikace zvládá správně reagovat na uživatelské vstupy, ukládat data do lokální databáze a zobrazovat správně požadované pohledy uživatelského rozhraní.
