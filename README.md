# Лаборатори №12 — Загварт суурилсан тест ба мини Model Checker

**Оюутан:** Ж.Булган
**Оюутны код:** B232270062
**Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест
**Он:** 2026

## 1. Ажлын орчин

### Java хувилбар

Команд: `java -version`

```text
openjdk version "17.0.20.1" 2026-08-18
OpenJDK Runtime Environment (build 17.0.20.1+1-1-26.04-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.20.1+1-1-26.04-Ubuntu, mixed mode, sharing)
```

### Maven хувилбар

Команд: `mvn -version`

```text
Apache Maven 3.9.12
Maven home: /usr/share/maven
Java version: 17.0.20.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "6.18.33.1-microsoft-standard-wsl2", arch: "amd64", family: "unix"
```

## 2. Лабораторийн зорилго

Бохь зарагч машины төгсгөлөг төлөвийн машин (FSM)-ийг загварчилж, шилжилтийн 100 хувийн хамралттай тест боловсруулах, bounded model checker ашиглан инвариантуудыг шалгах, илэрсэн алдааг регресс тестээр баталгаажуулж засах.

## A. Төгсгөлөг төлөвийн машин (FSM)

### A.1. Төлөвүүд

| Төлөв | Тайлбар |
|---|---|
| IDLE | Бохь байгаа, зоос оруулаагүй |
| READY | Зоос оруулсан, бохь авахад бэлэн |
| SOLD_OUT | Бохь дууссан |

### A.2. Event-үүд

- insertCoin()
- ejectCoin()
- turnCrank()
- refill(n)

### A.3. Mermaid FSM диаграм

```mermaid
stateDiagram-v2
    direction TB

    [*] --> IDLE : constructor [n > 0]
    [*] --> SOLD_OUT : constructor [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true, true
    IDLE --> IDLE : ejectCoin / false
    IDLE --> IDLE : turnCrank / false
    IDLE --> IDLE : refill [n > 0] / gumballs+=n, true

    READY --> READY : insertCoin / false
    READY --> IDLE : ejectCoin / hasCoin=false, true
    READY --> IDLE : turnCrank [gumballs > 1] / dispense, hasCoin=false, true
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / dispense, hasCoin=false, true
    READY --> READY : refill [n > 0] / gumballs+=n, true

    SOLD_OUT --> SOLD_OUT : insertCoin / false
    SOLD_OUT --> SOLD_OUT : ejectCoin / false
    SOLD_OUT --> SOLD_OUT : turnCrank / false
    SOLD_OUT --> IDLE : refill [n > 0] / gumballs+=n, true

    note right of READY
        refill(n <= 0):
        Бүх төлөвт false буцаана.
        Төлөв болон өгөгдөл өөрчлөгдөхгүй.
    end note
```

### A.4. Шилжилтийн тоо

| Төлөв | Шилжилтийн тоо |
|---|---:|
| IDLE | 4 |
| READY | 5 |
| SOLD_OUT | 4 |
| Нийт | 13 |
| Эхлэлийн шилжилт | 2 |

READY төлөвийн turnCrank үйлдэл нь бохины үлдэгдлээс хамаарч хоёр өөр шилжилттэй.

refill(n <= 0) нь бүх төлөвт false буцааж, төлөв болон өгөгдлийг өөрчлөхгүй.

### A.5. Инвариантууд

| ID | Инвариант | Тайлбар |
|---|---|---|
| I1 | gumballs >= 0 | Бохины үлдэгдэл сөрөг байж болохгүй |
| I2 | (state == SOLD_OUT) == (gumballs == 0) | Бохь дууссан үед зөвхөн SOLD_OUT төлөвт байна |
| I3 | hasCoin == (state == READY) | Зоостой байх нь READY төлөвтэй эквивалент |

FSM загварыг starter кодын толгой хэсэгт өгсөн спецификаци болон инвариантуудад үндэслэн боловсруулсан.

## B. Загварт суурилсан шилжилтийн тест

