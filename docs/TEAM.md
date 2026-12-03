# Takım Notu (Grup 13)

Önce oku: `docs/superpowers/specs/2026-12-03-ecommerce-design.md` (şema, kurallar, kararlar).
AI ajanına: "Bu dosyayı ve tasarım dokümanını oku. Ben Kişi N'im, yalnızca Kişi N bölümündekileri yazarım."

**Kurallar:** SQL sadece `PreparedStatement`. Klavye sadece `ConsoleInput`. Renk sadece `ConsoleUI`. Javadoc zorunlu. `main`'e doğrudan push yok, dal adı `feature/kisiN-konu`. Başkasının dosyasını düzenleme; ihtiyacın varsa o kişiden iste. Birleştirmeden önce `build.bat` hatasız çalışmalı. Kendi sabitlerini kendi sınıfına yaz (ortak `Constants` yok).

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
