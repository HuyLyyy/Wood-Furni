# Kiem tra ho so / Thu muc Database — Bản xuất dữ liệu MongoDB

**Nguồn:** `mongodb://localhost:27017/woodfurni`
**Ngày xuất:** 21/12/2026
**Công cụ:** script `export_database.js` (MongoDB Node driver có sẵn trong `woodfurni/database/sample-data/node_modules`)

## Các file JSON

| File | Collection | Số document |
|---|---|---:|
| `users.json` | users | 6 |
| `products.json` | products | 15 |
| `categories.json` | categories | 5 |
| `materials.json` | materials | 5 |
| `inventories.json` | inventories | 15 |
| `inventory_histories.json` | inventory_histories | 0 |
| `orders.json` | orders | 3 |
| `payments.json` | payments | 3 |
| `promotions.json` | promotions | 2 |
| `reviews.json` | reviews | 2 |
| `carts.json` | carts | 0 |
| `shippingdistances.json` | shippingdistances | 0 |
| `notifications.json` | notifications | 3 |

Mỗi file có dạng:

```json
{
  "collection": "users",
  "count": 6,
  "exportedAt": "...",
  "documents": [ ... ]
}
```

Lưu ý: đây là dữ liệu **local (seed)**, không phải dữ liệu production trên Render. Các collection rỗng vẫn được xuất để đủ bộ schema.

## Chạy lại khi cần

```powershell
cd C:\Users\Huy\kltn-woodfurni
node "Kiem tra ho so\Thu muc Database\export_database.js"
```

Hoặc đổi nguồn sang DB khác:

```powershell
$env:MONGODB_URI = "mongodb://localhost:27017"
$env:MONGODB_DATABASE = "woodfurni"
node "Kiem tra ho so\Thu muc Database\export_database.js"
```

## ⚠️ Dữ liệu nhạy cảm

`users.json` chứa `passwordHash` (BCrypt) và `email` thật của tài khoản seed. Không đăng các file này lên GitHub / tài liệu công khai nếu không cần thiết.

## GridFS

DB local hiện **không có** bucket GridFS (`fs.files` / `fs.chunks`), nên không có file minh chứng Excel nào để xuất. Nếu chạy trên môi trường có GridFS, xuất thêm:

```powershell
mongosh "mongodb://localhost:27017/woodfurni" --eval "db.getCollection('fs.files').find().toArray()"
```
