# Gardırop: maskot kıyafetleri

12 Aralık 2026

## Karar

Kıyafetler satın alınmaz, **seviyeyle açılır**. XP harcanmaz; ayrı bir coin yoktur.
Harcama modeli (bakiye, sunucuda satın alma, iki telefonda aynı XP'nin harcanması) getirdiği karmaşıklığa değmiyordu.

## Kurallar

- Seviye 2'den 22'ye her seviyede bir ücretsiz parça açılır (21 parça). Eşik: `100·(n−1) + 25·n·(n−1)/2` XP.
  Seviye 2 = 125 XP, seviye 12 = 2.750 XP, seviye 22 = 7.875 XP.
- 6 parça Pro'ya özel: Pro olunca hemen açılır, Pro bitince gizlenir, Pro dönünce aynen geri gelir.
- Kilitli parça denenebilir, giyilemez.
- Katalog yalnız uygulamada: `core-data/.../avatar/Wardrobe.kt`.

## Eşitleme

`userWardrobe/{uid}`: üstündekiler, maskot ve adı. Uç nokta `/api/wardrobe` (`get`, `look`), yalnız doğrulanmış kimlikle.
Sunucu katalog tutmadığı için yeni parça eklemek deploy gerektirmez.

## Kalan riskler

| Risk | Durum |
|---|---|
| Hileyle XP toplamak | Yalnız görünüşü etkiler; XP satılmıyor, sıralama yok |
| Eski sürümdeki telefon yeni bir parçayı tanımaz | O parçayı maskotun üstünden çıkarabilir; yeniden giyilir |
| Her şey açıldıktan sonra | Yeni parça ve seviye eklemek gerekir |

## Deploy

Eşitleme için Functions + Hosting deploy'u gerekir. Aynı deploy bekleyen Pro doğrulama ve reklam ödülü uç noktalarını da
yayına alır (bkz. KURULUM-GELIR.md).