### B.1. Шилжилтийн хүснэгт

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| S1 | Эхлэл | constructor | n > 0 | IDLE | `initialPositiveToIdle` |
| S2 | Эхлэл | constructor | n == 0 | SOLD_OUT | `initialZeroToSoldOut` |
| T1 | IDLE | insertCoin | — | READY | `idleInsertCoinToReady` |
| T2 | IDLE | ejectCoin | — | IDLE | `idleEjectCoinStaysIdle` |
| T3 | IDLE | turnCrank | — | IDLE | `idleTurnCrankStaysIdle` |
| T4 | IDLE | refill | n > 0 | IDLE | `idleRefillStaysIdle` |
| T5 | READY | insertCoin | — | READY | `readyInsertCoinStaysReady` |
| T6 | READY | ejectCoin | — | IDLE | `readyEjectCoinToIdle` |
| T7 | READY | turnCrank | gumballs > 1 | IDLE | `readyTurnCrankToIdle` |
| T8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `readyTurnCrankToSoldOut` |
| T9 | READY | refill | n > 0 | READY | `readyRefillStaysReady` |
| T10 | SOLD_OUT | insertCoin | — | SOLD_OUT | `soldOutInsertCoinStaysSoldOut` |
| T11 | SOLD_OUT | ejectCoin | — | SOLD_OUT | `soldOutEjectCoinStaysSoldOut` |
| T12 | SOLD_OUT | turnCrank | — | SOLD_OUT | `soldOutTurnCrankStaysSoldOut` |
| T13 | SOLD_OUT | refill | n > 0 | IDLE | `soldOutRefillToIdle` |

### B.2. Нэмэлт guard тестүүд

| ID | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| G1 | IDLE | refill | n <= 0 | IDLE | `idleInvalidRefill` |
| G2 | READY | refill | n <= 0 | READY | `readyInvalidRefill` |
| G3 | SOLD_OUT | refill | n <= 0 | SOLD_OUT | `soldOutInvalidRefill` |

Нэмэлт тест бүр refill(0), refill(-1) үйлдлийг шалгана.
Бүх тохиолдолд false буцааж, төлөв, зоос, үлдэгдэл болон dispensed утга өөрчлөгдөхгүй байх ёстой.

### B.3. Тестийн ажиллуулалт

Команд:

```bash
mvn clean test 2>&1 | tee results/mvn-test-B.txt
```

Бодит үр дүн:

```text
Tests run: 18, Failures: 1, Errors: 0, Skipped: 0
BUILD FAILURE
```

| Үзүүлэлт | Үр дүн |
|---|---:|
| Үндсэн шилжилт | 13/13 |
| Шилжилтийн хамралт | 100% |
| Эхлэлийн шилжилт | 2/2 |
| Нэмэлт guard тест | 3 |
| Нийт тест | 18 |
| Амжилттай тест | 17 |
| Унасан тест | 1 |
| Errors | 0 |
| Skipped | 0 |

Нотолгоо: [results/mvn-test-B.txt](results/mvn-test-B.txt)

### B.4. Илэрсэн алдаа

Унасан тест: `readyTurnCrankToSoldOut`

Унасан assertion:

```java
assertFalse(m.hasCoin());
```

Бодит гаралт:

```text
GumballMachineTest.readyTurnCrankToSoldOut:108
expected: <false> but was: <true>
```

Нэг бохьтой машинд зоос оруулж, бариул эргүүлэхэд
машин SOLD_OUT төлөвт шилжсэн боловч hasCoin нь true
хэвээр үлдсэн. Энэ нь I3 инвариантыг зөрчсөн.

### B.5. Тест юу баталсан, юу баталж чадаагүй вэ?

Загварт тодорхойлсон 13 үндсэн шилжилт бүгд тестээр
гүйцэтгэгдэж, 100 хувийн шилжилтийн хамралт хангагдсан.
READY-ээс SOLD_OUT руу шилжих үед hasCoin утгыг шалгасан
assertion нь I3 инвариантын зөрчлийг илрүүлсэн.
Гэхдээ шилжилтийн 100 хувийн хамралт нь бүх боломжит
үйлдлийн дараалалд инвариантууд биелэхийг батлахгүй.

Starter эх кодыг энэ шатанд өөрчлөөгүй бөгөөд
алдаатай тестийн гаралтыг нотолгоо болгон хадгалсан.
