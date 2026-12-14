# İz

*İzlediğin her filmin izi.*

Kişisel film günlüğü uygulaması. BİL-403 Mobil Sistemlerde Uygulama Geliştirme dersi dönem projesi.

<p>
  <img src="docs/ekranlar/acilis.jpg" width="160" alt="Açılış ekranı">
  <img src="docs/ekranlar/kesfet.jpg" width="160" alt="Keşfet">
  <img src="docs/ekranlar/detay.jpg" width="160" alt="Film detayı">
  <img src="docs/ekranlar/gunluk-formu.jpg" width="160" alt="Günlük kaydı formu">
  <img src="docs/ekranlar/gunluk.jpg" width="160" alt="Günlük">
  <img src="docs/ekranlar/profil.jpg" width="160" alt="Profil ve istatistik">
</p>

## Özellikler

- **Marka:** açılış ekranında bilet logosu ve "İz · İzlediğin her filmin izi" yazısı (Android 12+), Keşfet'in tepesinde aynı işaret
- **Keşfet:** kaydırılan vitrin, haftanın trendleri, popüler filmler, türe göre anlık süzme
- **Ara ve Göz at:** yazdıkça sonuç gelir; vizyon, tür, yıl, dil ve platforma göre sayfalı listeler
- **Detay:** özet, oyuncular, uygulama içinde fragman
- **Günlük:** tarih, yarım yıldızlı puan ve inceleme; her kayıt bir bilet koçanı
- **Listeler:** kendi listeni aç, filmleri sırala; bir film birden çok listede olabilir
- **Profil:** istatistikler, grafikler, beğeniler ve izleme listesi
- **Hesap:** cihaz içi kayıt, giriş ve misafir kullanımı; her hesabın verisi ayrı, şifre tuzlanmış PBKDF2 özeti olarak saklanır
- **Ayarlar:** tema (Sistem, Açık, Bordo), ad ve şifre değiştirme, önbellek temizliği, hesap silme
- **Çevrimdışı çalışma:** internet yokken kayıtlı bilgiler görünür, bağlantı gelince Keşfet kendini yeniler
- **Şifreli DNS:** düz DNS sorgusunun engellendiği ağlarda da TMDB'ye ulaşır
- **Tablet ve yatay ekran:** sütun sayısı ve görsel boyu ekran genişliğinden hesaplanır
- **Bağlantıyla açılış:** `iz://film/603` gibi bir bağlantı doğrudan film detayını açar
- **Kaydedilmemiş form koruması:** günlük formunda değişiklik varken geri tuşu önce sorar
- **Geri al:** silinen günlük kaydı, bildirimdeki tek dokunuşla eski yerine döner
- **Paylaş:** film, TMDB adresi ve uygulama bağlantısıyla başka uygulamalara gönderilir

## Kullanılan teknolojiler

| Alan | Teknoloji |
|---|---|
| Dil | Kotlin 2.2, Coroutines, Flow |
| Arayüz | Jetpack Compose, Material 3, Navigation Compose (tip güvenli rotalar) |
| Mimari | MVVM, tek yönlü veri akışı, Repository, offline-first |
| Bağımlılık enjeksiyonu | Google Hilt (Dagger), KSP |
| Yerel veri | Room (SQLite), DataStore |
| Ağ | Retrofit, OkHttp, Gson, DNS-over-HTTPS |
| Görsel ve video | Coil, android-youtube-player |
| Test | JUnit 4, kotlinx-coroutines-test, AndroidX Test (gerçek SQLite) |
| Veri kaynağı | TMDB API |

## Mimari

```
Compose ekranı  ── olaylar ──▶  ViewModel  ──▶  Repository (arayüz)
      ▲                             │                  │
      └────── StateFlow ────────────┘        ┌─────────┴─────────┐
                                          Retrofit              Room
                                           (DTO)      ──▶     (Entity)
```

