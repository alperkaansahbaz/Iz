# İz

*İzlediğin her filmin izi.*

Kişisel film günlüğü uygulaması. BİL-403 Mobil Sistemlerde Uygulama Geliştirme dersi dönem projesi.

## Özellikler

- **Keşfet:** haftanın trendleri, popüler filmler, türe göre anlık süzme
- **Ara:** yazdıkça sonuç gelir
- **Detay:** özet, oyuncular, uygulama içinde fragman
- **Günlük:** tarih, yarım yıldızlı puan ve inceleme; her kayıt bir bilet koçanı
- **Profil:** istatistikler, grafikler, beğeniler ve izleme listesi
- **Çevrimdışı çalışma:** internet yokken kayıtlı bilgiler görünür, bağlantı gelince Keşfet kendini yeniler
- **Şifreli DNS:** düz DNS sorgusunun engellendiği ağlarda da TMDB'ye ulaşır
- Açık ve koyu tema

## Mimari

```
Compose ekranı  ── olaylar ──▶  ViewModel  ──▶  Repository (arayüz)
      ▲                             │                  │
      └────── StateFlow ────────────┘        ┌─────────┴─────────┐
                                          Retrofit              Room
                                           (DTO)      ──▶     (Entity)
```

- **MVVM + tek yönlü veri akışı:** durum aşağı, olay yukarı.
- **Tek doğru kaynak Room'dur.** Ağdan gelen film önce diske yazılır, ekran Room'un `Flow`'unu dinler. Bilinçli istisnalar: arama sonuçları ve detaydaki süre, oyuncular, fragman.
- **API verisi ile kullanıcı verisi ayrı tablolarda.** Önbellek yenilenince günlük ve beğeniler etkilenmez.
- **Elle bağımlılık enjeksiyonu:** `AppContainer` + `ViewModelProvider.Factory`.

```
com.bil403.iz
├── data      local (Room) · remote (Retrofit) · network · mapper · repository
├── domain    model · repository (arayüzler) · StatsCalculator
├── ui        theme · components · navigation · discover · search · detail · diary · profile
└── di        AppContainer
```

## Ders konuları nerede?

| Hafta | Konu | Koddaki yeri |
|---|---|---|
| 1 | Null güvenliği, extension function | `data/mapper/` |
| 1 | `groupBy`, `filter`, `map`, saf fonksiyon | `domain/StatsCalculator.kt` |
| 2 | Stateless bileşen, State Hoisting | `ui/components/StarRating.kt`, `IzBottomBar.kt` |
| 2 | `LazyColumn` + `key`, `rememberSaveable` | `ui/diary/DiaryScreen.kt`, `ui/search/SearchScreen.kt` |
| 2 | Tema, gece/gündüz | `ui/theme/` |
| 3 | MVVM, `StateFlow`, `stateIn`, `combine` | `ui/discover/DiscoverViewModel.kt` |
| 3 | `debounce`, `flatMapLatest` | `ui/search/SearchViewModel.kt` |
| 3 | Dispatchers, Structured Concurrency | `ui/profile/ProfileViewModel.kt`, `data/repository/MovieRepositoryImpl.kt` |
| 3 | Factory, elle DI, test edilebilirlik | `di/AppContainer.kt`, `app/src/test/` |
| 4 | Entity, ForeignKey, Index, `@Relation` | `data/local/entity/` |
| 4 | DAO, `Flow`, `@Transaction`, `@Upsert` | `data/local/dao/` |
| 4 | TypeConverter, Singleton, Migration | `data/local/` |
| 4 | Repository sözleşmesi, SSOT, Mapper | `domain/repository/`, `data/repository/` |
| 5 | `@GET`, `@Query`, `@Path`, `@SerializedName` | `data/remote/` |
| 5 | Interceptor, Singleton, OkHttp loglama | `data/remote/RetrofitClient.kt` |
| 5 | Hata yönetimi, Loading/Success/Error | `data/mapper/ErrorMapper.kt`, `ui/*/*UiState.kt` |
| 5 | ConnectivityManager | `data/network/ConnectivityNetworkMonitor.kt` |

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

## Kaynaklar

This product uses the TMDB API but is not endorsed or certified by TMDB.

Film bilgileri ve görseller TMDB'den alınır. Yazı tipleri (Archivo, Inter, IBM Plex Mono) SIL Open Font License ile dağıtılır.
