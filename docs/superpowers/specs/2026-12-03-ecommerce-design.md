# CMPE343 Proje 1 – Terminal E-Ticaret Uygulaması: Tasarım ve Takım Sözleşmesi

Tarih: 2026-12-03 · Teslim: 2026-12-07 10:00 · Demo: 9 veya 16 Aralık
Bu doküman repo-bağımsızdır (göreli yollar). Grup başkanının reposuna olduğu gibi kopyalanabilir.

## 1. Amaç ve neden
Java + MySQL ile konsol tabanlı e-ticaret uygulaması. Roller: Customer, Seller, Admin.
Not: %70 bireysel canlı demo/QA, %30 grup skoru (eksiksizlik, doğruluk, tutarlılık).
Bu yüzden: (a) PDF'deki her madde sahipli olmalı, (b) herkes kendi kodunu açıklayabilmeli, (c) uygulama demoda çökmemeli.

## 2. Hedefler / Hedef-dışı / Anti-hedefler
**Hedefler:** PDF'deki tüm gereksinimler; temiz OOP; renkli, okunaklı konsol; Türkçe karakter; SQL injection yok; 4 kişinin çakışmadan paralel çalışması.
**Hedef-dışı:** GUI, gerçek ödeme, kurye sistemi, Maven/Gradle, dış kütüphane (MySQL JDBC jar hariç).
**Anti-hedefler (teknik olarak çalışsa bile başarısızlık):** demoda çökme; düz metin şifre; birleştirilmiş SQL; AI tarafından yazılmış README; 4 kişide farklı dosyalar.

## 3. Kısıtlar
- Build: **düz javac**, `lib/` içinde MySQL Connector/J jar'ı. Hash: **PBKDF2** (`javax.crypto`, JDK içinde, ek kütüphane yok).
- DB: `myuser@localhost`, şifre `1234`. Zorunlu uygulama kullanıcıları: `cust/cust` (Customer), `sell/sell` (Seller), `admin/admin` (Admin).
- Ürünler: 3 kategoride en az 15'er, toplam en az 45.
- Teslim zip'i: kaynak kod, Javadoc, `.sql` export (şema + veri), ≤8 dk video, **el yazması** README.md. Tüm dosyalar 4 kişide aynı olmalı.
- Tüm sınıf/metotlarda Javadoc (`@param`, `@return`, `@throws`).

## 4. Yaklaşımlar (değerlendirilenler)
| Konu | Seçenekler | Seçilen ve neden |
|---|---|---|
| Build | Maven · düz javac + lib/ | **javac**: asistanın ortamında yalnızca JDK yeterli, riski az |
| Hash | BCrypt (kütüphane) · PBKDF2 (JDK) | **PBKDF2**: ek bağımlılık yok, PDF izin veriyor |
| Hiyerarşi | Üç kardeş sınıf · Admin Seller altında · Customer tabanlı | **`User`(abstract) → `Customer` → `Seller`, `Customer` → `Admin`**: Seller ve Admin Customer işlemlerinin hepsini yapar (PDF rol tablosu) |
| Katmanlar | Menüde doğrudan SQL · DAO + Service + UI | **DAO + Service + UI**: sorumluluk ayrımı, demoda anlatması kolay |
| Undo | Her yerde ayrı kod · ortak Command + `action_log` | **Ortak mekanizma**: hesap ayarı ve Admin işlemi aynı altyapıyı kullanır |
| İş bölümü | PDF'e göre ilk öneri · yük dengeli son hali | **Aşağıdaki §9** (Kişi 4'ün yükü azaltıldı) |

## 5. Proje yapısı
```
<repo>/
  src/group13/
    Main.java
    model/    User (abstract), Customer, Seller, Admin, Product, CartItem, Order, OrderItem, Coupon (abstract), PercentCoupon, FixedCoupon, Rating, ActionLog
    dao/      UserDAO, ProductDAO, CartDAO, OrderDAO, CouponDAO, RatingDAO, ActionLogDAO
    service/  AuthService, ProductService, CartService, CheckoutService, CouponService, RatingService,
              StatsService, UndoManager
    ui/       ConsoleUI, ConsoleInput, MainMenu, CustomerMenu, SellerMenu, AdminMenu, ...
    util/     DatabaseConnection, PasswordHasher, InputValidator, Constants
  lib/        mysql-connector-j-<sürüm>.jar
  sql/        schema.sql, seed.sql (veya tek export.sql)
  docs/       superpowers/specs/, team/person-1..4.md
  build.bat   run.bat
```
Kök paket **`group13`** (grup numarasına göre). Alt paketler: `group13.model`, `group13.dao`, `group13.service`, `group13.ui`, `group13.util`; giriş sınıfı `group13.Main`. Grup başkanının reposunda farklı bir paket adı varsa onu kullanmak için tüm `package`/`import` satırlarının baştan aynı adla yazılması gerekir; sonradan değiştirmek zordur.

