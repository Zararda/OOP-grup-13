# Takım Notu (Grup 13)

> **Bu repo ortak çalışma reposu değil.** Herkes bu klasördeki yönergeyi ve iskeleti kendi AI ajanına verir; amaç, 4 kişinin kodunun aynı yapıda ve aynı kurallarla yazılması. Asıl proje reposunu grup başkanı açar; kod oraya katkı olarak (kendi dalınızda) eklenir.

Önce oku: `docs/superpowers/specs/2026-12-03-ecommerce-design.md` (şema, kurallar, kararlar).
AI ajanına: "Bu dosyayı ve tasarım dokümanını oku. Ben Kişi N'im, yalnızca Kişi N bölümündekileri yazarım."

**Kurallar:** SQL sadece `PreparedStatement`. Klavye sadece `ConsoleInput`. Renk sadece `ConsoleUI`. Javadoc zorunlu. `main`'e doğrudan push yok, dal adı `feature/kisiN-konu`. Başkasının dosyasını düzenleme; ihtiyacın varsa o kişiden iste. Birleştirmeden önce `build.bat` hatasız çalışmalı. Kendi sabitlerini kendi sınıfına yaz (ortak `Constants` yok).

## Başlamadan önce (herkes, sırayla)
1. Grup başkanının reposunu klonla (adresi başkandan al), sonra `git checkout -b feature/kisiN-konu`. Bu referans repodaki iskelet (`src/`, `sql/`, `build.bat`, `run.bat`, `.gitignore`, `.gitattributes`, `docs/`) başkanın reposuna **bir kez** kopyalanır (başkan ya da Kişi 4); kimse kendi iskeletini ayrı oluşturmaz, yoksa kodlar birbirinden ayrışır.
2. `java -version` ve `javac -version`: ikisi de **11 veya üstü**, dördünüzde aynı ana sürüm. `javac` yoksa JDK kurulu değildir.
3. MySQL çalışıyor, `myuser` / `1234` ile bağlanılıyor. `sql/schema.sql` dosyasını çalıştır; veritabanı adı **`group13_ecommerce`**. `CREATE DATABASE` yetki hatası verirse veritabanını bir kez root ile oluştur.
4. MySQL Connector/J jar'ı `lib/` içinde olmalı (MySQL sürümüne uygun). Tek kişi koyup commit eder, diğerleri çeker.
5. `build.bat`, sonra `run.bat`. Başlıkta "Göktuğ Ateş", bir yıldız satırı ve bağlantı mesajı görünmeli. Renkler için **Windows Terminal** kullan, eski `cmd.exe` ham `[32m` yazabilir.

## Bilinen açık noktalar
- `build.bat` ve `schema.sql` henüz hiç denenmedi. Hata çıkarsa gruba yaz, ilk deneyen düzeltir.
- Seed verisi (45 ürün, `cust`/`sell`/`admin`, örnek sipariş/rating) yok; Kişi 1 yazacak. Şifre hash'leri `PasswordHasher`'dan gelmeli, düz metin olmaz.
- README'yi grup **elle** yazar (AI yazamaz). Gerekenler: grup no ve üyeler, proje açıklaması, ne yapıldı, kurulum, çalıştırma adımları.
- Paket adı `group13`. Değişecekse kodlar çoğalmadan, bugün karar verilmeli.
- Teslim zip'inde 4 kişinin dosyaları aynı olmalı; son zip'i Kişi 4 hazırlar.

## Kişi 1 – Altyapı, güvenlik, UI çekirdeği
Yaz: `sql/` (tam şema + 45 ürün + `cust/sell/admin` + örnek sipariş/rating, PBKDF2 hash'li), `PasswordHasher`, `AuthService`, `InputValidator`, `ConsoleUI` (animasyon, tablo), hesap ayarları + `UndoManager`/`action_log`.
Hazır iskelet: `DatabaseConnection`, `ConsoleInput`, `ConsoleUI`, `Menu`, `build.bat`, `run.bat`.

## Kişi 2 – Modeller, ürün, seller
Yaz: `User` ailesini tamamla (email, sellerStatus), `Product`, `ProductDAO`/`ProductService` (listele, isim ara, alana göre artan/azalan sırala), Seller ürün CRUD (yalnız kendi ürünleri), seller satış geçmişi ve istatistikleri.
Sunar: `ProductService.findById(int)`, `search(String name, SortField f, boolean asc)`.

## Kişi 3 – Sepet, sipariş, kupon, rating
Yaz: sepet, checkout (KDV, kargo, kupon, stok, COD, tek transaction), `Coupon` (abstract) + `PercentCoupon`/`FixedCoupon`, kupon çarkı, rating (ortalamayı `products.avg_rating`'e yazar), alış geçmişi.
Sunar: `OrderDAO.findByUser(int)`.

## Kişi 4 – Admin, ana menü, teslim
Yaz: `Main` (login/register ekranı + çökme koruması), `MainMenu` (rol → menü), `AdminMenu` (onay/ret, kullanıcı/ürün görüntüleme, sistem istatistikleri), seller başvurusu, Admin Undo, Javadoc çıktısı, video, son zip.

## Modüller arası metotlar
| Kimin | Metot | Kim çağırır |
|---|---|---|
| K1 | `DatabaseConnection.getConnection()` | herkes |
| K1 | `ConsoleInput.readInt/readDouble/readLine/readYesNo` | herkes |
| K1 | `ConsoleUI.header(User)`, `success/error/warn`, `stars` | herkes |
| K1 | `AuthService.login(...)`, `register(...)` | K4 |
| K1 | `UndoManager.record(...)`, `undoLast(User)` | K4 |
| K2 | `ProductService.findById`, `search` | K3, K4 |
| K3 | `OrderDAO.findByUser(int)` | K4 |

Menüler `Menu.run(User)` ile yazılır; `MainMenu` (K4) hepsini rolüne göre bağlar.
