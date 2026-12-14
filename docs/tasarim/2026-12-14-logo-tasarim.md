# Logo: açılış ekranı ve ana sayfa

**Tarih:** 2026-12-14 · **Boyut:** küçük değişiklik

## Amaç
Uygulama "bitmiş bir ürün gibi dursun". İz markası açılışta ve ana sayfada görünsün. Yeni bir logo çizilmeyecek; uygulama ikonundaki yıldızlı bilet ve "İz" yazısı, şu an görünmedikleri yerlere taşınacak.

## Hedefler
- Açılış ekranında biletin altında "İz" yazısı ve "İzlediğin her filmin izi" sloganı.
- Keşfet'in en üstünde "KEŞFET" başlığının yerine bilet + "İz" + slogan.

## Hedef dışı
- Yeni ikon ya da yeni renk.
- Diğer sekmelerin (Ara, Günlük, Profil) başlıkları. Onlar olduğu gibi kalır.

## Olmaması gerekenler
- Açılışta fazladan bekleme. Bu yüzden ayrı bir marka animasyonu (A3) seçilmedi.
- Açık temada görünmeyen logo. Ana sayfadaki bilet, temanın vurgu rengini alır: açıkta kırmızı, koyuda altın.

## Seçenekler (taslaklar tarayıcıda gösterildi)
- **Açılış:** A1 şimdiki hali · **A2 bilet + altta yazı (seçildi)** · A3 ~1 sn marka animasyonu (her açılışta bekletiyor, Google açılış ekranını ikiye katlamayı önermiyor).
- **Ana sayfa:** B0 şimdiki hali · B1 logo satırı + küçük KEŞFET (içerik aşağı kayıyor) · **B2 KEŞFET yerine logo + slogan (seçildi)** · B3 altın bilet bandı (vitrinle yarışıyor).

## Nasıl yapılacak
- **Açılış (A2):** Android'in açılış ekranındaki "marka görseli" alanı (`android:windowSplashScreenBrandingImage`, yalnızca Android 12+). `values-v31/themes.xml` içinde `Theme.Iz.Starting`'e eklenir. Android 8–11'de yazı çıkmaz, yalnızca bilet görünür.
  - Vektör çizimler yazı tipi kullanamaz. "İz" (Archivo ExtraBold) ve slogan (Inter) yazı tipi dosyalarından çizgiye (path) çevrilip `drawable/splash_branding.xml` yapılır. Bu çeviri bir kez, bilgisayarda bir Python betiğiyle (fontTools) yapılır; uygulamaya yeni bir kütüphane eklenmez.
  - Renkler mevcut `splash_ticket` rengini izler: gündüz kırmızı zemin üstünde beyaz, gece bordo zemin üstünde altın. Slogan için `values` ve `values-night`'a soluk bir renk eklenir.
- **Ana sayfa (B2):** `ui/discover/DiscoverScreen.kt`'deki başlık öğesi yerine `BrandHeader` bileşeni gelir: ikondaki bilet çizimi (`ic_launcher_foreground`, vurgu rengine boyanır) + "İz" (headlineMedium) + slogan (bodySmall, soluk). Ekran okuyucu için başlık olarak işaretlenir.
- Keşfet'in yükleniyor iskeleti başlık için yer ayırıyorsa yeni yüksekliğe uydurulur.

## Doğrulama
- Derleme ve mevcut testler.
- Emülatörde açık ve koyu temada açılış ekranı ile Keşfet'in ekran görüntüsü.
- README ve rapordaki Keşfet görüntüsü yenilenir.

## Kurucuya kalanlar
- Yazının açılış ekranındaki tam boyutu ve satır aralığı (Android'in marka alanı en fazla 200×80 dp).
- `BrandHeader`'daki boşluklar; taslaktaki B2'ye yakın olacak.
