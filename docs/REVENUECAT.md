# Abonelikler: RevenueCat

12 Aralık 2026. SDK `11.9.0` (`purchases` ve `purchases-ui`). Test Mağazası ile telefonda denendi.

## Nasıl çalışıyor

```
Uygulama ── RevenueCat SDK ── Google Play
   │              │
   │              └─ yetki: vocabquiz_pro  → Pro arayüzde hemen açılır
   └─ /api/get-entitlement ── sunucu ── RevenueCat REST → akademik kelimeler, ek seri koruması
```

RevenueCat'teki kullanıcı kimliği Firebase kullanıcı kimliğidir; Pro hesapla birlikte taşınır.

## Kurulum

### 1. Gradle

`gradle/libs.versions.toml`:

```toml
revenuecat = { module = "com.revenuecat.purchases:purchases", version = "11.9.0" }
revenuecat-ui = { module = "com.revenuecat.purchases:purchases-ui", version = "11.9.0" }
```

`app/build.gradle.kts`:

```kotlin
implementation(libs.revenuecat)
implementation(libs.revenuecat.ui)
```

Bu sürüm için araçlar yükseltildi: Kotlin 2.2.21, Android Gradle eklentisi 8.7.3, Hilt 2.57.2. Eski `billing` bağımlılığı kaldırıldı; SDK kendi Billing sürümünü getirir.
`MainActivity` `singleTop` olarak kalmalı (`singleTask` ödeme onayı sırasında satın almayı iptal edebilir).

### 2. Anahtarlar

| Yer | Alan | Şu an |
|---|---|---|
| `app/build.gradle.kts` | `revenueCatTestKey` (debug) | `test_…` |
| `app/build.gradle.kts` | `revenueCatPlayKey` (release) | boş |
| Backend `functions/src/logic/revenuecat.ts` | `REVENUECAT_API_KEY` | `test_…` |

Bunlar herkese açık SDK anahtarlarıdır. **Release'de test anahtarı kullanılmaz** (SDK uygulamayı çökertir); `revenueCatPlayKey` boşken release abonelik sunmaz.

### 3. RevenueCat paneli

1. **Entitlement:** `vocabquiz_pro`.
2. **Ürünler:** `weekly`, `monthly`, `yearly`; üçünü de yetkiye bağla.
3. **Offering:** `default` (current), paketler `$rc_weekly`, `$rc_monthly`, `$rc_annual`.
4. **Paywall:** `default` offering'i için bir paywall tasarlayıp **yayınla**. Türkçe ve İspanyolca metin ekle. Yayınlanana kadar SDK sade bir varsayılan şablon gösterir.
5. **Customer Center:** metinleri ve destek e-postasını ayarla.

### 4. Google Play'e geçiş (yayından önce)

1. Play Console'da ödeme profili, imzalı AAB (dahili test), sonra üç abonelik: `weekly`, `monthly`, `yearly`.
2. RevenueCat'te bir **Play Store uygulaması** ekle (`com.mea.vocabquiz`) ve Google Play hizmet hesabı JSON'unu yükle.
3. Play ürünlerini içe aktar, yetkiye ve paketlere bağla.
4. `goog_…` anahtarını uygulamaya **ve** sunucuya yaz, sunucuyu deploy et. Bundan sonra test alımları Pro sayılmaz.

## Kod

Uygulamada: `app/src/main/java/com/mea/vocabquiz/monetization/`
(`PurchasesManager.kt`, `PaywallScreen.kt`), `core-data/.../monetization/ProRepository.kt`.

### Yapılandırma ve giriş

```kotlin
Purchases.logLevel = if (BuildConfig.DEBUG) LogLevel.DEBUG else LogLevel.WARN
Purchases.configure(
    PurchasesConfiguration.Builder(context, BuildConfig.REVENUECAT_API_KEY)
        .appUserID(userId.ifEmpty { null })
        .build(),
)
val info = Purchases.sharedInstance.awaitLogIn(userId).customerInfo
```

### Yetki kontrolü ve müşteri bilgisi

```kotlin
val info = Purchases.sharedInstance.awaitCustomerInfo()
val isPro = info.entitlements["vocabquiz_pro"]?.isActive == true

// Satın alma, yenileme ve geri yükleme sonrası kendiliğinden çağrılır.
Purchases.sharedInstance.updatedCustomerInfoListener = UpdatedCustomerInfoListener { info -> ... }
```

Ekranlar bunu doğrudan sormaz; `ProRepository.isPro` akışını izler.

### Paywall

```kotlin
Paywall(
    PaywallOptions.Builder(dismissRequest = onClose)
        .setShouldDisplayDismissButton(true)
        .setListener(listener) // onPurchaseCompleted, onPurchaseError, onRestoreCompleted
        .build(),
)
```

### Customer Center

```kotlin
CustomerCenter(modifier = Modifier.fillMaxSize(), onDismiss = onClose)
```

Profil → "Aboneliği yönet" açar.

### Kendi ekranından satın alma (şu an kullanılmıyor, paywall yapıyor)

```kotlin
try {
    val offering = Purchases.sharedInstance.awaitOfferings().current ?: return
    val result = Purchases.sharedInstance.awaitPurchase(
        PurchaseParams.Builder(activity, offering.annual ?: return).build(),
    )
    val unlocked = result.customerInfo.entitlements["vocabquiz_pro"]?.isActive == true
} catch (e: PurchasesTransactionException) {
    if (!e.userCancelled) show(e.error.message)
}

val restored = Purchases.sharedInstance.awaitRestore()
```

## Hata yönetimi ve iyi alışkanlıklar

- SDK çağrıları `PurchasesException` yakalanarak yapılır; çevrimdışıyken SDK önbellekten cevap verir.
- Pro'yu yetkiden oku, ürün kimliğinden değil: yeni plan eklemek kod istemez.
- Fiyatları koda yazma; paywall mağazadan alır.
- "Geri yükle" her zaman erişilebilir olmalı (paywall ve Customer Center'da var).
- Sunucudaki içerik için istemcinin sözüne güvenme; sunucu kendisi sorar.
- Gizlilik sayfasına ve Play "Veri güvenliği" formuna RevenueCat (satın alma geçmişi, kullanıcı kimliği) eklenmeli.
- Hesap silme RevenueCat'teki kaydı silmez; bunun için gizli API anahtarı gerekir. Şimdilik panelden elle silinir.

## Ücret

Aylık izlenen gelir 2.500 $'a kadar ücretsiz, sonrasında %1
([fiyat sayfası](https://www.revenuecat.com/pricing)).