- **MVVM + tek yönlü veri akışı:** durum aşağı, olay yukarı.
- **Tek doğru kaynak Room'dur.** Ağdan gelen film önce diske yazılır, ekran Room'un `Flow`'unu dinler. Bilinçli istisnalar: arama sonuçları, Göz at listeleri ve detaydaki süre, oyuncular, fragman.
- **API verisi ile kullanıcı verisi ayrı tablolarda.** Önbellek yenilenince günlük, beğeniler ve listeler etkilenmez.
- **Her kullanıcı sorgusu hesaba göre süzülür.** Hesap silinince verileri `CASCADE` ile silinir.
- **Veritabanı sürüm 6:** beş göç (1→6) veri kaybetmeden ilerler, şemalar `app/schemas/` altındadır.
- **Tema tercihi DataStore'dadır:** tek bir değer için tablo gerekmez.
- **Bağımlılıklar Hilt ile dağıtılır.** ViewModel'ler `@HiltViewModel`, depolar `@Inject constructor` ile kurulur; arayüz eşleşmeleri `@Binds`, Retrofit ve Room `@Provides` ile tarif edilir. Bağımlılık grafiği derleme anında doğrulanır.

```
com.bil403.iz
├── data      local (Room) · remote (Retrofit) · network · security · mapper · repository
├── domain    model · repository (arayüzler) · StatsCalculator · AccountValidator
├── ui        theme · components · navigation · common · auth · discover · search · browse
│             detail · diary · lists · profile · settings
└── di        Hilt modülleri: Network · Database · Repository · Dispatcher · App · Qualifiers
```

## Ders konuları nerede?

| Hafta | Konu | Koddaki yeri |
|---|---|---|
| 1 | Null güvenliği, extension function | `data/mapper/` |
| 1 | `groupBy`, `filter`, `map`, saf fonksiyon | `domain/StatsCalculator.kt` |
| 2 | Stateless bileşen, State Hoisting | `ui/components/StarRating.kt`, `IzBottomBar.kt` |
| 2 | `LazyColumn` + `key`, `rememberSaveable` | `ui/diary/DiaryScreen.kt`, `ui/search/SearchScreen.kt` |
| 2 | Tema, gece/gündüz | `ui/theme/` |
| 2 | Kendi `Shape` ve `Modifier`'ımız, animasyon | `ui/components/TicketShapes.kt`, `Skeletons.kt` |
| 3 | MVVM, `StateFlow`, `stateIn`, `combine` | `ui/discover/DiscoverViewModel.kt` |
| 3 | `debounce`, `flatMapLatest` | `ui/search/SearchViewModel.kt` |
| 3 | Dispatchers, Structured Concurrency | `ui/profile/ProfileViewModel.kt`, `data/repository/MovieRepositoryImpl.kt` |
| 3 | `by viewModels()`, DataStore `Flow`'u | `MainActivity.kt`, `data/repository/SettingsRepositoryImpl.kt` |
| 3 | Test edilebilirlik: sahte depolar | `app/src/test/` |
| 4 | Entity, ForeignKey, Index, `@Relation` | `data/local/entity/` |
| 4 | Çoka-çok ilişki, köprü tablo | `data/local/entity/UserListEntity.kt` |
| 4 | DAO, `Flow`, `@Transaction`, `@Upsert` | `data/local/dao/` |
| 4 | TypeConverter, Singleton, Migration | `data/local/` |
| 4 | Migration testi (`MigrationTestHelper`) | `app/src/androidTest/.../MigrationTest.kt` |
| 4 | Repository sözleşmesi, SSOT, Mapper | `domain/repository/`, `data/repository/` |
| 5 | `@GET`, `@Query`, `@Path`, `@SerializedName` | `data/remote/` |
| 5 | Interceptor, OkHttp loglama | `data/remote/AuthInterceptor.kt`, `di/NetworkModule.kt` |
| 5 | Hata yönetimi, Loading/Success/Error | `data/mapper/ErrorMapper.kt`, `ui/*/*UiState.kt` |
| 5 | ConnectivityManager | `data/network/ConnectivityNetworkMonitor.kt` |
| 6 | `@HiltAndroidApp`, `@AndroidEntryPoint`, `@HiltViewModel` | `IzApplication.kt`, `MainActivity.kt`, `ui/*/*ViewModel.kt` |
| 6 | `@Module`, `@Provides`, `@Binds`, `@Singleton` | `di/` |
| 6 | `@Qualifier`, `@IoDispatcher`, field injection | `di/Qualifiers.kt`, `data/repository/CacheRepositoryImpl.kt`, `IzApplication.kt` |
| 6 | `SavedStateHandle.toRoute()`, assisted injection | `ui/detail/DetailViewModel.kt`, `ui/auth/AuthViewModel.kt` |
| 6 | DTO → Entity → Domain, offline-first | `data/remote/dto/`, `data/local/entity/`, `domain/model/` |
| 7 | Tek seferlik olaylar: `Channel(BUFFERED)`, `receiveAsFlow()` | `ui/settings/SettingsViewModel.kt`, `ui/diary/DiaryEditorViewModel.kt` |
| 7 | `ObserveAsEvents`: `repeatOnLifecycle`, `Main.immediate`, `rememberUpdatedState` | `ui/common/ObserveAsEvents.kt` |
| 7 | Durum mu olay mı: damga animasyonu durumda, "ekranı kapat" olayda | `ui/diary/DiaryEditorScreen.kt` |
| 7 | `BackHandler(enabled)`, kaydedilmemiş değişiklik sorusu | `ui/diary/DiaryEditorScreen.kt` |
| 7 | Deep link: `navDeepLink`, intent-filter | `ui/navigation/IzNavHost.kt`, `AndroidManifest.xml` |
| 7 | Önceki ekrana sonuç: `previousBackStackEntry.savedStateHandle` | `ui/navigation/IzNavHost.kt`, `ui/diary/EditorResult.kt` |
| 7 | Etkileşimli bildirim: `actionLabel`, `SnackbarResult` ("Geri al") | `ui/diary/DiaryScreen.kt`, `ui/diary/DiaryViewModel.kt` |
| 7 | Implicit intent ile paylaşım (`ACTION_SEND`) | `ui/detail/ShareMovie.kt` |

