# AvrexCrates

AvrexCrates 1.0.0 Paper eklentisinin, sağlanan `AvrexCrates-1.0.jar` derlemesinden CFR 0.152 kullanılarak geri oluşturulmuş Java kaynakları ve kaynak yapılandırmaları.

> **Önemli:** Bu depo orijinal geliştirici kaynaklarının kopyası değildir. `.java` dosyaları derlenmiş bytecode’dan decompile edilmiştir; yorumlar, biçimlendirme ve bazı derleyiciye özgü ayrıntılar orijinal halleriyle korunmamış olabilir. Derleme ve çalışma doğrulaması yapılmamıştır.

## İçerik

- `src/main/java`: `com.avrex.crates` eklenti sınıfları
- `src/main/resources`: `plugin.yml`, `config.yml` ve kasa yapılandırmaları
- `pom.xml`: JAR içindeki Maven proje tanımından çıkarılmış dosya

## Gerekli ortam

POM dosyasına göre Java 21 ve Maven gerekir. Eklenti Paper API 1.21.4 ile derlenmek üzere tanımlanmıştır; Paper ve Vault API bağımlılıkları `provided` kapsamındadır.

## Derleme

```bash
mvn package
```

## Lisans ve kaynak hakları

JAR’da lisans metni bulunmadığından bu depoya bir lisans eklenmemiştir. Bu yayın, orijinal kodun telif veya lisans durumuna ilişkin bir iddia oluşturmaz. Gerekli hak ve izinleri doğrulayın.