## 6. Veritabanı şeması (sözleşme – tüm tablolar `utf8mb4`)
- **users**(user_id PK AI, username UNIQUE, email UNIQUE, password_hash VARCHAR(255), name, surname, role ENUM('CUSTOMER','SELLER','ADMIN'), seller_status ENUM('NONE','PENDING','APPROVED','REJECTED') DEFAULT 'NONE', created_at)
- **products**(product_id PK AI, seller_id FK, name, category ENUM('HOME_FURNITURE','STATIONERY_OFFICE','ELECTRONICS'), price DECIMAL(10,2) ≥0 **KDV hariç**, product_condition ENUM('NEW','SECOND_HAND'), vat_rate DECIMAL(4,2), stock INT ≥0, avg_rating DECIMAL(3,2) DEFAULT 0, rating_count INT DEFAULT 0, created_at)
- **cart_items**(cart_item_id PK, user_id FK, product_id FK, quantity INT >0, UNIQUE(user_id, product_id))
- **coupons**(coupon_id PK, user_id FK, code UNIQUE, type ENUM('PERCENT','FIXED'), value DECIMAL(10,2), is_used BOOL DEFAULT 0, earned_order_id FK, created_at)
- **orders**(order_id PK, user_id FK, items_total, shipping_fee, discount, total, coupon_id FK NULL, payment_method DEFAULT 'COD', status DEFAULT 'DELIVERED', spin_available BOOL DEFAULT 1, created_at)
- **order_items**(order_item_id PK, order_id FK, product_id FK, seller_id FK, quantity, unit_price, vat_rate) — fiyat/KDV satın alma anının kopyası
- **ratings**(rating_id PK, user_id FK, product_id FK, score TINYINT 1..5, created_at, UNIQUE(user_id, product_id))
- **action_log**(log_id PK, actor_id FK, action_type, target_type, target_id, old_value TEXT, new_value TEXT, performed_at, undone BOOL DEFAULT 0)

JDBC URL: `jdbc:mysql://localhost:3306/<db>?useUnicode=true&characterEncoding=UTF-8&useSSL=false`.

## 7. Takım kararları (PDF'in gruplara bıraktığı yerler)
- **Fiyat:** `price` KDV hariç. Kalem toplamı = Σ price × (1 + vat_rate) × adet.
- **Kargo:** 49,90 TL; kupon öncesi KDV dahil kalem toplamı ≥ 500 TL ise ücretsiz. (`Constants`)
- **Toplam:** `total = kalem_toplamı − indirim + kargo`. İndirim kalem toplamını aşamaz.
- **Kupon:** sipariş başına en fazla 1 kupon; tek kullanımlık; sahibine özel; süresiz. Tür: PERCENT (%5/10/15/20) veya FIXED (25/50/75/100 TL). Her tamamlanan siparişte 1 çevirme hakkı (`orders.spin_available`), çark ağırlıklı rastgele seçer; kullanıcı hakkı sonra da kullanabilir.
- **Stok:** checkout tek DB transaction'ında; stok yetersizse tüm sipariş geri alınır (rollback), mesaj verilir.
- **Rating:** her puan 1–5 tam sayı; yalnızca o ürünü satın almış kullanıcı verebilir; bir müşteri bir ürüne tek puan verir (tekrar puanlarsa kendi eski puanı değişir). `avg_rating` = tüm müşterilerin puanlarının ortalaması, her puanda Kişi 3 tarafından yeniden hesaplanıp products'a **ham değer** olarak yazılır (örn. 3.91); Kişi 2 yalnızca okur. **Gösterim** en yakın yarım yıldıza yuvarlanır: `Math.round(ort * 2) / 2.0` (3.75 → 4.0, 3.91 → 4.0, 3.2 → 3.0); örnek `★★★★☆ 4.0 (11 değerlendirme)`, yarım için `★★★½☆ 3.5`. Sıralama ham ortalamaya göre yapılır. Gösterim yardımcı metodu `ConsoleUI.stars(double avg, int count)` (Kişi 1).
- **Seller kendi ürününü satın alamaz.**
- **Seller başvurusu:** Customer başvurur → `seller_status='PENDING'`. Admin onaylarsa `role='SELLER'`, `seller_status='APPROVED'`; reddederse `REJECTED` (yeniden başvurabilir).
- **Undo (ortak):** `UndoManager` + `action_log`; kullanıcı yalnızca **kendi** son işlemini geri alır; geri almadan önce e-/h onayı sorulur. Hesap ayarı geri alma: ad, soyad, e-posta, şifre (eski hash saklanır). Admin geri alma: seller onay/ret (eski rol ve durum döner). Seller'ın ürünü veya satışı varsa onay geri alınamaz, bilgilendirici mesaj verilir.
- **İstatistikler.** Seller: toplam ürün, toplam satılan adet, toplam gelir, en çok satan ürün, ortalama puan. Admin: kullanıcı/seller/ürün sayısı, toplam ciro, kategori bazında satış, en çok satan 5 ürün, bekleyen seller başvurusu.
- **Doğrulama:** e-posta regex; ad/soyad yalnızca harf (Türkçe dahil); şifre ≥6; fiyat > 0; stok ≥ 0; adet > 0. Her girişte "geri dön" seçeneği.

