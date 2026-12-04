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

## B. Шилжилтийн тестүүд

| № | Эх төлөв | Үйлдэл | Нөхцөл | Очих төлөв | Тестийн метод |
| --- | --- | --- | --- | --- | --- |
| Э1 | Эхлэл | `new GumballMachine(n)` | `n > 0` | IDLE | `startsIdleWithStock` |
| Э2 | Эхлэл | `new GumballMachine(n)` | `n == 0` | SOLD_OUT | `startsSoldOutWithNoStock` |
| 1 | IDLE | `insertCoin` | — | READY | `idleInsertCoinMakesReady` |
| 2 | IDLE | `ejectCoin` | — | IDLE | `idleEjectCoinIsIgnored` |
| 3 | IDLE | `turnCrank` | — | IDLE | `idleTurnCrankIsIgnored` |
| 4 | IDLE | `refill(n)` | `n > 0` | IDLE | `idleRefillAddsStock` |
| 5 | READY | `insertCoin` | — | READY | `readyInsertCoinIsRejected` |
| 6 | READY | `ejectCoin` | — | IDLE | `readyEjectCoinReturnsToIdle` |
| 7 | READY | `turnCrank` | `gumballs > 1` | IDLE | `readyTurnCrankWithStockReturnsToIdle` |
| 8 | READY | `turnCrank` | `gumballs == 1` | SOLD_OUT | `readyTurnCrankOnLastGumballMakesSoldOut` |
| 9 | READY | `refill(n)` | `n > 0` | READY | `readyRefillAddsStockAndStaysReady` |
| 10 | SOLD_OUT | `insertCoin` | — | SOLD_OUT | `soldOutInsertCoinIsRejected` |
| 11 | SOLD_OUT | `ejectCoin` | — | SOLD_OUT | `soldOutEjectCoinIsIgnored` |
| 12 | SOLD_OUT | `turnCrank` | — | SOLD_OUT | `soldOutTurnCrankIsIgnored` |
| 13 | SOLD_OUT | `refill(n)` | `n > 0` | IDLE | `soldOutRefillRestoresIdle` |
| Нэмэлт | Дурын төлөв | `refill(n)` | `n <= 0` | Өөрчлөлтгүй | `nonPositiveRefillLeavesEveryStateUnchanged` |

[`mvn clean test` гаралт](results/mvn-test-B.txt) · `Tests run: 16, Failures: 0, Errors: 0, Skipped: 0` · `BUILD SUCCESS`

Сонгосон оролтуудад 13 шилжилт бүрийн очих төлөв, буцаах утга, бохины үлдэгдэл болон гаргасан тоо загвартай таарсан. Эхлэлийн хоёр нөхцөл болон буруу хэмжээгээр нөөц нэмэх дүрмийг мөн шалгасан. Үйлдлүүдийн бусад дараалалд эдгээр үр дүн давтагдах эсэх, эсвэл шилжилт бүрийн дараа бүх инвариант биелэх эсэхийг энэ ажиллуулалт батлахгүй.

## C. Хязгаарлагдмал гүнтэй бүрэн хайлт

`ExplorerTest` нь 0, 1, 3 ширхэг бохьтой эхлэл бүрд `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)` үйлдлээр үүсэх 0–5 урттай бүх дарааллыг шинэ машин дээр ажиллуулсан. Дараалал бүрийн төгсгөлд I1 (`gumballs >= 0`), I2 (`SOLD_OUT` байх нь нөөц 0 байхтай дүйцнэ), I3 (`hasCoin` үнэн байх нь `READY` төлөвтэй дүйцнэ) нөхцөлийг шалгасан. Гүнийг өсөх дарааллаар шалгасан тул эхний зөрчил хамгийн богино бөгөөд зөрчил олдсон ч хайлт дуустал үргэлжилсэн. Хоосон дарааллыг оруулахад нийт `(4⁰ + 4¹ + 4² + 4³ + 4⁴ + 4⁵) × 3 = 4095` гүйцэтгэл болсон.

[`mvn test -Dtest=ExplorerTest` гаралт](results/checker-bug.txt) · `Tests run: 1, Failures: 1, Errors: 0, Skipped: 0` · `BUILD FAILURE`

```text
Checked sequences: 4095
Violating sequences: 196
Shortest counterexample: initial=1, events=[insertCoin, turnCrank], invariants=[I3]
```

