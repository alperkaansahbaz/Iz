# İz — Tasarım Dokümanı

> *"İzlediğin her filmin izi."*
> BİL-403 Mobil Sistemlerde Uygulama Geliştirme dönem projesi
> Tarih: 23.11.2026 · Durum: **Onaylandı (23.11.2026)**

---

## 1. Amaç ve gerekçe

**İz**, kişisel bir film günlüğü uygulamasıdır. Kullanıcı filmleri keşfeder, arar, ayrıntılarına bakar, fragmanını uygulama içinde izler. Beğendiği filmleri ve izlemek istediklerini kaydeder. İzlediği her filmi tarih, puan ve kısa bir incelemeyle günlüğüne "bilet koçanı" olarak işler. Uygulama film verilerini TMDB Web API'sinden alır ve cihazda Room veritabanında saklar.

Projenin iki amacı var:

1. **Dersin müfredatını eksiksiz, doğru ve savunulabilir bir şekilde göstermek.** Haftalık sunumlarda anlatılan her mimari kural ve kavram (Hafta 1–5 ile sonradan eklenecek 4 hafta) projede somut bir yere karşılık gelmeli.
2. **Akılda kalıcı bir sunum.** Uygulamanın özgün bir kimliği (bilet koçanı), gerçek dünyadan gelen bir mühendislik hikâyesi (TMDB'nin DNS engeli) ve sunumda güçlü bir demo anı (uçak modunda çalışmaya devam etmesi, bilet animasyonu) olmalı.

Uygulama yayınlanmayacak. GitHub'a yüklenecek, hoca hem demoyu izleyecek hem kodu inceleyecek.

## 2. Hedefler, hedef olmayanlar, başarısızlık ölçütleri

### Hedefler
- Keşfet: trend ve popüler filmler, tür çipleriyle anlık filtreleme
- Arama: yazdıkça sonuç gelmesi
- Film detayı: uygulama içinde YouTube fragmanı
- Beğeni ❤ ve izleme listesi 🔖
- Günlük: tarih, ½–5 yıldız, inceleme, "tekrar izleme" işareti. Aynı film birden çok kez kaydedilebilir.
- Profil: istatistikler (toplam, bu yıl, ortalama puan, puan dağılımı, aylara göre dağılım, en çok izlenen tür), Beğeniler ve İzleme listesi sekmeleri
- Offline-first: internet yokken Keşfet, Günlük, Profil ve kütüphane çalışmaya devam eder, üstte çevrimdışı bandı görünür
- Uygulama içi DNS-over-HTTPS: uygulama, internet sağlayıcısının DNS engeline rağmen TMDB'ye ulaşır
- Açık ve koyu tema: sistem temasını takip eder
- Unit testler (ViewModel, Mapper, istatistik hesabı)
- README ve sunum senaryosu

### Hedef olmayanlar (bilinçli olarak dışarıda bırakılanlar)
- Sosyal özellikler (arkadaşlar, takipçiler, yorumlar). Kendi sunucumuz gerektirir, derste backend yok.
- Kullanıcı hesabı ve giriş, bulut senkronizasyonu
- Diziler (sadece filmler)
- Sonsuz kaydırma ya da Paging 3. Keşfet her listenin ilk sayfasını (20 film) gösterir.
- Play Store yayını, imzalı sürüm, R8 ayarları, çoklu dil desteği
- Use-case katmanı (gerekçesi §5'te)

### Başarısızlık sayılacaklar (uygulama çalışsa bile)
- Sunumda kullanıcının açıklayamadığı kod
- Katman ihlali: UI'dan Retrofit'e ya da ViewModel'den DAO'ya doğrudan erişim, ViewModel'de `androidx.compose` import'u
- TMDB token'ının GitHub'a sızması
- İnternet yokken ya da sunucu hata verdiğinde uygulamanın çökmesi
- Letterboxd'un görünümünün kopyalanması. Ondan sadece **fikir** olarak ilham alınır.

## 3. Kısıtlar

| Kısıt | Ayrıntı |
|---|---|
| Teknoloji yığını | Dersin yığını: Kotlin, Jetpack Compose, MVVM + StateFlow, Coroutines, Room (KSP), Repository, Retrofit + GSON + OkHttp |
| Teslim | ~23.12.2026 (1 ay) |
| Yeni haftalar | 4 hafta daha sunum gelecek. Mimari bu haftaların konularını sonradan kabul edecek şekilde kurulur (bkz. §11). |
| Ağ | TMDB, Türkiye'de internet sağlayıcısının DNS'inde `127.0.0.1` olarak engelli. Gerçek IP'ye erişim açık (doğrulandı: API 401, görsel sunucusu 200 döndü). |
| Ortam | Android Studio 2026, SDK API 37, emülatör `Medium_Phone_API_37.0`, 16 GB RAM |
| Platform | `minSdk 26` (Android 8.0). Böylece `java.time.LocalDate` ek ayar gerektirmeden kullanılabilir. |
| Dil | Arayüz Türkçe, TMDB istekleri `language=tr-TR` |
| Lisans | TMDB atfı zorunlu: Hakkında ekranında logo + "This product uses the TMDB API but is not endorsed or certified by TMDB." |

## 4. Yaklaşımlar

| | Yaklaşım | Artısı | Eksisi |
|---|---|---|---|
| 1 | Katman katman: önce tüm veri katmanı, sonra tüm arayüz | Slaytlardaki katman şemasına birebir uyar | İlk iki hafta ekranda hiçbir şey görünmez. Entegrasyon hataları en sona birikir. |
| **2** | **Katmanlı paket yapısı + özellik özellik dikey dilimler** | Uygulama her adımda çalışır hâlde. Her commit gösterilebilir. Yeni hafta konuları çalışan uygulamaya eklenir. | İlk dilim (Keşfet) altyapıyı da taşıdığı için en uzun sürendir. |
| 3 | Çok modüllü proje (`:core:*`, `:feature:*`) | Kurumsal ölçekte doğru yaklaşım | Derste yok. Gradle karmaşıklığı bir ayı yer ve sunumda anlatması zor. Gereğinden büyük. |

**Seçilen: Yol 2.** Gerekçesi: yayınlanmayacak ama sunulacak bir projede en büyük risk "son hafta her şeyi birleştirince bozulması". Dikey dilimler bu riski her adımda sıfırlar.

## 5. Mimari

### 5.1 Katmanlar ve veri akışı

```
 ┌──────────── UI (Compose) ────────────┐
 │  Screen ── state ──▶ (UI = f(State)) │  Hafta 2
 │     │ olaylar (lambda) ▲             │  UDF: State aşağı, olay yukarı
 └─────┼──────────────────┼─────────────┘
       ▼                  │ StateFlow<UiState>  collectAsStateWithLifecycle
 ┌──────────── ViewModel ───────────────┐  Hafta 3
 │  viewModelScope · stateIn · combine  │  androidx.compose import'u YOK
 └─────┬──────────────────▲─────────────┘
       ▼                  │ Flow<Domain>
 ┌──────── Repository (arayüz + Impl) ──┐  Hafta 4: Design by Contract
 │  ağ → Room'a yaz → Room'dan oku      │  SSOT / Offline-first
 └───┬──────────────────────────┬───────┘
     ▼                          ▼
 Retrofit + OkHttp (DTO)    Room (Entity, DAO, Flow)
 Hafta 5                    Hafta 4
```

**Single Source of Truth kuralı:** Keşfet listeleri, kütüphane (beğeni ve izleme listesi) ve günlük için ekranın gösterdiği tek kaynak Room'dur. Ağdan gelen veri önce Room'a yazılır. Room'un `Flow`'u da değişikliği kendiliğinden UI'a taşır.

**İstisnalar** (bilinçli olarak SSOT dışında, gerekçeli):
- **Arama sonuçları** doğrudan ağdan gelir. Her harfte değişen geçici veriyi diske yazmak gereksiz disk G/Ç'si olurdu.
- **Detay ekranındaki ek bilgiler** (süre, oyuncular, fragman listesi) ağdan gelir. Çevrimdışıyken detay ekranı Room'daki temel film bilgisiyle açılır ve "fragman için internet gerekli" uyarısı gösterilir.

### 5.2 Paket yapısı

```
com.bil403.iz
├── IzApplication.kt          → AppContainer'ı oluşturur
├── MainActivity.kt
├── di/AppContainer.kt        → Elle DI: Database, Retrofit, Repository'ler (tek örnek)
├── data
│   ├── local                 → IzDatabase (Singleton), Entity'ler, DAO'lar, Converters
│   ├── remote                → TmdbApiService, DTO'lar, RetrofitClient, AuthInterceptor, DoH
│   ├── mapper                → Dto→Entity, Entity→Domain extension fonksiyonları
│   ├── network               → ConnectivityObserver (callbackFlow)
│   └── repository            → MovieRepositoryImpl, LibraryRepositoryImpl, DiaryRepositoryImpl
├── domain
│   ├── model                 → Movie, MovieDetail, Trailer, DiaryEntry, Genre, Stats (@Immutable)
│   └── repository            → MovieRepository, LibraryRepository, DiaryRepository (arayüzler)
└── ui
    ├── theme                 → Renk, tipografi, şekil. Açık "Bilet Koçanı" + koyu "Gece Seansı"
    ├── components            → TicketStub, StarRating, PosterCard, GenreChips, OfflineBanner (stateless)
    ├── navigation            → IzNavHost, alt menü, rotalar
    ├── discover | search | detail | diary | profile
    │                         → her birinde XxxScreen.kt, XxxViewModel.kt, XxxUiState.kt
    └── common                → UiState kalıpları, hata ve yükleniyor görünümleri
```

**Use-case katmanı yok:** Slaytlarda geçmiyor. Bu boyuttaki bir projede ViewModel ile Repository arasına iş yapmayan bir aracı sınıf ekler.

### 5.3 Bağımlılık enjeksiyonu
- Hafta 3'teki yöntem: `IzApplication` içinde bir `AppContainer`, ViewModel'ler için `ViewModelProvider.Factory` (`viewModelFactory { initializer { … } }`). Composable içinde `ViewModel()` ile elle nesne üretilmez (slayttaki anti-pattern).
- Hilt haftası gelirse `AppContainer` Hilt modüllerine taşınır. Sunumda bu bir "evrim" adımı olarak anlatılır.

## 6. Veri modeli (Room)

**Tasarım ilkesi: API verisi ile kullanıcı verisi ayrı tablolarda tutulur.** Önbellek yenilenince kullanıcının beğenileri ve günlüğü ezilmemeli.

```
movies (API önbelleği)          feed_entries (Keşfet listeleri)
  id PK (TMDB id)      ◀─────────  movie_id FK
  title, original_title           feed  (POPULAR | TRENDING, Enum→TEXT)
  overview                        position
  poster_path, backdrop_path      PK(feed, position)
  release_date  (LocalDate→TEXT)
  vote_average
  genre_ids     (List<Int>→TEXT)
  runtime?  (detaydan gelirse)
  cached_at
      ▲                   ▲
      │ FK CASCADE         │ FK CASCADE
user_movie_state           diary_entries (1 film → N kayıt)
  movie_id PK/FK             id PK autoGenerate
  is_liked    (Boolean→0/1)  movie_id FK  @Index
  in_watchlist               watched_on  (LocalDate) @Index
  liked_at?, watchlisted_at? rating_half?  (1..10 = ½..5 yıldız, null = puan yok)
  @Index(is_liked)           review?
  @Index(in_watchlist)       is_rewatch
                             created_at

genres (tür çipleri)
  id PK, name
```

**Önemli kararlar ve sunumdaki karşılıkları:**
- **Önbellek yazımında `@Upsert` kullanılır, `OnConflictStrategy.REPLACE` kullanılmaz.** `REPLACE` satırı silip yeniden ekler. Bu da `CASCADE` nedeniyle kullanıcının günlük kayıtlarını ve beğenilerini **siler**. Hafta 4'teki REPLACE stratejisinin bu gizli yan etkisi sunumda güçlü bir "derinlik" anıdır.
- **"İzlendi" bilgisi ayrı bir sütun değildir.** Bir filmin en az bir günlük kaydı varsa o film izlenmiş sayılır ve bu sorguyla hesaplanır. Aynı bilgiyi iki yerde tutmak veri tutarsızlığına yol açardı.
- **Puan `Int` olarak (1..10 yarım yıldız) saklanır.** Ondalıklı sayıdaki yuvarlama hatalarından kaçınılır. Ekranda ½ yıldız olarak gösterilir.
- **Günlüğe kayıt eklemek `@Transaction` içinde yapılır:** film `movies` tablosunda yoksa eklenir, kayıt yazılır, film izleme listesinden çıkarılır. Ya hepsi yapılır ya hiçbiri (ACID).
- **Keşfet listesini yenilemek `@Transaction` içinde yapılır:** o listenin eski kayıtları silinir, filmler upsert edilir, yeni sıralama yazılır.
- **TypeConverter'lar:** `LocalDate ⇄ String`, `List<Int> ⇄ String`, `Feed enum ⇄ String`.
- **DAO'da okuma fonksiyonları `Flow` döner, yazma fonksiyonları `suspend`'dir.** Parametreler `:param` ile bağlanır (SQL injection koruması).
- **Veritabanı Singleton'dır.** `exportSchema = true`, şema dosyası `schemas/` klasörüne yazılır. Geliştirme sırasında sürüm değişikliklerinde migration yazılır. `fallbackToDestructiveMigration` kullanılmaz, gerekçesi Hafta 4 slaytı.

## 7. Ağ katmanı (Retrofit)

| Endpoint | Kullanıldığı yer | Hafta 5 kavramı |
|---|---|---|
| `GET trending/movie/week` | Keşfet: Trendler | `@GET` |
| `GET movie/popular?page=1` | Keşfet: Popüler | `@Query` |
| `GET search/movie?query=…&page=1` | Arama | `@Query` |
| `GET movie/{movie_id}?append_to_response=videos,credits&include_video_language=tr,en` | Detay + fragman + oyuncular | `@Path` + `@Query` |
| `GET genre/movie/list` | Tür çipleri | `@GET` |

- **Kimlik doğrulama:** TMDB "API Read Access Token" değeri `local.properties` → `BuildConfig.TMDB_TOKEN` yoluyla okunur. Bir OkHttp `Interceptor` her isteğe `Authorization: Bearer …` header'ını ekler. `local.properties` dosyası `.gitignore` listesindedir.
- **RetrofitClient** `object` + `by lazy` ile kurulan bir Singleton'dır. Debug derlemesinde OkHttp `HttpLoggingInterceptor` açıktır, `Authorization` header'ı loglarda gizlenir.
- **DNS-over-HTTPS:** `okhttp-dnsoverhttps` eklentisi, Cloudflare (`1.1.1.1`, `1.0.0.1` başlangıç IP'leriyle) üzerinden çalışır. Sağlayıcının DNS engeli uygulama içinde aşılır.
- **DTO'lar:** GSON + `@SerializedName`. Riskli alanlar nullable tanımlanır (Hafta 5'teki "tip uyuşmazlığı savaşları" slaytı).
- **Hata yönetimi:** Repository'de `try-catch` kullanılır. `IOException` ağ yok demektir, `HttpException` için koda göre mesaj üretilir (401 → "API anahtarı geçersiz", 404, 5xx). Sonuç UI'a `Error` durumu olarak ulaşır, uygulama asla çökmez.
- **Görseller:** `https://image.tmdb.org/t/p/w342{poster_path}` (backdrop için `w780`), Coil ile yüklenir.
- **Fragman seçimi:** `site == "YouTube"` ve `type == "Trailer"` olanlar arasından önce resmi (`official`) Türkçe, yoksa İngilizce fragman seçilir.

## 8. Arayüz

### 8.1 Gezinme
Alt menüde 4 sekme var: **Keşfet · Ara · Günlük · Profil**. Detay ekranı ve günlük kaydı düzenleyicisi bu sekmelerin üstüne açılır. Navigation Compose kullanılır (derste henüz yok, gelecek haftalarda gelirse ona göre düzenlenir).

### 8.2 Ekranlar
| Ekran | İçerik | Öne çıkan ders kavramı |
|---|---|---|
| Keşfet | Tür çipleri (`LazyRow`), Trendler (`LazyRow`), Popüler (grid). Çip seçilince liste anında süzülür. | `combine(feed, seçiliTür)`, `LazyRow`/grid + `key`, State Hoisting |
| Ara | Arama kutusu, 400 ms `debounce`, sonuç listesi | Flow operatörleri, `rememberSaveable` |
| Detay | Backdrop + "Fragmanı izle", meta bilgi, TMDB puanı, ❤ / 🔖 / ＋ Günlüğe ekle, özet, oyuncular | Loading/Success/Error, `@Path` |
| Günlük düzenleyici | Tarih seçici, yarım yıldızlı puan, inceleme, tekrar izleme. Kaydedince **bilet damgalama animasyonu**. | Stateless `StarRating`, `@Transaction`, animasyon |
| Günlük | Aylara göre gruplu bilet koçanı kartları, sağ altta + butonu | `groupBy`, `LazyColumn` + sticky başlık |
| Profil | İstatistik kartları + Canvas ile çizilmiş grafikler, Beğeniler ve İzleme listesi sekmeleri, Hakkında (TMDB atfı) | Flow `map`, koleksiyon fonksiyonları |

### 8.3 Görsel tasarım
- **Açık tema "Bilet Koçanı":** açık gri kâğıt zemin, bilet kırmızısı (`#C8102E`) vurgu. Günlük kayıtları delikli, kenarları çentikli bilet koçanı kartları. Tarihler IBM Plex Mono, başlıklar Archivo, gövde metni Inter.
- **Koyu tema "Gece Seansı":** aynı bilet yapısı, bordo zemin (`#170D12`) ve altın vurgu (`#D9A54A`).
- Tema sistem ayarını takip eder (`isSystemInDarkTheme()`).
- Taslaklar: https://claude.ai/artifact/Y9q243xLaxYiq1rA1tsFAF

### 8.4 UI durum modeli
Her ekranın kendi `UiState` sınıfı vardır. Ağ işi yapan ekranlarda Hafta 5'teki üç durum (`Loading` / `Success` / `Error`) `sealed interface` ile modellenir. ViewModel'de `private val _uiState = MutableStateFlow(...)`, dışarıya `val uiState: StateFlow` açılır (kapsülleme). Room akışları ise `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), başlangıç)` ile sıcak akışa çevrilir. UI tarafında `collectAsStateWithLifecycle()` kullanılır.

## 9. Sunum odaklı ekler
- **Bilet damgalama animasyonu:** günlüğe kayıt eklenince oynayan tek, imza niteliğinde animasyon.
- **Demo verisi:** sadece debug derlemesinde, Profil'deki gizli bir menüden tek dokunuşla 15–20 gerçekçi günlük kaydı yüklenir. Film bilgileri `assets/` altındaki küçük bir JSON dosyasından gelir, yani internetsiz de çalışır.
- **Çevrimdışı bandı:** `ConnectivityManager.NetworkCallback` → `callbackFlow` → `StateFlow<Boolean>`.
- **Sunum senaryosu:** 5 dakikalık adım adım demo akışı, her adımın hangi haftaya karşılık geldiği notuyla.

## 10. Test
- `kotlinx-coroutines-test` ve sahte Repository'lerle **JVM unit testleri**:
  - Mapper'lar (DTO → Entity → Domain, null alanlar)
  - `DiscoverViewModel`: Loading → Success, ağ hatasında Error ama önbellek gösterilmeye devam ediyor
  - İstatistik hesabı (ortalama, dağılım, en çok izlenen tür)
- Sunumdaki mesaj: *"ViewModel'im Android'e bağımlı değil, bu yüzden emülatör açmadan JVM'de test ediliyor."*

## 11. Gelecek haftalar
Kalan 4 haftanın sunumları geldikçe okunur. Konuları bu dokümana "Hafta N entegrasyonu" bölümü olarak eklenir ve çalışan uygulamaya refactor olarak işlenir. Olası konular ve projedeki yerleri:
- Hilt → `AppContainer` taşınır
- Navigation → `ui/navigation`
- DataStore → tema ya da ayar tercihleri
- WorkManager → arka planda önbellek yenileme
- Test → mevcut testler genişletilir

## 12. Çalışma düzeni ve teslim edilecekler
- **Kodu Claude yazar, commit'leri öğrenci atar.** Her adımın sonunda hazır `git` komutları verilir.
- Her dosya için açıklama yapılır: *Neden yaptık? · Hangi slayta karşılık geliyor? · Hocaya nasıl anlatılır?*
- Her katman bittiğinde hocanın sorabileceği 3–4 soruluk mini sınav yapılır.
- `docs/sunum-notlari/` öğrencinin kişisel çalışma notlarıdır, `.gitignore` listesindedir.
- Teslim edilecekler: GitHub reposu, README (ekran görüntüleri, mimari şeması, ders–kod eşleme tablosu, kurulum adımları), sunum senaryosu.
- Öğrenci, dersin yapay zekâ kullanımıyla ilgili kuralını kontrol edecek.

## 13. İnşa sırası (dikey dilimler)
1. İskelet: Gradle, Manifest, tema, gezinme iskeleti, `AppContainer`, `.gitignore`, token ayarı
2. **Keşfet uçtan uca** (Retrofit → Room → Repository → ViewModel → ekran). İlk çalışan demo burada çıkar.
3. Detay + fragman + beğeni ve izleme listesi
4. Arama
5. Günlük + düzenleyici + bilet animasyonu
6. Profil + istatistikler
7. Çevrimdışı bant, DNS-over-HTTPS, demo verisi
8. Testlerin tamamlanması, README, sunum senaryosu

## 14. Uygulayıcıya bırakılanlar (verilen kararlar)
- Kütüphane sürümleri: uygulama sırasında Android Studio'nun sürümüyle uyumlu en güncel kararlı sürümler seçilir.
- Yazı tipleri, internet gerektirmesin diye `res/font` altına gömülür (Google Fonts indirilebilir yazı tipleri kullanılmaz).
- Animasyon süreleri ve eğrileri, uygulama ikonu.
- Profil başlığında kullanıcı adı yok, başlık "Profilin" olarak görünür (hesap sistemi olmadığı için).
- Tema için uygulama içi bir anahtar yok, sistem temasını takip eder.
