# VocabQuiz: UX incelemesi ve gelir modeli

Tarih: 12 Aralık 2026

## 1. Kısa sonuç

- Görsel dil tutarlı, oyun çeşitliliği iyi. Zayıf taraf **yönlendirme** (kullanıcıya şimdi ne yapması gerektiği), **ileri seviye kullanıcı** ve **ölçüm**.
- **Para kazanmaya başlamadan önce ölçüm gerekiyor.** Uygulamada hiçbir analiz olayı gönderilmiyor. Kimin nerede bıraktığını bilmiyoruz.
- Önerilen model: **öğrenmenin tamamı ücretsiz**, isteğe bağlı ödüllü reklam, seyrek geçiş reklamı ve **Pro** (reklamsız + yeni ek özellikler). Bugün ücretsiz olan hiçbir şey kilitlenmemeli.
- Kısa vadede gelir küçük olur (bkz. 5.6). Asıl kazanç, altyapıyı kullanıcı sayısı büyümeden doğru kurmak.

### Nasıl incelendi

Telefonda gezilen ekranlar: ana ekran, istatistikler, profil, ayarlar, kelimelerim, rozetler, quiz türü seçimi, boşluk doldurma, hız turu, harf dizme, eşleştirme, tekrar kartları. Koddan okunanlar: ilk kurulum, giriş, soru üretimi, XP kuralları.

Gerçek kullanıcılarla test yapılmadı; bulgular uzman incelemesidir. Büyük yazı tipi, TalkBack, koyu tema ve tur sonu ekranları bu turda denenmedi.

## 2. Kullanıcı profilleri

| Profil | Ne ister | Bugün ne yaşıyor |
|---|---|---|
| **Yeni başlayan** (A1, günde 5 dk) | Hemen denemek, küçük başarı | Önce Google girişi, sonra kurulum. Ana ekranda 6+ seçenek. |
| **Sınava hazırlanan** (B1–B2, düzenli) | Zor kelime, konu listesi, ilerleme kanıtı | B2 seçemiyor. Sınav listesi yok. |
| **Ara verip dönen** | Suçluluk yaratmayan, kısa bir geri dönüş | "44 kelime bekliyor". Ana düğme yeni kelimeye götürüyor. |
| **İspanyolca konuşan** (yeni pazar) | Her şey kendi dilinde | Arayüz ve anlamlar hazır. Mağaza sayfası ve çeviri kalitesi gözden geçirilmedi. |
| **Erişilebilirlik ihtiyacı olan** | Büyük yazı, ekran okuyucu, renge bağlı olmayan bilgi | Denenmedi. |
| **Sadık kullanıcı** (ödeme adayı) | Daha fazla içerik, seri güvencesi, kişiselleştirme | Seri dondurma ve maskot var; ödenecek bir şey yok. |

## 3. Yolculuk boyunca bulgular

Öncelik: **P1** kullanıcı kaybettirir ya da yanlış öğretir, **P2** belirgin sürtünme, **P3** cila.

### 3.1 İlk açılış

| P | Bulgu | Öneri |
|---|---|---|
| P1 | Uygulama denenmeden Google girişi zorunlu. Misafir modu yok. | Anonim oturumla 1 tur oynat, ilerlemeyi korumak için sonra giriş iste. |
| P2 | Dil seçimi → giriş → tanıtım sayfaları → maskot → hedef → seviye → hatırlatıcı. İlk kelimeye kadar çok adım var. | Maskot ve hatırlatıcıyı ilk turdan sonraya al. |
| P2 | Seviye adımında yalnızca A1, A2, B1 ve seviye testi var. | B2 ekle. |
| İyi | "Atla" düğmesi, seviye testi, cihaz diline göre ön seçim. | |

### 3.2 Ana ekran

| P | Bulgu | Öneri |
|---|---|---|
| P1 | 44 tekrar beklerken büyük düğme "Öğrenmeye devam et" (yeni kelime) diyor. Aralıklı tekrarın amacı zayıflıyor. | Bekleyen tekrar eşiği aşınca ana düğme "Tekrar et (20)" olsun. |
| P2 | Uygulama yeniden açılınca ana ekran birkaç saniye boş iskelet gösteriyor. | Son veriyi telefonda sakla, hemen göster, arkada yenile. |
| P2 | Plan kartı, tekrar, 4 oyun, görevler, seri: aynı ağırlıkta çok seçenek. | Yeni kullanıcıya önce "Bugünün planı" ve tek oyun; diğerleri açıldıkça görünsün. |
| P3 | Yüzen alt çubuk ilk görünümde kartların üstünü kapatıyor. | İçeriğe daha fazla alt boşluk ya da daha alçak çubuk. |

### 3.3 Çalışma ekranları

