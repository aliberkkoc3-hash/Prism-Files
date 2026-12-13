<div align="center">

# ⚡ PRISM FILES v1.0 ⚡
### *Next-Generation Offline Cyber-Prism File Manager, Security Scanner & Mobile IDE*

`Android 8.0+` • `100% Kotlin` • `Jetpack Compose (Material 3)` • `100% Offline & Zero-Telemetry`

**⚡ Powered by Prism Crew ⚡**

**[📥 Son Sürümü İndir (APK)](https://github.com/aliberkkoc3-hash/Prism-Files/releases/tag/1.0)**

</div>

---

## 📖 Proje Hakkında

**Prism Files**, hız, gizlilik ve tam sistem kontrolü odaklı geliştirilmiş yeni nesil bir Android dosya yöneticisidir. İnternet izni gerektirmeyen sıfır veri toplama (Zero-Telemetry) mimarisi üzerine inşa edilmiş olup; yerleşik güvenlik tarayıcısı, mobil kod editörü, izole gizli kasası ve medya/belge okuyucularıyla harici uygulamalara olan ihtiyacı ortadan kaldırır.

---

## ✨ Öne Çıkan Özellikler

* 🛡️ **PrismShield (5 Katmanlı Güvenlik Motoru):**
  * `.apk` dosyaları kurulmadan önce otomatik olarak derin statik analizden geçirilir.
  * **Tehlikeli İzin & Trojan Analizi:** SMS okuma, Erişilebilirlik (Accessibility) servisi ele geçirme ve sahte ekran (Overlay) izinlerini yakalar.
  * **Bytecode & Gizli Yük Taraması:** `classes.dex` içinde `DexClassLoader`, `Runtime.exec`, `SmsManager` çağrılarını ve `assets/` içine gizlenmiş ikincil `.dex`/`.so`/`.apk` dosyalarını tespit eder.
  * **Magic Bytes & Çift Uzantı Koruması:** `.pdf.apk` veya Unicode RTL hileleriyle gizlenmiş çalıştırılabilir dosyaları engeller.
  * **SHA-256 Parmak İzi:** Her dosya için kriptografik SHA-256 hash üretir.

* 💻 **PrismStudio (Yerleşik Mobil IDE):**
  * Kotlin, Java, Python, JavaScript, HTML, CSS, JSON, XML, Bash (`.sh`) ve Markdown dosyaları için canlı **Sözdizimi Renklendirmesi (Syntax Highlighting)**.
  * Satır numaraları ve mobil kodlamayı hızlandıran özel **Hızlı Sembol Çubuğu** (`{ } ( ) = ; " : / TAB`).

* 🔒 **MiniRoot (İzole Özel Alan):**
  * Uygulamanın kendi korumalı dizini içinde galeriden ve harici uygulamalardan gizli, izole bir dosya kasası sunar.

* 🔓 **Root & Shizuku Sistem Erişimi:**
  * Root yetkisi (Magisk / KernelSU) veya root olmayan cihazlarda **Shizuku API** üzerinden sistem kök dizinine (`/`) ve kısıtlı `Android/data` klasörlerine erişim sağlar.

* 🎬 **Hepsi Bir Arada Yerleşik Okuyucular:**
  * **PDF Okuyucu:** Android `PdfRenderer` tabanlı, sayfa geçişli ve yakınlaştırma (zoom) destekli yerleşik görüntüleyici.
  * **Font Okuyucu (`.ttf` / `.otf`):** Yazı tiplerini farklı boyutlarda ve canlı test metniyle önizleme.
  * **ZIP Arşiv Yöneticisi:** Arşiv içeriğini çıkarmadan görüntüleme, tek tıkla çıkarma (Extract) ve klasör/dosya sıkıştırma.
  * **Medya Suite:** Yerleşik Video oynatıcı, Müzik çalar ve Zoom destekli Fotoğraf görüntüleyici.

* ⚡ **Gelişmiş Dosya Yönetimi & Crash Koruması:**
  * Basılı tutarak **Çoklu Seçim (Multi-Select)** ve toplu silme.
  * **Liste** ve **2 Sütunlu Izgara (Grid)** görünümü geçişi, akıllı sıralama ve global arama.
  * Beklenmedik hataları yakalayıp loglayan özel **Prism Crash Screen**.

---

## 🏗️ Proje Mimarisi

```text
com.prismfiles.app
├── backend/        # Dosya işlemleri, ZIP, Shizuku/Root, Thumbnail ve PrismShield motorları
├── core/           # Uygulama ekran akışı, navigasyon (AppNavigator) ve CrashHandler
├── states/         # Ekran durumları ve sıralama modelleri
└── ui/             # Jetpack Compose arayüz ekranları, özel tema (PrismTheme) ve bileşenler
    └── toasts/     # Modüler onay ve bildirim pencereleri
```

---

## 🛠️ Kaynak Koddan Derleme (Build)

1. Depoyu klonlayın:
   ```bash
   git clone https://github.com/aliberkkoc3-hash/Prism-Files.git
   cd Prism-Files
   ```
2. Android SDK yolunuzu `local.properties` dosyasında tanımlayın:
   ```properties
   sdk.dir=C\:\\Users\\KULLANICI\\AppData\\Local\\Android\\Sdk
   ```
3. Debug APK derleyin:
   ```bash
   ./gradlew assembleDebug
   ```

---

## 👥 Geliştirici Ekibi

* **Prism Crew (BFAli)** — *Architecture, UI/UX Design, Security & DevTools*

> *Not: Prism Files tamamen yerel çalışır; hiçbir kullanıcı verisi toplanmaz veya harici sunuculara gönderilmez.*
