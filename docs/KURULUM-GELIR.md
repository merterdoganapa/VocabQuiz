# Reklam ve Pro: yayına alma adımları

Kod hazır. Gerçek reklam ve satın alma için aşağıdakiler senin hesaplarında yapılmalı.

## 1. AdMob

`merterdoganapa.com/app-ads.txt` zaten `pub-8148037787730261` yayıncısını içeriyor. Aynı hesabı kullanacaksan bu dosyada değişiklik gerekmez.

1. AdMob'da VocabQuiz uygulamasını ekle.
2. İki reklam birimi oluştur: **Ödüllü** ve **Geçiş**.
3. Kimlikleri `app/build.gradle.kts` dosyasının başına yaz:
   - `admobAppId` (`ca-app-pub-…~…`)
   - `admobRewardedId` (`ca-app-pub-…/…`)
   - `admobInterstitialId`
4. **Gizlilik ve mesajlaşma** bölümünde GDPR onay mesajını oluşturup yayınla. Yoksa onay formu çıkmaz.

Kimlikler 12 Aralık 2026'da koda yazıldı. Boş kalan bir kimlik o reklam türünü kapatır. Debug sürümü her zaman Google'ın test reklamlarını kullanır. Kendi cihazında gerçek reklama tıklama.

## 2. Abonelikler (RevenueCat)

Adım adım: [REVENUECAT.md](REVENUECAT.md).

## 3. Deploy

```powershell
firebase deploy --only functions,hosting
```

## 4. Aç / kapat (`app/build.gradle.kts`)

Remote Config kullanılmıyor; değişiklik yeni sürümle yayınlanır.

| Ne | Nasıl açılır |
| --- | --- |
| Ödüllü reklam | `admobRewardedId` dolu olunca |
| Enerji sınırı | `admobRewardedId` dolu olunca. Boşken dersler sınırsız, çünkü yenileyecek reklam olmaz |
| Geçiş reklamı | Açık (`interstitialAdsInRelease = true`). Sıklığı `AdPolicy.kt` sınırlar: 2 derste bir, en az 3 dakika arayla, günde en çok 4 |

Enerji kuralları `EnergyRules.kt` dosyasında: kapasite 5, 4 saatte 1, reklam başına +2. Tekrarlar ücretsiz, Pro sınırsız.

Geçiş reklamı açık. Kuralları `AdPolicy.kt` dosyasında: 2 derste en fazla 1, en az 3 dakika ara, günde en fazla 4.

## 5. Play beyanları

- "Uygulama reklam içeriyor": evet.
- Reklam kimliği: reklam ve analiz amacıyla kullanılıyor.
- Veri güvenliği: satın alma geçmişi, cihaz/reklam kimliği, yaklaşık konum (AdMob).
- Gizlilik sayfası güncellendi; site deposu push edilmeli.

## Bilinen sınırlar

- Ödüllü reklamın izlendiğini uygulama bildiriyor. Sunucu günlük sınır koyuyor (XP ikiye katlama 5, koruma 1). Kötüye kullanım görülürse AdMob sunucu tarafı doğrulaması (SSV) eklenmeli.
- İade edilen abonelikte Pro, kayıtlı bitiş tarihine kadar sürer.
- Ömür boyu satın alma yok.
- Enerji telefonda tutulur: uygulamayı silip yeniden kurmak veya saati ileri almak enerjiyi doldurur.
- Ödeme ekranına yalnızca Profil kartından ve kilitli "Akademik" konusundan gidiliyor.
- "Akademik" liste mevcut kelime havuzundan seçildi; resmi YDS/IELTS listesi değildir.