| P | Bulgu | Öneri |
|---|---|---|
| P1 | **Boşluk doldurma bazen kendini ele veriyor.** "I need to _____ my shirt" sorusunun şıkları car / blank / kilometre / iron. `iron` veride isim, cümlede fiil; diğer şıklar isim olduğu için cevap belli. | Kelime türü ile örnek cümlesi uyuşmayan kayıtları tara ve düzelt. Yanlış şıkları aynı seviyeden seç. |
| P2 | Tekrar turunda XP, bilsen de bilmesen de aynı (kart başı 3). Dürüst cevap için teşvik yok, ama cezalandırmak da doğru değil. | Küçük bir "doğru hatırladın" bonusu. |
| P2 | Quiz boşsa ekranda yalnızca "Geri" var. | "Kartlarla kelime öğren" düğmesi koy. |
| P3 | Harf dizmede 7 harfli kelimenin son kutusu tek başına alt satıra düşüyor. | Kutuları kelime uzunluğuna göre küçült. |
| İyi | Çıkışta onay penceresi, anlık geri bildirim, ipucu, 20 kartlık parçalara bölünmüş tekrar. | |

### 3.4 İstatistik, profil, ayarlar

| P | Bulgu | Öneri |
|---|---|---|
| P2 | İstatistik sayfası çok uzun. Yeni kullanıcıda 12 haftalık ısı haritası neredeyse boş. | İlk hafta yalnızca özet, sonrakiler veri geldikçe açılsın. |
| P3 | Seri, XP ve kelime sayısı hem ana ekranda hem istatistikte hem profilde. | Profilde sadeleştir (Pro kartına yer açılır). |
| P3 | Hatırlatıcı açıklamasında yazım hatası: "seni hatırlatırız" → "sana hatırlatırız". | Düzelt. |
| P3 | Uygulama simgesi eski tasarımda, maskotla uyuşmuyor (daha önce ertelendi). | Mağaza görselleriyle birlikte yenile. |

### 3.5 İçerik

3442 kelimenin **727'si (%21) B2**, ama ayarlar ve kurulum B2 filtresi sunmuyor, sunucu da kabul etmiyor. Sınava hazırlanan profil için en ucuz iyileştirme bu.

## 4. Önce ölçüm

Firebase Analytics bağımlılığı var, olay gönderimi yok. En az şunlar eklenmeli (ücretsiz):

`onboarding_step`, `login_success`, `lesson_start` / `lesson_complete` (tür ile; fark, yarıda bırakılanı verir), `review_backlog`, `paywall_view` (nereden), `purchase_start` / `purchase_success`, `ad_offered` / `ad_watched`.

İzlenecek üç sayı: 1. gün ve 7. gün geri dönüş, tur tamamlama oranı, günlük aktif başına tur sayısı.

## 5. Gelir modeli

### 5.1 Ücretsiz ve Pro

| | Ücretsiz | Pro |
|---|---|---|
| Tüm kelimeler, seviyeler, oyunlar, tekrar | Var | Var |
| Reklam | Ödüllü (isteğe bağlı) + seyrek geçiş | Yok |
| Seri dondurma | En fazla 2 (bugünkü) | En fazla 5 |
| Sınav kelime listeleri (YDS, IELTS) **yeni** | Örnek | Tamamı |
| Ayrıntılı geçmiş ve zayıf alan raporu **yeni** | Bugünkü istatistikler | Ek rapor |
| Çevrimdışı kelime paketi **yeni** | Son listeler (bugünkü) | İndirilebilir |
| Ek maskot ve temalar **yeni** | Bugünküler | Ek olanlar |

Kalp/can sistemi **önermiyorum**: öğrenmeyi keser ve bugünkü kullanıcıdan bir şey geri alır.

Pro'nun satacak gerçek bir içeriği olmalı. Yalnızca "reklamsız" zayıf bir teklif; en güçlü aday sınav listeleri.

### 5.2 Reklam akışları

**Ödüllü (önce bu):** kullanıcı kendi ister.
- Tur sonu: "Reklam izle, bu turun XP'sini ikiye katla."
- Seri tehlikede: "Reklam izle, bir seri dondurma kazan." (günde 1)

**Geçiş reklamı (sonra, ölçerek):**
- Yalnızca bitmiş bir turdan sonra, ana ekrana dönerken.
- En fazla 2 turda 1, arada en az 3 dakika, günde en fazla 4.
- İlk 3 gün hiç yok. Açılışta, çıkışta ve tur içinde hiç yok (AdMob bunları yasaklıyor).

**Banner:** önermiyorum. Geliri çok düşük, ekranı bozuyor.

Reklam yüklenemezse akış beklemeden devam etmeli. Aç/kapa ve sıklık ayarları Firebase Remote Config'te tutulursa güncelleme yayınlamadan değiştirilir.

### 5.3 Pro satın alma akışı

**Teklif nerede görünür:** profilde "Pro" kartı, kilitli sınav listesine dokununca, geçiş reklamından sonra küçük "Reklamsız devam et" bağlantısı, 7 günlük seri kutlamasından sonra bir kez.

**Ödeme ekranı:** 3 fayda, yıllık (seçili, 7 gün deneme) ve aylık, mağazadan gelen fiyat, "İstediğin zaman iptal et", "Satın alımı geri yükle", gizlilik ve koşullar, her zaman görünen kapatma düğmesi.

**Durumlar:** ücretsiz, deneme, aktif, ödeme sorunu (ek süre), iptal edilmiş ama süresi bitmemiş, bitmiş. Her biri için ayarlarda ne yazacağı ve "Aboneliği yönet" bağlantısı gerekir.

