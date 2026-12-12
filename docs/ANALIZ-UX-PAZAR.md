# Arayüz turu, isim ve büyüme

12 Aralık 2026. Samsung A72'de gezilerek yazıldı. Dersler bitirilmedi, bu yüzden sonuç ve kutlama ekranları bu turda görülmedi.

## Bu turda yapılanlar

| Ne | Nasıl |
|---|---|
| Alt bar | Buzlu cam kapsül yerine tam genişlikte düz bar. Renkli, kendi çizimimiz 4 simge; seçili olan çerçeveli kutuda, dokununca zıplıyor |
| Gardırop | Alt barda kendi sekmesi oldu |
| Seri ve XP | Sallanan alev ve parıltısı geçen elmas (ana sayfa ve profil) |
| Rozetler | Her grubun kendi rengi ve simgesi; kilitliler soluk ve küçük kilitli |

## Tur notları (henüz yapılmayanlar)

1. **Ana sayfa uzun.** Plan, oyunlar, görevler, seri, reklam düğmesi, rozet ve kelimeler alt alta. Duolingo'daki gibi tek bir "yol" (adım adım dersler) ana sayfayı sadeleştirir. En büyük değişiklik bu olur.
2. **Ders ekranları sade.** Quiz, eşleştirme ve kartlarda maskot yok; yalnız Harf Dizme'de var. Doğru cevapta Lexi'nin tepki vermesi canlılığı en çok artıracak şey.
3. **İstatistikler metin ağırlıklı.** Başlık kartına maskot ve haftalık hedef kutlaması eklenebilir.
4. **Kelimelerim listesi düz.** Kelime durumu (taze, tekrar bekliyor) renkle gösterilebilir.
5. **Pro ekranı** ürün tanımlanmadığı için "abonelik kullanılamıyor" diyor. Yayından önce Play Console kurulumu gerekli.
6. **Enerji cihaza özel** (karar: şimdilik böyle kalacak).

## İsim

**Karar (12 Aralık 2026): ad şimdilik VocabQuiz kalıyor.** Aşağıdaki seçenekler ileride bakmak için duruyor.

Mağaza başlığı en fazla 30 karakter ([Google Play yardım](https://support.google.com/googleplay/android-developer/answer/13393723)).

| Seçenek | Başlık | Artı | Eksi |
|---|---|---|---|
| Adı koru | VocabQuiz: İngilizce Kelime | Değişiklik az, arama kelimesi içinde | Genel, akılda az kalır |
| **Lexifox** (önerim) | Lexifox: İngilizce Kelime | Maskot Lexi + tilki; İspanyolca konuşanlar için de okunur | Maskot değiştirilebiliyor, ad tilkiye bağlı |
| Kelimo | Kelimo: İngilizce Kelime | Türkçede sıcak | İspanyolca pazarında anlamsız |
| Lexi | Lexi: İngilizce Kelime | Kısa | Aynı adlı çok sayıda kelime uygulaması var |

Web aramasında "Lexifox" ve "Kelimo" adlı bir uygulama çıkmadı. Bu bir marka taraması **değildir**: karar öncesi Play'de ve TürkPatent'te ayrıca bakılmalı.
Yalnız görünen ad değişir; paket adı (`com.mea.vocabquiz`) aynı kalır, mevcut kullanıcılar güncelleme almaya devam eder.

## Pazar

- Alanda Duolingo, Simpler, WordUp ve çok sayıda küçük kelime uygulaması var
  ([Webtekno rehberi](https://www.webtekno.com/ingilizce-kelimeler-android-ios-indir-h87005.html)). Güvenilir bir Türkiye indirme sıralaması bulamadım.
- Duolingo'nun kendi verisine göre en az bir arkadaş serisi olanların günlük dersi bitirme olasılığı %22 daha yüksek
  ([blog](https://blog.duolingo.com/product-lessons-friend-streak/)). Bu bir ilişki, kanıtlanmış neden-sonuç değil.
- Bizim farkımız olabilecek şeyler: Türkçe ve İspanyolca anlamlar, seviyeli liste, giydirilen maskot, kısa oyunlar.

## Daha fazla kullanıcı için, ücretsiz olanlar

Sıra etki / emek oranına göre.

1. **Mağaza sayfası:** yeni başlık, 80 karakterlik kısa açıklama, maskotlu ekran görüntüleri, Türkçe ve İspanyolca ayrı sayfa.
2. **Puan isteme:** 3 günlük seri ya da seviye atlama anında Google'ın uygulama içi değerlendirme penceresi. Kodda şu an yok.
3. **Paylaşım kartı:** seri, seviye ve yeni kıyafet için maskotlu görsel. Kodda şu an paylaşım yok.
4. **Kısa videolar:** maskotla "günün kelimesi" Reels/Shorts. Haftada 3, 4 hafta dene, hangisi indirme getiriyor bak.
5. **Hedef kitle:** hazırlık sınıfı ve sınav öğrencileri (akademik liste Pro'da hazır).
6. **Sonra:** arkadaş serisi ve haftalık lig. Sunucu işi ve kötüye kullanım önlemi ister; kullanıcı sayısı olmadan anlamsız.

**Ölçüm:** yayından önce 1. ve 7. gün geri dönüş oranı izlenmeli (Firebase Analytics kurulu). Bu sayılar olmadan hangi işin yaradığı bilinemez.
