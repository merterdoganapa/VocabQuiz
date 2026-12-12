# Mağaza: eşitleme, yeni kostümler ve Pro'ya özel parçalar

12 Aralık 2026

## Sonuç

Engel oluşturan bir risk yok, uygulanacak. Yayına almak için Functions + Hosting deploy'u gerekiyor.

## Karar: XP ile devam, ayrı bir coin yok

- XP zaten sunucuda (`userStats/{uid}/xp`) ve sunucu hesaplıyor.
- Harcama XP'den düşülmüyor, ayrı tutuluyor: `bakiye = XP - harcanan`. Seviye, rozet ve istatistik etkilenmiyor.
- Coin eklemek yeni bir kazanma kuralı, yeni bir gösterge ve yeni bir veri demek olurdu. Kullanıcıya XP'nin yapamadığı bir şey kazandırmıyor.
- Coin ancak ileride parayla satılacaksa anlamlı olur. O zaman Play Billing kuralları da devreye girer.

## Eşitleme

Sunucuda `userWardrobe/{uid}`: alınanlar (fiyatıyla), harcanan toplam, üstündekiler, maskot ve adı.
Tek uç nokta: `/api/wardrobe` (`get`, `buy`, `look`). Yalnız doğrulanmış kimlikle çalışır.

| Risk | Önlem |
|---|---|
| Aynı XP'nin iki telefonda harcanması | Satın alma sunucuda tek işlem (transaction) içinde yapılır |
| Uygulamadan sahte fiyat gönderilmesi | Fiyat listesi sunucuda; uygulama yalnız parçanın adını gönderir |
| İki telefonda farklı kıyafet seçilmesi | Son eşitlenen değişiklik geçerli olur |
| İnternet yokken | Alınmış parçalar giyilir, sonra eşitlenir; satın alma yapılamaz |
| Eski uygulama sürümleri | Etkilenmez, yalnız yeni uç nokta eklenir |
| Hesap silme | `userWardrobe` silinen verilere eklenir |
| Maliyet | Yeni servis yok; mevcut Functions ve veritabanı |
| Yayın sırası | Önce sunucu deploy edilmeli, yoksa satın alma çalışmaz |

## Pro'ya özel parçalar

- Pro olmayan üstünde deneyebilir; satın almak için Pro gerekir.
- Pro üyeliği sunucuda kontrol edilir, sonra XP ile alınır.
- **Alınan parça Pro bitse de kalır ve giyilebilir.** XP ile ödendiği için geri almak kayıp gibi hissettirir.
  XP fiyatı olduğundan bir ay Pro alıp her şeyi toplamak da sınırlı kalır. İstenirse kilitlenebilir.
- Play aboneliği tanımlanıp sunucu yayına alınana kadar kimse Pro olamaz; bu parçalar kilitli görünür.

## Deploy ile birlikte gidecekler

Aynı deploy, bekleyen Pro doğrulama ve reklam ödülü uç noktalarını da yayına alır.
Pro doğrulamasının çalışması için Play Console'da servis hesabına yetki ayrıca gerekir (bkz. KURULUM-GELIR.md).

Gizlilik sayfasına "maskot adı ve mağaza alışverişleri hesabında saklanır" cümlesi eklenmeli.