**Kurulumda zorunlu ödeme ekranı** koymayı önermiyorum. Sektör verisinde zorunlu ödeme duvarı daha yüksek dönüşüm gösteriyor (yaklaşık %10,7'ye karşı %2,1), ama kullanıcı tabanı küçükken geri dönüş ve mağaza puanı daha değerli.

### 5.4 Fiyat önerisi

Benim önerim; pazar araştırmasıyla doğrulanmış bir sayı değil:

| Plan | Türkiye |
|---|---|
| Aylık | 79,99 TL |
| Yıllık | 499,99 TL (7 gün deneme) |
| Ömür boyu (isteğe bağlı) | 999,99 TL |

Yayından önce Play Store'da rakiplerin uygulama içi fiyatlarına telefondan bak. İnternetteki Duolingo Türkiye fiyatları birbirini tutmuyor. İspanyolca pazarları için Play'in ülke bazlı fiyatlandırması kullanılmalı.

### 5.5 Teknik ön koşullar

1. **Sunucu güvenliği (zorunlu).** Sunucu bugün kimlik belirteci olmayan istekleri de kabul ediyor. Pro bu haliyle taklit edilebilir. `REQUIRE_AUTH` açılmalı ya da en azından Pro ile ilgili uçlar belirteç istemeli.
2. **Satın alma sunucuda doğrulanmalı.** `verifyPurchase` işlevi Play Developer API'ye sorar, hakkı yalnızca sunucu yazar. Ek ücretli servis gerekmez.
3. **Play Billing 8 veya üstü.** Projede 7.1.1 tanımlı (henüz kullanılmıyor). Google, Ağustos 2026'dan sonra eski sürümle güncelleme kabul etmiyor.
4. **Reklam izni:** AB ve İngiltere için Google'ın UMP onay ekranı.
5. **Yayın işleri:** `merterdoganapa.com/app-ads.txt`, Play veri güvenliği formu, "reklam içerir" işareti, gizlilik metnine reklam ve abonelik maddeleri, hedef kitle 13+ (çocukları hedeflersen reklam kuralları çok sıkılaşır).
6. **Senin yapman gerekenler:** AdMob hesabı, Play ödeme profili (banka ve vergi bilgisi), abonelik ürünlerinin oluşturulması. Bu bilgileri ben giremem.

### 5.6 Gerçekçi gelir tahmini

Varsayımlar kaba; yalnızca büyüklük sırasını görmek için.

**Reklam, günde 1.000 aktif kullanıcı:** kişi başı 1 geçiş reklamı (1,10 $/bin) ve 0,3 ödüllü (2,50 $/bin) ile günde yaklaşık 1,85 $, **ayda 55 $** civarı. Kaynak rakamlar 2024 Türkiye Android **oyun** ortalamaları; eğitim uygulaması farklı olabilir.

**Abonelik, 1.000 yeni indirme:** %1 yıllık alırsa 10 kişi. 499,99 TL'den KDV ve yaklaşık %15 mağaza payı düşünce kişi başı yaklaşık 350 TL, toplam **yılda 3.500 TL** civarı. %1 benim varsayımım; küresel eğitim uygulaması medyanı yaklaşık %3, Türkiye için daha düşük beklerim.

Sonuç: gelir, kullanıcı sayısı ve geri dönüş oranıyla büyür. İlk yatırım onlara yapılmalı.

## 6. Yol haritası

| Aşama | İş | Büyüklük |
|---|---|---|
| **0. Ölç ve onar** | Analiz olayları; tekrar öncelikli ana düğme; B2; boşluk doldurma verisi; yazım hatası | Küçük–orta |
| **1. İlk deneyim** | Ana ekran önbelleği; kurulumu kısalt; misafir modu | Orta–büyük |
| **2. Ödüllü reklam** | Sunucu güvenliği, UMP, AdMob, iki ödüllü akış | Orta |
| **3. Pro** | Billing, sunucu doğrulaması, ödeme ekranı, en az bir yeni Pro içeriği | Büyük |
| **4. Geçiş reklamı** | 7. gün geri dönüş düşmüyorsa aç, Remote Config ile ayarla | Küçük |

## Kaynaklar

- [RevenueCat 2026, eğitim uygulamaları](https://www.revenuecat.com/state-of-subscription-apps-2026-education) (arama özetinden; sayfanın kendisi okunmadı)
- [Ülkeye göre eCPM (2024 oyun verisi)](https://www.appadrevenue.com/guides/mobile-ad-ecpm-by-country)
- [AdMob: izin verilmeyen geçiş reklamı kullanımları](https://support.google.com/admob/answer/6201362)
- [Play Billing sürüm takvimi](https://developer.android.com/google/play/billing/deprecation-faq)
- [Google Play ücret değişikliği, Haziran 2026](https://android-developers.googleblog.com/2026/06/play-expanded-billing.html)

UMP onayı ve `app-ads.txt` koşulları genel bilgime dayanıyor; bu turda ayrıca doğrulanmadı.
