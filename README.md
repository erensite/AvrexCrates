# 🧰 AvrexCrates v1.0.0

Animasyonlu, hologramlı ve tamamen config'den ayarlanabilir kasa plugin'i!

📦 **Kasalar**
Bloğu, anahtarı, içeriği ve çıkma şansları `crates/*.yml` dosyasından değiştirilir.

🔑 **Anahtar**
Fiziksel veya sanal anahtar. ItemsAdder / Nexo / Oraxen özel eşyaları desteklenir.

🎬 **Animasyon + Hologram**
Seçilebilir, hızlı/yavaş dönme ve anında açılış animasyonları, ses ve partikül efektleri, kasa üzerinde hologram.

⌨️ **Komutlar**
• /kasa: Kasa menüsü
• /kasa ac <kasa>: Kasayı açar
• /anahtar ver/al/bak: Anahtar yönetimi
• /kasadm: Yönetim menüsü (yetkili)

⚙️ **Gereksinimler**
Paper, Java 21. Vault, ItemsAdder, Nexo, Oraxen opsiyoneldir.

📌 **Sürüm Bilgisi**
Hedeflenen sürümler: 1.21.1 – 1.21.11

**NOT** İlk projemdir.

---

## 📦 Kurulum

1. `AvrexCrates-1.0.0.jar` dosyasını `plugins/` klasörüne at.
2. Sunucuyu başlat → `plugins/AvrexCrates/` altında `config.yml`, `crates/` (3 örnek kasa), `data.yml` ve `placed.yml` oluşur.
3. Bir kasayı yere koymak için: bloğa bakıp `/kasadm yerlestir standart` yaz.
4. Anahtar vermek için: `/anahtar ver <oyuncu> standart 3`

## 📁 Kasa dosyası örneği

```yaml
id: "standart"
display-name: "&a&lStandart Kasa"
enabled: true
block-material: "CHEST"          # kasanın bloğu
animation: "hizli-donme"         # secilebilir | hizli-donme | yavas-donme | tek-atama
money-cost: 0.0                  # Vault ile ücret (0 = ücretsiz)
cooldown-seconds: 0              # tekrar açma beklemesi
required-keys: 1                 # gerekli anahtar adedi

key:
  type: "fiziksel"               # fiziksel | sanal
  display-name: "&aStandart Anahtar"
  material: "TRIPWIRE_HOOK"
  itemsadder: ""                 # ItemsAdder id (varsa)
  nexo: ""
  oraxen: ""

hologram:
  enabled: true
  lines:
    - "&a&l%crate%"
    - "&7Acmak icin tikla"

preview-menu:
  title: "&aStandart Kasa - Oduller"
  size: 45
  filler-material: "GRAY_STAINED_GLASS_PANE"

rewards:
  elmas:
    display-name: "&bElmas"
    chance: 5.0                  # çıkma şansı (yüzde)
    material: "DIAMOND"
    amount: 5
    itemsadder: ""               # özel eşya id
    commands:                    # (opsiyonel) konsol komutları
      - "eco give %player% 1000"
    broadcast: false             # true = nadir ödül duyurusu
```

## 🔑 Yetkiler

| Yetki | Açıklama |
|---|---|
| `avrexcrates.use` | Kasaları kullanır (varsayılan: herkes) |
| `avrexcrates.open` | Kasa açar |
| `avrexcrates.preview` | Önizlemeyi görür |
| `avrexcrates.key.give` | Anahtar verir/ayarlar (OP) |
| `avrexcrates.key.take` | Anahtar alır (OP) |
| `avrexcrates.key.reset` | Anahtar sıfırlar (OP) |
| `avrexcrates.admin` | Tüm yönetim (OP) |
| `avrexcrates.*` | Hepsi (OP) |
| `avrexcrates.crate.<id>` | Belirli kasayı açma (opsiyonel) |

## 🛠️ Derleme

Gerekenler: **Java 21 + Maven**

```bash
mvn clean package
# çıktı: target/AvrexCrates-1.0.0.jar
```