## Kurulum

1. [TMDB](https://www.themoviedb.org/settings/api) hesabından **API Read Access Token** alın.
2. Projeyi Android Studio ile açın.
3. Kök klasördeki `local.properties` dosyasına şu satırı ekleyin (dosya Git'e girmez):
   ```
   TMDB_TOKEN=token_buraya
   ```
4. Uygulamayı çalıştırın. En düşük sürüm Android 8.0 (API 26).

Proje yolunda Türkçe karakter bulunmamalıdır.

## Testler

```
./gradlew testDebugUnitTest          # emülatör gerekmez
./gradlew connectedDebugAndroidTest  # bağlı cihaz ya da emülatör gerekir
```

`connectedDebugAndroidTest` bittiğinde uygulamayı cihazdan kaldırabilir; günlüğünüz varsa dikkat edin.

## Yapay zekâ kullanımı

Proje, dersin izin verdiği şekilde bir yapay zekâ kodlama asistanı (Claude) ile birlikte geliştirildi. Mimari kararlar ve her adımın gerekçesi birlikte çalışıldı, kullanılan yöntemler ders notlarıyla karşılaştırıldı. `docs/tasarim/` altındaki tasarım ve plan belgeleri bu çalışma düzenini de anlatır.

## Kaynaklar

This product uses the TMDB API but is not endorsed or certified by TMDB.

Film bilgileri ve görseller TMDB'den, yayın platformu bilgileri JustWatch'tan (TMDB üzerinden) alınır. Yazı tipleri (Archivo, Inter, IBM Plex Mono) SIL Open Font License ile dağıtılır.
