# Lottie Android – demo

Demo aplikacija (Kotlin, Jetpack Compose), ki prikazuje uporabo knjižnice
[**Lottie for Android**](https://github.com/airbnb/lottie-android) za izris vektorskih animacij,
izvoženih iz Adobe After Effects (vtičnik Bodymovin) ali drugih orodij (LottieFiles, Figma ...) v JSON obliki.

| Osnove | Markerji | Barve | Napake |
|---|---|---|---|
| ![Osnove](docs/screenshots/osnove.png) | ![Markerji](docs/screenshots/markerji.png) | ![Barve](docs/screenshots/barve.png) | ![Napaka 404](docs/screenshots/napake-404.png) |

---

## 1. Utemeljitev izbire

Animacije so pomemben del sodobnega uporabniškega vmesnika (povratna informacija, nalaganje,
prazna stanja, uvajanje), vendar jih je ročno v kodi težko narediti, GIF in video pa sta velika
in nista ostra pri vseh ločljivostih. Lottie omogoča, da oblikovalec animacijo naredi v svojem orodju,
razvijalec pa jo kot majhno JSON datoteko predvaja nativno na Androidu (obstajajo tudi različice za
iOS, splet in React Native), ga programsko upravlja in spreminja med izvajanjem.

### Prednosti
- **Majhne datoteke** – animacija v tem projektu ima nekaj KB, enakovreden GIF bi imel več 100 KB.
- **Vektorska kakovost** – ostra pri vsaki gostoti zaslona, poljubno skaliranje.
- **Popoln programski nadzor** – predvajanje, pavza, hitrost, smer, ročni napredek, deli animacije (markerji).
- **Dinamične lastnosti** – barve, prosojnost, transformacije slojev se spreminjajo med izvajanjem (npr. temna tema).
- **Ločitev dela** – oblikovalec in razvijalec si izmenjata le JSON datoteko.
- **Nalaganje iz več virov** – `res/raw`, `assets`, URL, ZIP (s slikami), niz JSON.
- **Podpora za Compose in View sistem** (`LottieAnimation` / `LottieAnimationView`).
- **Večplatformnost** – ista datoteka deluje na Android, iOS in spletu.

### Slabosti
- **Niso podprti vsi After Effects učinki** (npr. nekateri izrazi, učinki, 3D sloji) – glej
  [seznam podprtih funkcij](https://airbnb.io/lottie/#/supported-features).
- **Obremenitev CPU** – kompleksne animacije z veliko sloji, maskami in mattami lahko povzročijo izgubo sličic na šibkejših napravah.
- **JSON se razčlenjuje ob zagonu** – velike datoteke vplivajo na čas prvega prikaza (rešitev: predpomnjenje, `.lottie`/ZIP).
- **Ni urejevalnika v Android Studiu** – za ustvarjanje animacij potrebuješ zunanje orodje.

## 2. Scenariji uporabe
1. **Indikator nalaganja** po meri (namesto `CircularProgressIndicator`).
2. **Potrditev uspeha / napake** po akciji (plačilo, oddaja obrazca) – zavihek *Markerji*.
3. **Animirane ikone in gumbi** (všeček, priljubljeno, preklop sonce/luna).
4. **Uvajanje (onboarding)**, kjer je napredek animacije vezan na drsenje strani (ročni `progress`).
5. **Prazna stanja** (prazen seznam, ni rezultatov iskanja, ni povezave).
6. **Uvodni zaslon (splash)** z animiranim logotipom.
7. **Pull-to-refresh** animacija, vezana na razdaljo potega.
8. **Igrifikacija** – nagrade, značke, konfeti ob dosežku.
9. **Vremenske ali statusne ikone**, ki jim barve prilagodimo temi (dinamične lastnosti).
10. **Oddaljeno posodabljanje animacij** (npr. sezonske) brez nove verzije aplikacije – nalaganje z URL.

## 3. Demo aplikacija

### Zagon
1. Odpri projekt v Android Studiu (minSdk 24).
2. Zaženi konfiguracijo `app` na emulatorju ali napravi (za zavihek *Napake* je potreben internet).

Ali iz ukazne vrstice:
```
./gradlew installDebug
```

### Postopek: od animacije do aplikacije

```mermaid
flowchart TD
    A["Ideja za animacijo"] --> B{"Od kod animacija?"}
    B -->|"lastna"| C["After Effects + Bodymovin"]
    B -->|"že narejena"| D["LottieFiles (preveri licenco)"]
    B -->|"preprosta"| E["Ročno napisan JSON (ta demo)"]
    C --> F["Datoteka .json"]
    D --> F
    E --> F
    F --> G["Kopiraj v app/src/main/res/raw"]
    G --> H["Dodaj odvisnost v Gradle"]
    H --> I{"Vrsta vmesnika?"}
    I -->|"Compose"| J["LottieAnimation"]
    I -->|"XML"| K["LottieAnimationView"]
    J --> L["Obravnavaj napake in preizkusi"]
    K --> L
```

1. **Pripravi animacijo.** Izvozi jo iz After Effects z vtičnikom Bodymovin, prenesi z LottieFiles ali jo
   napiši ročno. Pri prenesenih animacijah preveri licenco.
2. **Dodaj datoteko v projekt.** Kopiraj jo v `app/src/main/res/raw/`. Ime naj vsebuje samo male črke,
   številke in podčrtaje, npr. `loader.json`. V kodi je nato dostopna kot `R.raw.loader`.
3. **Dodaj knjižnico** v Gradle in sinhroniziraj projekt (glej *Namestitev knjižnice*).
4. **Za nalaganje z URL-ja** dodaj v `AndroidManifest.xml` dovoljenje `android.permission.INTERNET`.
5. **Prikaži animacijo** z `LottieAnimation` (Compose) ali `LottieAnimationView` (XML).
6. **Nastavi predvajanje:** zanka, hitrost, marker ali dinamične barve.
7. **Obravnavaj napake** in preizkusi na napravi, da se vsi učinki pravilno izrišejo.

#### Kaj se zgodi v aplikaciji (Compose)

```mermaid
flowchart LR
    S["Vir: raw, asset ali URL"] --> P["Branje in razčlenjevanje v ozadju"]
    P -->|"uspeh"| C["LottieComposition"]
    P -->|"napaka"| R{"onRetry?"}
    R -->|"da"| P
    R -->|"ne"| X["result.error: rezervna vsebina"]
    C --> N["Napredek od 0 do 1"]
    N --> K["Izračun vmesnih vrednosti"]
    K --> V["Izris na Canvas"]
    V -->|"naslednja sličica"| N
```

### Namestitev knjižnice
`gradle/libs.versions.toml`:
```toml
[versions]
lottie = "6.7.1"
[libraries]
lottie-compose = { group = "com.airbnb.android", name = "lottie-compose", version.ref = "lottie" }
```
`app/build.gradle.kts`:
```kotlin
implementation(libs.lottie.compose)
```

### Osnovna uporaba
```kotlin
val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.loader))
val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)
LottieAnimation(composition, { progress }, Modifier.size(220.dp))
```

### Zavihki
| Zavihek | Kaj prikazuje | Datoteka |
|---|---|---|
| **Osnove** | nalaganje iz `res/raw`, neskončna zanka, pavza, hitrost, ročni napredek z drsnikom, podatki o kompoziciji | [BasicsScreen.kt](app/src/main/java/com/example/lottiedemo/screens/BasicsScreen.kt) |
| **Markerji** | `rememberLottieAnimatable`, predvajanje ob kliku, `LottieClipSpec.Marker` / `Frame` / `Progress`, vzvratno, počasi | [MarkersScreen.kt](app/src/main/java/com/example/lottiedemo/screens/MarkersScreen.kt) |
| **Barve** | dinamične lastnosti (`STROKE_COLOR`, `COLOR`, `TRANSFORM_OPACITY`) prek `KeyPath` | [DynamicPropertiesScreen.kt](app/src/main/java/com/example/lottiedemo/screens/DynamicPropertiesScreen.kt) |
| **Napake** | nalaganje z URL, stanje nalaganja, ponovni poskusi (`onRetry`), prikaz izjem | [ErrorsScreen.kt](app/src/main/java/com/example/lottiedemo/screens/ErrorsScreen.kt) |

Animaciji [`loader.json`](app/src/main/res/raw/loader.json) in [`success.json`](app/src/main/res/raw/success.json)
sta napisani ročno za ta projekt (sloja `Obroc`/`Pika` in `Krog`/`Kljukica`, markerja `pojav` in `kljukica`),
zato je lepo vidno, kako je zgrajen Lottie JSON. Animacija srca na zavihku *Napake* se naloži z URL-ja iz
uradnega repozitorija lottie-android.

### Primer Lottie JSON datoteke
Poenostavljen primer iz [`loader.json`](app/src/main/res/raw/loader.json): oranžna pika, ki se v dveh sekundah
poveča s 60 % na 100 % in nazaj.

```json
{
  "v": "5.7.4", "fr": 60, "ip": 0, "op": 120, "w": 200, "h": 200,
  "nm": "pika", "ddd": 0, "assets": [],
  "layers": [
    {
      "ddd": 0, "ind": 1, "ty": 4, "nm": "Pika", "sr": 1, "ao": 0,
      "ks": {
        "o": { "a": 0, "k": 100 },
        "r": { "a": 0, "k": 0 },
        "p": { "a": 0, "k": [100, 100, 0] },
        "a": { "a": 0, "k": [0, 0, 0] },
        "s": { "a": 1, "k": [
          { "t": 0,   "s": [60, 60, 100],   "i": { "x": [0.5, 0.5, 0.5], "y": [1, 1, 1] }, "o": { "x": [0.5, 0.5, 0.5], "y": [0, 0, 0] } },
          { "t": 60,  "s": [100, 100, 100], "i": { "x": [0.5, 0.5, 0.5], "y": [1, 1, 1] }, "o": { "x": [0.5, 0.5, 0.5], "y": [0, 0, 0] } },
          { "t": 120, "s": [60, 60, 100] }
        ] }
      },
      "shapes": [
        { "ty": "gr", "nm": "Skupina", "it": [
          { "ty": "el", "nm": "Elipsa", "d": 1, "s": { "a": 0, "k": [50, 50] }, "p": { "a": 0, "k": [0, 0] } },
          { "ty": "fl", "nm": "Polnilo", "c": { "a": 0, "k": [1, 0.42, 0.21, 1] }, "o": { "a": 0, "k": 100 }, "r": 1 },
          { "ty": "tr", "p": { "a": 0, "k": [0, 0] }, "a": { "a": 0, "k": [0, 0] }, "s": { "a": 0, "k": [100, 100] }, "r": { "a": 0, "k": 0 }, "o": { "a": 0, "k": 100 }, "sk": { "a": 0, "k": 0 }, "sa": { "a": 0, "k": 0 } }
        ] }
      ],
      "ip": 0, "op": 120, "st": 0, "bm": 0
    }
  ],
  "markers": [ { "tm": 0, "cm": "povecaj", "dr": 60 } ]
}
```

| Polje | Pomen |
|---|---|
| `fr`, `ip`, `op` | sličice na sekundo, začetna in končna sličica (120 / 60 = 2 s) |
| `w`, `h` | velikost platna |
| `layers` | sloji; prvi v seznamu je na vrhu |
| `ty: 4` | vrsta sloja: vektorske oblike |
| `nm` | ime sloja, ki ga uporabimo v `KeyPath("Pika", "**")` |
| `ks` | transformacija sloja: `o` prosojnost, `r` rotacija, `p` položaj, `a` sidrišče, `s` velikost v % |
| `a: 0` / `a: 1` (znotraj lastnosti) | stalna vrednost / animirana vrednost s ključnimi sličicami v `k` |
| `t`, `s` (v ključni sličici) | številka sličice in vrednost na njej |
| `i`, `o` (v ključni sličici) | krivulja prehoda (easing) |
| `shapes` | oblike: `gr` skupina, `el` elipsa, `fl` polnilo, `tr` transformacija skupine; v demu še `st` črta, `sh` pot, `tm` obrezovanje poti |
| `c` | barva RGBA z vrednostmi od 0 do 1 |
| `markers` | poimenovani odseki: `tm` začetek, `cm` ime, `dr` trajanje v sličicah |

Takšne datoteke se običajno ne pišejo ročno, ampak se izvozijo iz orodja za animiranje.

### XML različica (klasični View sistem)
Gumb **»XML različica«** v zgornji vrstici odpre [XmlDemoActivity](app/src/main/java/com/example/lottiedemo/XmlDemoActivity.kt)
z layoutom [activity_xml_demo.xml](app/src/main/res/layout/activity_xml_demo.xml). Prikazuje iste funkcije
z `LottieAnimationView`, kar je uporabno za aplikacije, ki ne uporabljajo Compose.

Odvisnost: `implementation("com.airbnb.android:lottie:6.7.1")`

```xml
<com.airbnb.lottie.LottieAnimationView
    android:id="@+id/loader"
    android:layout_width="160dp"
    android:layout_height="160dp"
    app:lottie_rawRes="@raw/loader"
    app:lottie_autoPlay="true"
    app:lottie_loop="true" />
```

```kotlin
binding.loader.pauseAnimation()                 // / resumeAnimation()
binding.loader.speed = 2f
binding.success.setMinAndMaxFrame("kljukica")   // predvajaj le marker
binding.success.playAnimation()
binding.loader.addValueCallback(                // dinamična barva
    KeyPath("Obroc", "**"), LottieProperty.STROKE_COLOR, LottieValueCallback(Color.RED))
binding.remote.setFailureListener { e -> /* prikaži napako */ }
binding.remote.setAnimationFromUrl(url)
```

> **Pomembno:** brez `setFailureListener` `LottieAnimationView` ob pokvarjeni datoteki vrže
> `IllegalStateException` in **aplikacija se sesuje**. Z listenerjem napako ujamemo, prikažemo opis,
> namesto animacije pa rezervno sliko (`app:lottie_fallbackRes`).

<img src="docs/screenshots/xml.png" alt="XML različica" width="250">

### Kaj lahko z animacijami počnemo in nastavimo
Imena v tabelah veljajo za `LottieAnimationView` (XML/View). V Compose iste stvari večinoma nastavimo s parametri
funkcij `rememberLottieComposition`, `animateLottieCompositionAsState` in `LottieAnimation`.

#### Kaj lahko počnemo
| Dejanje | Kako |
|---|---|
| **Naložimo** iz različnih virov | `setAnimation(R.raw.x)`, `setAnimation("x.json")` iz `assets`, `setAnimationFromUrl(url)`, `setAnimationFromJson(json, key)` |
| **Predvajamo, ustavimo, nadaljujemo** | `playAnimation()`, `pauseAnimation()`, `resumeAnimation()`, `cancelAnimation()` |
| **Obrnemo smer** | `reverseAnimationSpeed()` ali negativna hitrost |
| **Ročno premikamo** (drsnik, gesta, scroll) | `progress = 0.5f` ali `frame = 30` |
| **Predvajamo samo del** | `setMinAndMaxFrame(0, 38)`, `setMinAndMaxProgress(0f, 0.5f)`, `setMinAndMaxFrame("kljukica")` za marker |
| **Spreminjamo videz med izvajanjem** | `addValueCallback(KeyPath(...), LottieProperty.COLOR, ...)` |
| **Zamenjamo besedilo, sliko ali pisavo** | `setTextDelegate(...)`, `updateBitmap(id, bitmap)`, `setFontMap(...)` |
| **Se odzovemo na potek** (npr. po koncu odpremo nov zaslon) | `addAnimatorListener(...)`, `addAnimatorUpdateListener { ... }` |
| **Ujamemo napako** | `setFailureListener { ... }`, `setFallbackResource(R.drawable.x)` |
| **Preberemo podatke** | `duration`, `maxFrame`, `composition`, `resolveKeyPath(KeyPath("**"))` za seznam slojev |

#### Kaj lahko nastavimo predvajanju
| Nastavitev | Atribut v XML | V kodi |
|---|---|---|
| Samodejni začetek | `app:lottie_autoPlay="true"` | `playAnimation()` |
| Neskončna zanka | `app:lottie_loop="true"` | `repeatCount = LottieDrawable.INFINITE` |
| Število ponovitev | `app:lottie_repeatCount="3"` | `repeatCount = 3` |
| Način ponavljanja (od začetka ali naprej in nazaj) | `app:lottie_repeatMode="reverse"` | `repeatMode = LottieDrawable.REVERSE` |
| Hitrost | `app:lottie_speed="2"` | `speed = 2f` |
| Začetni napredek (0–1) | `app:lottie_progress="0.5"` | `progress = 0.5f` |
| Način izrisa | `app:lottie_renderMode="hardware"` | `renderMode = RenderMode.HARDWARE` |
| Rezervna slika ob napaki | `app:lottie_fallbackRes="@drawable/x"` | `setFallbackResource(R.drawable.x)` |

Velikost in prileganje nastavimo kot pri vsaki sliki: `layout_width`, `layout_height` in `scaleType`.

#### Kaj lahko spremenimo v sami animaciji
S `KeyPath` izberemo sloj, z `LottieProperty` pa lastnost. Datoteke JSON pri tem ne spreminjamo.

| Skupina | Lastnosti (`LottieProperty`) |
|---|---|
| **Barve** | `COLOR` (polnilo), `STROKE_COLOR` (črta), `GRADIENT_COLOR`, `COLOR_FILTER` |
| **Prosojnost** | `OPACITY` (polnilo ali črta), `TRANSFORM_OPACITY` (cel sloj) |
| **Položaj in oblika sloja** | `TRANSFORM_POSITION`, `TRANSFORM_SCALE`, `TRANSFORM_ROTATION`, `TRANSFORM_ANCHOR_POINT` |
| **Liki** | `STROKE_WIDTH`, `ELLIPSE_SIZE`, `RECTANGLE_SIZE`, `CORNER_RADIUS` |
| **Besedilo** | `TEXT`, `TEXT_SIZE`, `TEXT_TRACKING`, `TYPEFACE` |
| **Učinki** | `BLUR_RADIUS`, `DROP_SHADOW_COLOR`, `DROP_SHADOW_RADIUS`, `DROP_SHADOW_DISTANCE` |
| **Slike in čas** | `IMAGE`, `TIME_REMAP` |

Primer, ki združi več nastavitev:

```kotlin
binding.loader.apply {
    setAnimation(R.raw.loader)
    speed = 1.5f
    repeatCount = LottieDrawable.INFINITE
    repeatMode = LottieDrawable.REVERSE

    // obroč zelen, pika napol prosojna
    addValueCallback(KeyPath("Obroc", "**"), LottieProperty.STROKE_COLOR) { Color.GREEN }
    addValueCallback(KeyPath("Pika"), LottieProperty.TRANSFORM_OPACITY) { 50 }

    playAnimation()
}
```

Česa Lottie ne omogoča: novih slojev ali ključnih sličic v kodi ne dodajamo. Za to spremenimo datoteko JSON
v orodju, v katerem je nastala.

### Kako deluje: niti ali korutine?
**Oboje.** Jedro knjižnice (`lottie`) uporablja navadne **niti** in ne potrebuje korutin. Različica za Compose
(`lottie-compose`) uporablja isto jedro, nalaganje in predvajanje pa ovije v **korutine**.

| Korak | View (`lottie`) | Compose (`lottie-compose`) |
|---|---|---|
| **Branje in razčlenjevanje JSON** | nit v ozadju: `LottieTask` na `Executors.newCachedThreadPool` | ista nit v ozadju; korutina v `LaunchedEffect` samo počaka na rezultat |
| **Slike in pisave iz `assets`** | naložijo se ob izrisu | korutina z `Dispatchers.IO` |
| **Vrnitev rezultata** | `Handler` na glavno nit, nato listener | korutina se nadaljuje, `composition` dobi vrednost |
| **Štetje sličic** | `Choreographer` na glavni niti | funkcija `suspend animate()` čaka na sličico z `withFrameNanos` |
| **Izračun vrednosti in izris** | glavna nit | glavna nit |

```mermaid
sequenceDiagram
    participant G as Glavna nit
    participant O as Nit v ozadju (lottie-1-thread-1)
    G->>O: naloži animacijo
    O->>O: preberi in razčleni JSON
    O-->>G: LottieComposition ali napaka
    loop vsaka sličica
        G->>G: izračunaj napredek
        G->>G: izriši na Canvas
    end
```

**Kaj to pomeni v praksi**
- Nalaganje velike datoteke ali URL-ja **ne zamrzne vmesnika**, animacija se samo prikaže malo pozneje.
- Predvajanje **ne teče v ozadju**. Če glavno nit blokiramo (npr. z omrežnim klicem), se ustavi tudi animacija.
- Koda v `addValueCallback` se privzeto izvaja na glavni niti med predvajanjem, zato mora biti kratka.
- V Compose se korutina prekliče sama, ko animacija izgine z zaslona. `animate()` je `suspend`, zato lahko
  korake pišemo zaporedno:

```kotlin
scope.launch {
    animatable.animate(composition, clipSpec = LottieClipSpec.Marker("pojav"))
    animatable.animate(composition, clipSpec = LottieClipSpec.Marker("kljukica")) // šele ko se prvi del konča
}
```

Del izračuna lahko prestavimo na nit v ozadju z `asyncUpdates = AsyncUpdates.ENABLED`. Možnost je
poskusna in privzeto izklopljena, izris pa tudi takrat ostane na glavni niti.

Preverjeno v izvorni kodi različice 6.7.1:
[LottieTask](https://github.com/airbnb/lottie-android/blob/v6.7.1/lottie/src/main/java/com/airbnb/lottie/LottieTask.java),
[LottieValueAnimator](https://github.com/airbnb/lottie-android/blob/v6.7.1/lottie/src/main/java/com/airbnb/lottie/utils/LottieValueAnimator.java),
[AsyncUpdates](https://github.com/airbnb/lottie-android/blob/v6.7.1/lottie/src/main/java/com/airbnb/lottie/AsyncUpdates.java),
[rememberLottieComposition](https://github.com/airbnb/lottie-android/blob/v6.7.1/lottie-compose/src/main/java/com/airbnb/lottie/compose/rememberLottieComposition.kt),
[LottieAnimatable](https://github.com/airbnb/lottie-android/blob/v6.7.1/lottie-compose/src/main/java/com/airbnb/lottie/compose/LottieAnimatable.kt).

### Izjeme
Lottie ob napaki **ne sesuje aplikacije** – izjema je na voljo v `LottieCompositionResult.error`,
animacija pa ostane prazna. Aplikacija zato prikaže rezervno vsebino in opis napake:

| Primer | Izjema |
|---|---|
| URL vrne 404 | `IllegalArgumentException: Unable to fetch ... Failed with 404` |
| URL vrne HTML namesto JSON | `JsonEncodingException: Use JsonReader.setLenient(true) ...` |
| Pokvarjen lokalni JSON ([broken.json](app/src/main/res/raw/broken.json)) | `EOFException: End of input` |
| Neobstoječa datoteka v `assets` | `FileNotFoundException: ne_obstaja.json` |
| Ni internetne povezave / neveljaven URL (vpiši v polje) | pričakovano `UnknownHostException` / `MalformedURLException` |

```kotlin
val result = rememberLottieComposition(
    LottieCompositionSpec.Url(url),
    onRetry = { failCount, _ -> failCount <= 2 }, // največ 2 ponovna poskusa
)
when {
    result.isLoading -> CircularProgressIndicator()
    result.isFailure -> ErrorCard(result.error!!)
    else -> LottieAnimation(result.value, { progress })
}
```

<img src="docs/screenshots/napake-json.png" alt="Napaka pri pokvarjenem JSON" width="250">

## 4. Uporaba v lastnem projektu

Knjižnico sem uporabil v skupinskem projektu **Kiberkmet** (digitalni dvojček za kmetijstvo), v Android
aplikaciji v mapi [`pora`](https://github.com/nikitalytv1/kiberkmet/tree/develop/pora).
Na pozdravnem zaslonu ob zagonu iz zemlje zraste rastlina, nato animacija obmiruje.

| 1. Kalček | 2. Rast listov | 3. Končano |
|:---:|:---:|:---:|
| <img src="docs/screenshots/kiberkmet-1-kalcek.png" alt="Iz zemlje požene steblo" width="220"> | <img src="docs/screenshots/kiberkmet-2-rast.png" alt="Odpirajo se listi" width="220"> | <img src="docs/screenshots/kiberkmet-3-koncano.png" alt="Zrasla rastlina" width="220"> |

### Kako je narejeno
Projekt uporablja klasični View sistem z ViewBinding, zato je dodana knjižnica `lottie` in ne `lottie-compose`:

```kotlin
// app/build.gradle.kts
android {
    buildFeatures { viewBinding = true }
}
dependencies {
    implementation("com.airbnb.android:lottie:6.7.1")
}
```

Animacija je v `res/raw/anim_plant.json` (300 × 300, 100 sličic pri 60 fps, približno 1,7 s, 25 KB).
V layoutu `activity_main.xml` jo prikazuje `LottieAnimationView`:

```xml
<com.airbnb.lottie.LottieAnimationView
    android:id="@+id/plantAnimation"
    android:layout_width="280dp"
    android:layout_height="280dp"
    android:importantForAccessibility="no"
    app:lottie_rawRes="@raw/anim_plant" />
```

Predvajanje sprožimo v `MainActivity.kt` prek bindinga:

```kotlin
binding = ActivityMainBinding.inflate(layoutInflater)
setContentView(binding.root)

if (savedInstanceState == null) {
    binding.plantAnimation.playAnimation()
}
```

- Brez `lottie_loop` se animacija predvaja **enkrat** in ostane na zadnji sličici.
- Pogoj `savedInstanceState == null` prepreči, da bi se rast ob vrtenju zaslona začela znova;
  napredek obnovi `LottieAnimationView` sam.

### Iz česa je animacija

| Sloj | Kaj se animira |
|---|---|
| `Ozadje`, `Zemlja` | velikost (`s`) od 0 do 100 % z rahlim odskokom |
| `Steblo` | obreži poti (`tm`), zato se steblo »izriše« od tal navzgor |
| štirje sloji `List ...` | velikost (`s`) z zamikom; vezani so na steblo (`parent`) |

### Zakaj Lottie v tem projektu
- Rast z zamiki in odskoki bi v kodi zahtevala več usklajenih animatorjev, tu pa je v eni datoteki.
- Animacijo lahko zamenjamo z drugo datoteko JSON brez spremembe kode.
- Vektorski izris je oster na vseh velikostih zaslona.
