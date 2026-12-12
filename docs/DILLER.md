# Çoklu dil planı

Hedef: İngilizce öğrenenlerin ana dili olarak 15 dil: ar, de, en, es, fr, id, it, ja, ko, pl, pt, ru, tr, vi, zh.

Kelime verisi (12 Aralık 2026): 3442 kelime; her birinde bir anlam ve bir örnek cümle, yalnızca `tr`.

## Nasıl çalışıyor

- Uygulama her istekte `X-Learner-Language` gönderir. Değer `core-network/src/main/res/values*/content_language.xml` içindeki `content_language`'dır; yani arayüz dili ile kelime anlamlarının dili aynı kaynaktan gelir.
- Çeviriler kelimenin içinde durur: `words/{n}/translations/{dil}` = `[{translation, examples: [{sentence, translation}]}]`. Sunucu yalnızca istenen dili döndürür.
- Başlık yoksa (eski sürümler) Türkçe döner. Çevirisi olmayan kelime Türkçe kalır.

Bir dil ancak **çevirisi yüklendikten sonra** `values-xx` klasörüyle uygulamaya eklenir.

## Bir dili eklemek

1. 3442 kelimenin anlamını ve örnek cümle çevirisini üret, denetle (eksik, boş, yanlış dil, İngilizcesiyle aynı).
2. Backend deposunda `translations/{dil}.json` = `{kelimeId: {t, e}}` hazırla (iki örneği olan kelimede `e` liste). `words`'ü dışa aktar, `python scripts/translations_patch.py {dil} words.json patch.json`, sonra `firebase database:update /words patch.json`.
3. `values-xx`: `core-data` metinleri, `content_language`, `feature-main` `placement_options` (doğru şıkkın yeri aynı kalmalı).
4. Arayüz metinlerindeki "Türkçe" ifadelerini o dile uyarla.
5. Gizlilik sayfası ve Play mağaza açıklaması.

Sunucu kodu istenen dili ayıkladığı için yeni bir dil yüklemek deploy gerektirmez.

## Fazlar

| Faz | İçerik | Durum |
|---|---|---|
| 1 | Altyapı: dil başlığı, sunucuda dile göre çeviri, uygulamada sabit `tr` kaldırıldı | Canlıda (12 Aralık 2026) |
| 2 | en (İngilizce tanım), es, pt; dil seçimi (uygulama dili ayarı) | es canlıda (12 Aralık 2026); dil ayarı eklendi (Android 13+); en ve pt bekliyor |
| 3 | de, fr, it, ru, pl | |
| 4 | id, vi, ja, ko, zh | |
| 5 | ar (sağdan sola düzen) | |

`en` hazır olunca `content_language` varsayılanı `en` yapılır (şimdi `tr`), böylece desteklenmeyen dildeki telefonlar İngilizce tanım görür.

## Dil seçimi

İlk açılışta ve Ayarlar'da seçilir; cihazın dili önceden işaretlidir (desteklenmiyorsa Türkçe). Yeni bir dil hazır olunca `core-network/.../AppLanguage.kt` içindeki `supported` listesine eklenir. AAB dil bölmesi kapalıdır, yoksa Play yalnızca cihazın dilini kurar.
