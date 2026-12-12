# Çoklu dil planı

Hedef: İngilizce öğrenenlerin ana dili olarak 15 dil: ar, de, en, es, fr, id, it, ja, ko, pl, pt, ru, tr, vi, zh.

Kelime verisi (12 Aralık 2026): 3442 kelime; her birinde bir anlam ve bir örnek cümle, yalnızca `tr`.

## Nasıl çalışıyor

- Uygulama her istekte `X-Learner-Language` gönderir. Değer `core-network/src/main/res/values*/content_language.xml` içindeki `content_language`'dır; yani arayüz dili ile kelime anlamlarının dili aynı kaynaktan gelir.
- Sunucu Türkçeyi `words` içinden, diğer dilleri `wordTranslations/{dil}/{kelimeId}` = `{t: anlam, e: örnek cümle çevirisi}` yolundan okur ve yalnızca istenen dili döndürür.
- Başlık yoksa (eski sürümler) Türkçe döner. Çevirisi olmayan kelime Türkçe kalır.

Bir dil ancak **çevirisi yüklendikten sonra** `values-xx` klasörüyle uygulamaya eklenir.

## Bir dili eklemek

1. 3442 kelimenin anlamını ve örnek cümle çevirisini üret, denetle (eksik, boş, yanlış dil, İngilizcesiyle aynı).
2. `wordTranslations/{dil}` yoluna yükle.
3. `values-xx`: `core-data` metinleri, `content_language`, `feature-main` `placement_options` (doğru şıkkın yeri aynı kalmalı).
4. Arayüz metinlerindeki "Türkçe" ifadelerini o dile uyarla.
5. Gizlilik sayfası ve Play mağaza açıklaması.

Çeviri dosyaları backend deposunda `translations/{dil}.json`. Yükleme: `firebase database:set /wordTranslations/{dil} translations/{dil}.json`.

## Fazlar

| Faz | İçerik | Durum |
|---|---|---|
| 1 | Altyapı: dil başlığı, sunucuda dile göre çeviri, uygulamada sabit `tr` kaldırıldı | Kod hazır, sunucu deploy edilmedi |
| 2 | en (İngilizce tanım), es, pt; dil seçimi (uygulama dili ayarı) | es hazır (veri yüklenmedi, deploy edilmedi); dil ayarı eklendi (Android 13+); en ve pt bekliyor |
| 3 | de, fr, it, ru, pl | |
| 4 | id, vi, ja, ko, zh | |
| 5 | ar (sağdan sola düzen) | |

`en` hazır olunca `content_language` varsayılanı `en` yapılır (şimdi `tr`), böylece desteklenmeyen dildeki telefonlar İngilizce tanım görür.
