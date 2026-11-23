# İz: Uygulama Planı

> Kaynak: [2026-11-23-iz-tasarim.md](2026-11-23-iz-tasarim.md) (onaylandı)
> Kural: Her adımın sonunda uygulama **derlenir ve çalışır**. Kodu Claude yazar, commit'i öğrenci atar.
> Her adımda: dosya açıklamaları (neden · hangi slayt · hocaya nasıl anlatılır) → doğrulama → commit → mini sınav.

---

## Adım 0: Ortam ve depo hazırlığı *(öğrenci + Claude, ~30 dk)*

**Neden ayrı bir klasör?** `OneDrive\Masaüstü` yolu hem Türkçe karakter (ü) içeriyor (Gradle'ın Windows'ta bilinen sorunu) hem de OneDrive senkronizasyonuna tabi (`build/` klasöründe dosya kilitlenmesi). Proje `C:\Projeler\Iz` altında oluşturulacak. Ders PDF'leri bu klasöre girmeyecek (hocanın materyali, 26 MB, repoya ait değil).

1. **Öğrenci:** Android Studio → *New Project* → **Empty Activity**
   - Name: `Iz`, Package: `com.bil403.iz`, Save location: `C:\Projeler\Iz`
   - Minimum SDK: **API 26**, Build configuration language: **Kotlin DSL**
   - Projeyi bir kez çalıştır (▶) ve emülatörde "Hello Android" yazısını gör. Bu, ortamın sağlam olduğunun kanıtı.
2. **Claude:** `docs/tasarim/` klasörünü yeni projeye taşır, `.gitignore`'u kontrol eder (`local.properties`, `docs/sunum-notlari/`).
3. **Öğrenci:** `local.properties` dosyasının sonuna `TMDB_TOKEN=eyJ...` satırını **kendi eliyle** ekler.
4. **Öğrenci:** `git init` ve ilk commit. Commit'ten önce birlikte `git status` çıktısına bakılır: `local.properties` listede **olmamalı**.
5. **Öğrenci (isteğe bağlı, şimdi ya da daha sonra):** GitHub'da repo açılır ve push edilir.

**Doğrulama:** Emülatörde boş uygulama açılıyor. `git status` temiz. `git log` tek commit gösteriyor.
**Commit:** `chore: Android Studio şablonuyla proje oluşturuldu`

---

## Adım 1: İskelet *(~1 gün)*

**Dosyalar**
- `gradle/libs.versions.toml`, `app/build.gradle.kts`: Compose BOM, Lifecycle, Navigation Compose, Room + KSP, Retrofit + GSON, OkHttp (logging, dnsoverhttps), Coil, android-youtube-player, coroutines-test, JUnit. `buildConfig = true`, `TMDB_TOKEN` alanı, Room `schemaLocation`.
- `AndroidManifest.xml`: `INTERNET`, `ACCESS_NETWORK_STATE`, `android:name=".IzApplication"`
- `IzApplication.kt`, `di/AppContainer.kt` (şimdilik boş iskelet)
- `ui/theme/`: `Color.kt` (Bilet Koçanı + Gece Seansı), `Type.kt` (Archivo / Inter / IBM Plex Mono, `res/font`), `Theme.kt` (`isSystemInDarkTheme`)
- `ui/navigation/`: `IzDestination` (4 sekme + detay), `IzNavHost`, alt menü
- 4 sekme için yer tutucu ekranlar