Эхний нөөц 1 байхад `insertCoin` → `turnCrank` гэсэн хоёр алхмын дараа машин `SOLD_OUT` төлөвт орсон ч `hasCoin` үнэн хэвээр үлдэж I3 зөрчсөн. B хэсгийн `readyTurnCrankOnLastGumballMakesSoldOut` тест яг энэ дарааллыг туулсан. Тэр тест `true` буцаасан эсэх, `SOLD_OUT` төлөв, үлдэгдэл 0, гаргасан бохь 1 болсон эсэхийг шалгасан тул `hasCoin`-ийн зөрчлийг илрүүлээгүй.

## D. Регресс тест ба засвар

### D1. Засварын өмнөх регресс

`dispensingLastGumballConsumesCoin` тест эхний нөөц 1 байх машиныг үүсгэж, `insertCoin` → `turnCrank` дарааллыг давтсан. Машин `SOLD_OUT` төлөвт шилжсэн боловч `assertFalse(machine.hasCoin())` шалгалтад хүлээсэн утга `false`, бодит утга `true` байсан.

[`mvn test -Dtest=GumballMachineTest` гаралт](results/mvn-test-regression-red.txt) · `Tests run: 17, Failures: 1, Errors: 0, Skipped: 0` · `BUILD FAILURE`

### D2. Зоосыг зарцуулж, I3-ыг сэргээсэн нь

`turnCrank()` бохь амжилттай гаргасан бүрд зоос зарцуулагдана. Тиймээс `hasCoin = false` оноолтыг үлдэгдлээс хамаарах салааллын өмнө шилжүүлсэн. Ингэснээр `READY`-гээс `IDLE` руу болон `SOLD_OUT` руу шилжихэд хоёуланд нь зоос үлдэхгүй.

```diff
diff --git a/src/main/java/mn/edu/must/sqat/GumballMachine.java b/src/main/java/mn/edu/must/sqat/GumballMachine.java
index f43ac6d..4372a2e 100644
--- a/src/main/java/mn/edu/must/sqat/GumballMachine.java
+++ b/src/main/java/mn/edu/must/sqat/GumballMachine.java
@@ -60,8 +60,8 @@ public class GumballMachine {
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

[`mvn test -Dtest=ExplorerTest` гаралт](results/checker-clean.txt) · `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0` · `BUILD SUCCESS`

```text
Checked sequences: 4095
Violating sequences: 0
```

[`mvn clean test` гаралт](results/mvn-test-final.txt) · `Tests run: 18, Failures: 0, Errors: 0, Skipped: 0` · `BUILD SUCCESS`

Эцсийн ажиллуулалтад `GumballMachineTest`-ийн 17 тест бүгд тэнцэж, D1-д унасан `dispensingLastGumballConsumesCoin` тест ногоон болсон.

«Гүн 5 хүртэл зөрчилгүй» гэдэг нь шалгасан хүрээнд I1–I3 биелснийг харуулна. Энэ дүн нь 5-аас урт дараалал, эхний нөөцийн өөр утга, `refill(2)`-оос өөр оролтод програм алдаагүй байх баталгаа болохгүй. Мөн checker үйлдлийн буцаах утга болон гаргасан бохины тоог инвариантаар шалгаагүй.

## Дүгнэлт

FSM-ээс тест гаргахад шилжилт, нөхцөл тус бүрд ямар оролт өгч, ямар үр дүн хүлээхийг тодорхойлсон. Ингэснээр шилжилт бүрийн буцаах утга, очих төлөв, бохины тоог тусад нь шалгаж чадсан. Инвариант шалгалт нь өгөгдсөн хүрээний бүх дарааллын төгсгөлд төлөв ба өгөгдөл хоорондоо нийцэж байгаа эсэхийг шалгасан. Энэ хайлт шилжилтийн тестээр туулсан боловч шалгаагүй I3 зөрчлийг олж, хамгийн богино дарааллыг регресс тест болгох боломж өгсөн. TLA+ хэлээр эх төлөвүүд, шилжилтүүд, инвариантуудыг Java хэрэгжүүлэлтээс тусдаа математик загвараар тодорхойлж болно. TLC нь боломжит төлөвийн олонлог нь төгсгөлөг загварт хүрч болох төлөвүүдийг шавхан шалгах замаар C хэсгийн баталгаажуулалтыг илүү том загварт өргөтгөнө. Тэр шалгалтын дүн загварт хамаарах тул Java хэрэгжүүлэлт загварын дагуу ажиллаж буй эсэхийг тестүүдээр мөн шалгана. [TLA+ ба TLC-ийн албан ёсны тайлбар](https://lamport.azurewebsites.net/tla/tools.html)
