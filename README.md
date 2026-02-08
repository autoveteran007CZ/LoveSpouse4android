# 🎮 LoveSpouse4Android - MuSE Vibrator Controller

Android aplikace pro ovládání Love Spouse/MuSE vibrátorů přes Bluetooth Low Energy (BLE) advertising.

## 📱 Funkce

- ✅ **Všechny základní módy** (0-9) z originálního ESP32 kódu
- ✅ **Samostatné ovládání kanálů** (Kanál 1 a Kanál 2)
- ✅ **BPM režim** s logaritmickými slidery pro přesné nastavení
- ✅ **Emergency STOP** tlačítko
- ✅ **BLE Advertising** - žádné párování, okamžité ovládání

## 🚀 Jak nahrát na GitHub a získat APK

### Krok 1: Nahraj soubory na GitHub

1. **Otevři svůj repozitář** na GitHubu: `https://github.com/autoveteran007CZ/LoveSpouse4android`

2. **Klikni na "Add file" → "Upload files"**

3. **Přetáhni VŠECHNY soubory** z tohoto projektu:
   ```
   ├── .github/
   │   └── workflows/
   │       └── android-build.yml
   ├── app/
   │   ├── build.gradle.kts
   │   └── src/
   │       └── main/
   │           ├── AndroidManifest.xml
   │           ├── java/com/github/autoveteran007cz/lovespouse4android/
   │           │   ├── MainActivity.kt
   │           │   └── BleAdvertiser.kt
   │           └── res/
   │               ├── layout/
   │               │   └── activity_main.xml
   │               └── values/
   │                   ├── strings.xml
   │                   └── colors.xml
   ├── gradle/
   │   └── wrapper/
   │       ├── gradle-wrapper.jar
   │       └── gradle-wrapper.properties
   ├── .gitignore
   ├── build.gradle.kts
   ├── settings.gradle.kts
   ├── gradlew
   ├── gradlew.bat
   └── README.md
   ```

4. **Commit changes** - napiš commit message (např. "Initial commit")

5. **Počkej 5-10 minut** - GitHub Actions automaticky zkompiluje APK

### Krok 2: Stáhni APK

**Možnost A - Z Actions (nejrychlejší):**
1. Jdi na **"Actions"** tab v repozitáři
2. Klikni na nejnovější build (zelené zatržítko ✅)
3. Scrolluj dolů na **"Artifacts"**
4. Stáhni **"app-release"** ZIP soubor
5. Rozbal ZIP → najdeš tam APK soubor

**Možnost B - Z Releases:**
1. Jdi na **"Releases"** v pravém sloupci
2. Klikni na nejnovější release
3. Stáhni APK soubor ze sekce "Assets"

### Krok 3: Instaluj na telefon

1. **Přenes APK** na telefon (přes USB, email, nebo cloud)
2. **Otevři APK** v telefonu
3. **Povolit instalaci** z neznámých zdrojů (pokud se zeptá)
4. **Instaluj** aplikaci
5. **Hotovo!** 🎉

## 📖 Jak používat aplikaci

### První spuštění:

1. **Otevři aplikaci** "MuSE Controller"
2. **Povol Bluetooth oprávnění** (aplikace se zeptá automaticky)
3. **Změň název Bluetooth** zařízení:
   - Jdi do Nastavení → Bluetooth
   - Změň název na krátký (max 5 znaků, např. "dev")
   - ⚠️ **Důležité!** Dlouhý název způsobí selhání advertisingu

### Ovládání:

#### 1. Spuštění advertisingu:
- Ťukni **"Spustit ovládání"** (tlačítko nahoře)
- Aplikace začne vysílat BLE advertising pakety

#### 2. Základní módy:
- Vyber jeden z módů **Stop All** až **Mode 9**
- Vibrátor okamžitě reaguje

#### 3. Ovládání kanálů:
- **Kanál 1**: Ch1 Stop, Ch1 Speed 1-3
- **Kanál 2**: Ch2 Stop, Ch2 Speed 1-3
- Pro vibrátory se 2 motory

#### 4. BPM režim (pulzní režim):
- **Vyber mód** z roletky (který mód má být při ON fázi)
- **Nastav ON čas** (10-10000 ms) - jak dlouho vibrace běží
- **Nastav OFF čas** (10-60000 ms) - jak dlouho je pauza
- **Klikni "Start BPM"** - vibrátor začne pulzovat
- **Logaritmické slidery** - malé pohyby vlevo = jemné změny, vpravo = velké skoky

#### 5. Emergency Stop:
- Červené tlačítko **"STOP VŠE"** okamžitě zastaví všechny kanály

## ⚙️ Technické detaily

### BLE Advertising Protokol:
```
Company ID: 0xFFF0
Manufacturer Data Prefix: 0x6D, 0xB6, 0x43, 0xCE, 0x97, 0xFE, 0x42, 0x7C
Mode Data: 3 bajty specifické pro každý mód
Burst Count: 10× opakování při změně módu
```

### Požadavky:
- **Android 8.0+** (API 26+)
- **Bluetooth 5.0+**
- **Oprávnění**: Bluetooth, Location (pro Android 12+)

## 🐛 Řešení problémů

### Aplikace se nenainstaluje:
- Zkontroluj, že máš povolenou instalaci z neznámých zdrojů
- Zkus jiný file manager

### Vibrátor nereaguje:
1. **Zkontroluj název Bluetooth** - musí být krátký (max 5 znaků)
2. **Restartuj Bluetooth** na telefonu
3. **Zapni/vypni vibrátor** (reset)
4. **Zkontroluj vzdálenost** - maximálně 10 metrů

### GitHub Actions selhává:
- Zkontroluj, že jsi nahrál VŠECHNY soubory včetně .github/workflows/
- Počkej 10 minut a zkus znovu
- Jdi do Actions → znovu spusť failed build

### Oprávnění:
- Android 12+ vyžaduje **"Nearby Devices"** oprávnění
- Jdi do Nastavení → Aplikace → MuSE Controller → Oprávnění
- Povol všechna Bluetooth oprávnění

## 📝 Poznámky

- **Nevyžaduje párování** - aplikace vysílá BLE advertising pakety, které vibrátor přímo poslouchá
- **Žádné připojení** - není potřeba se spojit s vibrátorem
- **Okamžitá odezva** - příkazy se odesílají bez zpoždění
- **Kompatibilita**: Love Spouse, MuSe a kompatibilní vibrátory

## 📄 Licence

Tento projekt je open source a volně k použití.

## 🙏 Credits

Založeno na protokolu reverse-engineeringu Love Spouse vibrátorů.
Originální ESP32 kód poskytl uživatel pro vzdálené ovládání.

---

**Autor**: autoveteran007CZ  
**GitHub**: https://github.com/autoveteran007CZ/LoveSpouse4android