**Ders bağlantısı:** Hafta 4 (KSP ve Gradle), Hafta 5 (Manifest izinleri), Hafta 2 (MaterialTheme, açık/koyu tema), Hafta 3 (Application ve DI'ın temeli)
**Doğrulama:** 4 sekme arasında geçiş çalışıyor. Telefonun koyu modu açılınca uygulama da bordo-altın temaya geçiyor.
**Commit:** `feat: tema, gezinme iskeleti ve bağımlılıklar`
**Mini sınav:** KSP neden Kapt'tan iyi? · `BuildConfig` ile token'ı nasıl gizledik? · `MaterialTheme` koyu moda nasıl geçiyor?

---

## Adım 2: Keşfet uçtan uca *(~4 gün, en büyük adım)*

**2a. Ağ katmanı (Hafta 5)**
- `data/remote/dto/`: `MovieDto`, `PagedResponseDto`, `GenreDto` (`@SerializedName`, nullable alanlar)
- `data/remote/TmdbApiService.kt`: `trending`, `popular`, `genres` (`suspend`, `@GET`, `@Query`)
- `data/remote/AuthInterceptor.kt`, `data/remote/RetrofitClient.kt` (`object` + `by lazy`, logging)

**2b. Veri katmanı (Hafta 4)**
- `data/local/entity/`: `MovieEntity`, `FeedEntryEntity`, `GenreEntity`
- `data/local/Converters.kt`: `LocalDate`, `List<Int>`, `Feed` enum dönüşümleri
- `data/local/dao/`: `MovieDao` (`@Upsert`, `Flow` sorgular, `@Transaction` `replaceFeed`), `GenreDao`
- `data/local/IzDatabase.kt` (Singleton, `exportSchema = true`)

**2c. Repository + Mapper (Hafta 4)**
- `domain/model/Movie.kt`, `Genre.kt` (`@Immutable`)
- `domain/repository/MovieRepository.kt` (arayüz)
- `data/mapper/MovieMappers.kt` (extension fonksiyonlar)
- `data/repository/MovieRepositoryImpl.kt`: `observeFeed()` (Room'dan Flow), `refreshFeeds()` (ağ → Room, `try-catch` → `Result`)
- `di/AppContainer.kt` doldurulur

**2d. ViewModel + UI (Hafta 2–3)**
- `ui/discover/DiscoverUiState.kt`, `DiscoverViewModel.kt` (`combine`, `stateIn`, `Factory`)
- `ui/components/PosterCard.kt`, `GenreChips.kt`, `ui/common/ErrorView.kt`, `LoadingView.kt`
- `ui/discover/DiscoverScreen.kt` (stateful kapsayıcı + stateless içerik, `@Preview`)

**2e. Test**
- `MovieMappersTest`, `DiscoverViewModelTest` (`FakeMovieRepository`)

**Doğrulama:** Keşfet'te gerçek TMDB posterleri görünüyor. Tür çipi seçilince liste süzülüyor. Uygulama kapatılıp uçak modunda açılınca liste hâlâ görünüyor (SSOT). Testler yeşil.
**Commit'ler (dilim içinde 4 ayrı commit):** `feat(network)…`, `feat(db)…`, `feat(repository)…`, `feat(discover)…`
**Mini sınav (iki tur):** `@Upsert` neden REPLACE değil? · `stateIn` ne işe yarıyor, `WhileSubscribed(5000)` neden 5 saniye? · UI neden Retrofit'i doğrudan çağırmıyor? · `@Path` ile `@Query` arasındaki fark ne? · `key = { it.id }` olmasa ne olurdu?

---

## Adım 3: Detay + fragman + kütüphane *(~3 gün)*

- DTO'lar: `MovieDetailDto`, `VideoDto`, `CreditsDto`. API: `movieDetail(@Path id)` + `append_to_response`.
- `UserMovieStateEntity` + `LibraryDao`, `LibraryRepository` (arayüz + Impl). Beğeni ve izleme listesi `@Transaction` ile yazılır (film önce upsert edilir).
- Room sürüm 1 → 2: ilk **gerçek migration** (Hafta 4 Migration slaytı)
- `ui/detail/`: `DetailViewModel` (`SavedStateHandle` ile film id), `DetailScreen`, `TrailerPlayer` (`AndroidView` + lifecycle, hata olursa "YouTube'da aç" Intent'i)
- **Doğrulama:** Detay açılıyor. Fragman uygulama içinde oynuyor, ekrandan çıkınca duruyor. ❤ ve 🔖 uygulama yeniden başlatıldıktan sonra da korunuyor.
- **Commit:** `feat(detail): film detayı, fragman, beğeni ve izleme listesi`
- **Mini sınav:** Migration neden gerekli? · `AndroidView` nedir? · Fragman oynatıcısının yaşam döngüsüne neden bağlı olması gerekiyor?

---

## Adım 4: Arama *(~1 gün)*

- API: `searchMovies(@Query query, page)`, `MovieRepository.search()`
- `ui/search/`: `SearchViewModel` (`MutableStateFlow<String>` → `debounce(400)` → `flatMapLatest`), `SearchScreen` (`rememberSaveable`)
- **Doğrulama:** Yazdıkça sonuçlar geliyor, her harfte istek atılmıyor (Logcat'ten kontrol). Ekran döndürülünce arama metni kaybolmuyor.
- **Commit:** `feat(search): debounce'lu film arama`
- **Mini sınav:** `debounce` neyi çözüyor? · `flatMapLatest` eski isteğe ne yapıyor? · Arama sonuçlarını neden Room'a yazmadık?

---

## Adım 5: Günlük *(~4 gün)*

- `DiaryEntryEntity` (`@ForeignKey` `CASCADE`, `@Index`), `DiaryDao`, migration 2 → 3
- `DiaryRepository`: `addEntry` (`@Transaction`: filmi upsert et → kaydı ekle → izleme listesinden çıkar), `observeEntries`, `updateEntry`, `deleteEntry`
- `ui/components/StarRating.kt` (stateless, yarım yıldız), `TicketStub.kt` (çentik ve delik çizgi `Canvas`/`Shape` ile)
- `ui/diary/`: `DiaryScreen` (aya göre `groupBy`, sticky başlık), `DiaryEditorSheet` (tarih seçici, puan, inceleme, tekrar izleme) + **bilet damgalama animasyonu**
- Detay'daki "Günlüğe ekle" butonu düzenleyiciyi açar.
- **Doğrulama:** Kayıt ekleniyor, film izleme listesinden düşüyor, aynı film ikinci kez eklenebiliyor ("tekrar izleme"). Silme ve düzenleme çalışıyor.
- **Commit'ler:** `feat(db): günlük tablosu ve ilişkiler`, `feat(diary): günlük ekranı ve düzenleyici`, `feat(diary): bilet damgalama animasyonu`
- **Mini sınav:** `CASCADE` ne zaman tetiklenir? · `@Transaction` olmasa hangi tutarsızlık oluşurdu? · `StarRating` neden stateless? · Puanı neden `Int` sakladık?

---

## Adım 6: Profil ve istatistikler *(~3 gün)*

- `domain/model/Stats.kt`, `StatsCalculator` (saf Kotlin: `filter`, `groupBy`, `average`, `maxByOrNull`)
- `ui/profile/`: `ProfileViewModel` (günlük + kütüphane akışlarını `combine` eder), `ProfileScreen` (istatistik kartları, puan dağılımı ve aylık grafik `Canvas` ile), Beğeniler ve İzleme listesi sekmeleri, Hakkında (TMDB atfı)
- `StatsCalculatorTest`
- **Doğrulama:** Günlüğe kayıt eklenince istatistikler anında güncelleniyor (reaktif akış).
- **Commit:** `feat(profile): istatistikler ve kütüphane sekmeleri`
- **Mini sınav:** İstatistik hesabını neden ViewModel'in içine yazmadık? · `combine` iki akışı nasıl birleştiriyor? · Bu test neden emülatör gerektirmiyor?

---

## Adım 7: Dayanıklılık ve demo hazırlığı *(~2 gün)*

- `data/network/ConnectivityObserver.kt` (`callbackFlow` + `NetworkCallback`), `ui/components/OfflineBanner.kt`
- `RetrofitClient` içine DNS-over-HTTPS (Cloudflare)
- Hata mesajlarının iyileştirilmesi (401 / 404 / 5xx / ağ yok)
- Demo verisi: `assets/demo_seed.json` + debug derlemesine özel gizli menü
- **Doğrulama:** Emülatörde **Özel DNS kapalıyken** TMDB'ye bağlanılıyor (DoH kanıtı). Uçak modunda bant çıkıyor, bağlantı gelince kayboluyor. Demo verisi tek dokunuşla yükleniyor.
- **Commit:** `feat: çevrimdışı bant, DNS-over-HTTPS ve demo verisi`
- **Mini sınav:** `callbackFlow` nedir? · DoH sağlayıcının engelini nasıl aşıyor? · ConnectivityManager'ı neden ViewModel'e değil Repository katmanına koyduk?

---

## Adım 8: Cilalama ve teslim *(~2 gün)*

- Testlerin tamamlanması, Layout Inspector ile recomposition kontrolü (Hafta 2)
- Uygulama ikonu, açılış ekranı
- `README.md`: ekran görüntüleri (açık + koyu), mimari şeması, **ders → kod eşleme tablosu**, kurulum (token), TMDB atfı
- `docs/sunum-notlari/sunum-senaryosu.md`: 5 dakikalık demo akışı
- Genel tekrar: tüm mini sınavların karışık bir provası
- **Commit:** `docs: README ve son düzenlemeler`

---

## Takvim (yaklaşık, toplam ~20 iş günü, teslim ~23.12.2026)

| Hafta | Adımlar |
|---|---|
| 23–30 Kasım | 0, 1, 2 (Keşfet) |
| 1–7 Aralık | 3, 4 |
| 8–14 Aralık | 5, 6 |
| 15–21 Aralık | 7, 8 + yeni haftaların entegrasyonu |
| 22–23 Aralık | Prova, tampon |

Yeni hafta sunumları geldikçe ilgili adımın sonuna "Hafta N entegrasyonu" eklenir.