## 8. Ortak kurallar
1. SQL yalnızca `PreparedStatement` ile. Birleştirilmiş SQL yasak.
2. Girişler yalnızca `ConsoleInput` (`readInt`, `readDouble`, `readLine`, `readYesNo`) üzerinden; doğrudan `Scanner` yok. Hatalı girişte mesaj + tekrar, çökme yok.
3. Tüm menüler başlığı `ConsoleUI.header(user)` ile çizer (ad-soyad üstte).
4. Her sınıf/metot Javadoc'lu (`@param/@return/@throws`).
5. Her menü sınıfı `run(User)` ile çalışır; `MainMenu` rol seçip yönlendirir.
6. Git: `main`'e doğrudan push yok; `feature/kisiN-<konu>` dalı; küçük, sık commit; birleştirmeden önce çalıştır.
7. Konsol: UTF-8 (`chcp 65001`, `-Dfile.encoding=UTF-8`, `System.out` UTF-8 `PrintStream`).

## 9. İş bölümü (numaraya göre; isim ataması sonradan)
**Kişi 1 – Altyapı, Güvenlik, UI çekirdeği**
`schema.sql`, `seed.sql` (45 ürün, 3 kullanıcı + örnek sipariş/rating), `DatabaseConnection`, `PasswordHasher` (PBKDF2, rastgele salt), `AuthService` (login/register, e-posta doğrulama), `InputValidator`, `ConsoleInput`, `ConsoleUI` (renk, başlık, tablo, ASCII açılış/kapanış), hesap ayarları + `UndoManager`/`action_log` altyapısı, `build.bat`/`run.bat`, UTF-8 ayarları.
**Kişi 2 – Model, Ürün, Seller**
`User`/`Customer`/`Seller`/`Admin`/`Product` modelleri, `ProductDAO`/`ProductService` (listeleme, isim arama, alana göre artan/azalan sıralama), Seller ürün ekle/güncelle/sil (yalnız kendi ürünleri), seller satış geçmişi ve seller istatistikleri.
**Kişi 3 – Customer akışı**
Sepet ekle/çıkar, checkout (KDV, kargo, kupon, stok, COD, transaction), kupon çarkı, kupon kullanımı, rating, müşteri ve seller'ın **kendi alış geçmişi**.
**Kişi 4 – Admin, Entegrasyon, Teslim**
`AdminMenu` (seller onay/ret, kullanıcı ve ürün görüntüleme, sistem istatistikleri), Customer'ın seller'a başvuru akışı, Admin Undo (Kişi 1'in altyapısı), `Main`/`MainMenu` + rol yönlendirme + üst düzey çökme koruması, Javadoc çıktısı, video, son zip'in hazırlanması ve 4 kişiye dağıtımı.
**Herkes:** kendi kodunun Javadoc'u, kendi modülünün testi, README'nin kendi bölümü (**el ile**).

### Bağımlılık sırası
Kişi 1 şema + `DatabaseConnection` + `ConsoleInput/UI` stub'ları → Kişi 2 modeller → Kişi 3 ve 4 bunların üstüne. Bu yüzden **ilk adım** ortak iskelettir (paketler, boş sınıf imzaları, `schema.sql` taslağı).

## 10. Gereksinim → sahip izlenebilirliği
Login/register, hash, ad-soyad başlık, e-posta doğrulama, UTF-8, ASCII animasyon, renkli UI → K1 · Hesap ayarı + Undo → K1 · Roller/modeller, listele/ara/sırala, Seller CRUD, satış geçmişi, seller istatistik → K2 · Sepet, checkout, KDV/kargo/kupon, stok, COD, kupon kazanma/kullanma, rating, alış geçmişi → K3 · Seller başvurusu/onay-ret, Admin görüntüleme, sistem istatistikleri, Admin Undo, ana menü, çökme koruması, Javadoc, video, zip → K4 · 45 ürün + `cust/sell/admin` + `.sql` export → K1 · SQL injection koruması → herkes (§8.1).

## 11. Teslim edilecek dokümanlar (bu tasarımdan sonra)
1. `docs/team/person-1.md … person-4.md`: AI ajanına "ben Kişi N'im, buna göre başla" demek için bağlam dosyaları (rol, dokunulmayacak dosyalar, arayüz sözleşmeleri, sıra, kurallar).
2. Kısa yol haritası (tarihsiz, iş sırasına göre kontrol listesi).
3. README için yalnızca **madde listesi** (içeriği yazmak takımın işi).

## 12. Builder'a bırakılanlar
Sınıf iç tasarımı, menü metinleri ve renk paleti, çark animasyonunun biçimi, seed ürün adları/fiyatları, istatistik ekranlarının sütun düzeni, ek özellikler (bonus puan için).

## 13. Açık riskler
- Kişi 3'ün işi (checkout + kupon + rating) en bağımlı olandır; kupon çarkı gerekirse Kişi 1'e kaydırılır.
- Ortak iskelet geciktirilmemeli; diğer kişiler ona bağlı.
- Admin Undo'nun "ürün/satış var → geri alma yok" kuralı demoda açıklanmaya hazır olmalı.

## 14. OOP haritası (hocalar "kodda göster" diyecek)
| İlke | Kodda nerede |
|---|---|
| **Abstraction** | `User` soyut sınıf (soyut `getRoleName()`); `Coupon` soyut sınıf (soyut `calculateDiscount(double itemsTotal)`); `Undoable` ve `Menu` arayüzleri |
| **Inheritance** | `User` → `Customer` → `Seller`; `Customer` → `Admin`; `Coupon` → `PercentCoupon`, `FixedCoupon` |
| **Polymorphism** | `coupon.calculateDiscount(...)` tür bilmeden çağrılır (yüzdelik/sabit farklı hesaplar); `user.getRoleName()` override; `MainMenu` rol menüsünü `Menu.run(User)` ile çalıştırır; `toString()` override'ları |
| **Encapsulation** | `private` alanlar + getter/setter; setter'larda doğrulama (fiyat ≥ 0, stok ≥ 0, puan 1–5); `passwordHash` hiçbir `toString()`'de yazılmaz |

Her kişi kendi bölümü için "bu ilke kodumda nerede?" sorusuna 1 cümlelik cevap hazırlar. Model listesi buna göre: `Coupon` (abstract), `PercentCoupon`, `FixedCoupon`.

## 15. Kötü giriş test listesi (her modül teslimden önce uygular)
Sayı alanına harf · boş giriş (sadece Enter) · negatif sayı · sıfır · aşırı büyük sayı · çok uzun metin · yalnızca boşluk · Türkçe karakterler (`ığüşöçİĞÜŞÖÇ`) · SQL denemesi (`' OR 1=1 --`, `'; DROP TABLE users; --`) · geçersiz e-posta (`abc`, `a@b`) · var olan kullanıcı adı/e-posta ile kayıt · yanlış şifre (tekrar denenebilmeli) · menüde olmayan seçenek · Ctrl+D/EOF · DB kapalıyken açılış. Beklenen: anlaşılır mesaj + tekrar deneme, **çökme yok**.

## 16. Konsol stil rehberi
- Renkler: yeşil = başarı, kırmızı = hata, sarı = uyarı/bilgi, camgöbeği = başlık/çerçeve, beyaz = normal metin. Renk kodları yalnızca `ConsoleUI` içinde; başka sınıf ham ANSI yazmaz.
- Her menüde `0 = Geri` (ana menüde `0 = Çıkış`). Seçenekler numaralı, aynı hizada.
- Her ekranın üstü `ConsoleUI.header(user)` (ad-soyad ve rol).
- Tablolar: sabit sütun genişliği, para `0.00 TL`, yıldız `ConsoleUI.stars(...)`.
- Giriş istemleri biçimi açıkça yazar: `E-posta (örn. ad@site.com): `.
- Hata mesajı ne yanlış olduğunu ve nasıl düzeltileceğini söyler.

## 17. Öncelik listesi
**Zorunlu (PDF):** bu dokümandaki tüm modüller, 45 ürün, 3 kullanıcı, `.sql` export, Javadoc, video, README.
**Olmalı:** renkli ve tutarlı arayüz, ASCII animasyonlar, gerçekçi demo verisi, tam Javadoc, §15 listesinin geçmesi.
**Bonus (yalnızca zorunlular bitince):** sipariş fişi çıktısı, ürün detayında son yorum/puanlar, düşük stok uyarısı (seller), kupon son kullanma tarihi, "en çok satanlar" listesi.
