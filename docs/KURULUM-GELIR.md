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

## 2. Play Console

1. Ödeme profilini ve banka bilgilerini tamamla.
2. İmzalı AAB'yi en az dahili test kanalına yükle. Ürünler ancak bundan sonra uygulamada görünür.
3. İki abonelik oluştur. Kimlikler `build.gradle.kts` ve sunucudaki `PRO_PRODUCTS` ile aynı olmalı:
   - `pro_monthly` (öneri: 79,99 TL)
   - `pro_yearly` (öneri: 499,99 TL, 7 gün ücretsiz deneme teklifi)
4. **Lisans testi** listesine kendi hesabını ekle; test alımlarında para çekilmez.

## 3. Sunucunun satın almayı doğrulayabilmesi

1. Google Cloud'da `vocab-quiz-a098c` projesi için **Google Play Android Developer API**'yi aç.
2. Play Console → Kullanıcılar ve izinler → functions servis hesabını davet et. Varsayılan hesap `<proje-numarası>-compute@developer.gserviceaccount.com` biçimindedir.
3. İzinler: finansal verileri görüntüleme, siparişleri ve abonelikleri yönetme.

## 4. Deploy

```powershell
firebase deploy --only functions,hosting
```

Hosting de gerekli: yeni `/api/verify-purchase`, `/api/get-entitlement`, `/api/claim-reward` yolları ve `/api/delete-account` oradan yönlendiriliyor.

## 5. Aç / kapat (`app/build.gradle.kts`)

Remote Config kullanılmıyor; değişiklik yeni sürümle yayınlanır.

| Ne | Nasıl açılır |
| --- | --- |
| Ödüllü reklam | `admobRewardedId` dolu olunca |
| Enerji sınırı | `admobRewardedId` dolu olunca. Boşken dersler sınırsız, çünkü yenileyecek reklam olmaz |
| Geçiş reklamı | Açık (`interstitialAdsInRelease = true`). Sıklığı `AdPolicy.kt` sınırlar: ilk 3 gün yok, 2 derste bir, en az 3 dakika arayla, günde en çok 4 |

Enerji kuralları `EnergyRules.kt` dosyasında: kapasite 5, 4 saatte 1, reklam başına +2. Tekrarlar ücretsiz, Pro sınırsız.

Geçiş reklamını 7. gün geri dönüş oranına baktıktan sonra aç. Kuralları `AdPolicy.kt` dosyasında: ilk 3 gün yok, 2 derste en fazla 1, en az 3 dakika ara, günde en fazla 4.

## 6. Play beyanları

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
