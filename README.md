# Лаборатори №12 — Загварт суурилсан тест ба мини model checker

**Овог, нэр** — Г. Үлэмж

**Оюутны код** — B232270805

**Хичээл** — F.CSA313, Программ хангамжийн чанарын баталгаа ба тест

```text
$ java -version
openjdk version "17.0.21.1" 2026-11-17
OpenJDK Runtime Environment (build 17.0.21.1+2)
OpenJDK 64-Bit Server VM (build 17.0.21.1+2, mixed mode, sharing)

$ mvn -version
Apache Maven 3.9.11 (3e54c93a704957b63ee3494413a2b544fd3d825b)
Maven home: /home/jmlu/LptpSecretBase/test_and_quality/lab012/.lab12-tools/apache-maven-3.9.11
Java version: 17.0.21.1, vendor: Arch Linux, runtime: /usr/lib/jvm/java-17-openjdk
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "7.3.6-arch1-2", arch: "amd64", family: "unix"
```

## A. Төгсгөлөг төлөвийн машин

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / зоос авна (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / нөөцийг нэмнэ (true)

    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана (true)
    READY --> IDLE : turnCrank [gumballs > 1] / нэг бохь гаргана (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / сүүлийн бохийг гаргана (true)
    READY --> READY : refill(n) [n > 0] / нөөцийг нэмнэ (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / нөөцийг нэмнэ (true)
```

Диаграмд 13 үйлдлийн шилжилт болон байгуулагчийн 2 эхлэлийн шилжилт орсон. Дурын төлөвт `refill(n)`-ийн `n <= 0` нөхцөлд машин хэвээр үлдэж, `false` буцаана. Энэ дүрэм 13 шилжилтийн тоонд тусдаа нэмэгдэхгүй.
