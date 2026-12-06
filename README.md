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

## C. Bounded Model Checker

### C.1. Checker-ийн хэрэгжүүлэлт

`ExplorerTest.java` файлд JUnit 5 ашиглан
bounded model checker хэрэгжүүлсэн.

Шалгах үйлдлүүд:

- insertCoin()
- ejectCoin()
- turnCrank()
- refill(2)

Эхний бохины тоо: 0, 1, 3.

Iterative deepening аргаар гүнийг 0-ээс 5 хүртэл
өсгөж, тухайн гүн дэх бүх боломжит дарааллыг
рекурсээр үүсгэсэн.

Дараалал бүрд шинэ GumballMachine объект үүсгэж,
үйлдлүүдийг дарааллаар гүйцэтгэсний дараа
I1, I2, I3 инвариантуудыг шалгасан.

Зөрчил илэрсэн ч хайлтыг зогсоохгүй.
Эхний зөрчлийг хамгийн богино сөрөг жишээ
болгон хадгалж, бүх зөрчилтэй дарааллыг тоолсон.

### C.2. Дарааллын тооцоо

| Гүн | Дараалал | 3 эхлэлтэй |
|---:|---:|---:|
| 0 | 1 | 3 |
| 1 | 4 | 12 |
| 2 | 16 | 48 |
| 3 | 64 | 192 |
| 4 | 256 | 768 |
| 5 | 1024 | 3072 |
| Нийт | 1365 | 4095 |

Нийт = 3 × (1 + 4 + 16 + 64 + 256 + 1024) = 4095.

Хоосон дарааллыг мөн шалгалтад хамруулсан.

### C.3. Засварын өмнөх бодит үр дүн

Команд:

```bash
mvn test -Dtest=ExplorerTest 2>&1 | tee results/checker-bug.txt
```

Гаралт:

```text
=== BOUNDED MODEL CHECKER ===
Maximum depth: 5
Checked sequences: 4095
Violating sequences: 196
Shortest counterexample:
Initial gumballs: 1
Sequence: [insertCoin, turnCrank]
Depth: 2
Violated invariants: [I3]
Final state: SOLD_OUT
Gumballs: 0
Has coin: true
Dispensed: 1
```

```text
Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
BUILD FAILURE
```

| Үзүүлэлт | Үр дүн |
|---|---:|
| Хамгийн их гүн | 5 |
| Шалгасан дараалал | 4095 |
| Зөрчилгүй дараалал | 3899 |
| Зөрчилтэй дараалал | 196 |
| Зөрчилтэй дарааллын хувь | 4.79% |
| Хамгийн богино сөрөг жишээний урт | 2 |

Нотолгоо: [results/checker-bug.txt](results/checker-bug.txt)

### C.4. Хамгийн богино сөрөг жишээ

Эхний бохины тоо: 1.

Дараалал: insertCoin() → turnCrank().

| Алхам | Үйлдэл | Төлөв | Gumballs | HasCoin | Dispensed |
|---:|---|---|---:|---|---:|
| 0 | Constructor | IDLE | 1 | false | 0 |
| 1 | insertCoin() | READY | 1 | true | 0 |
| 2 | turnCrank() | SOLD_OUT | 0 | true | 1 |

Сүүлийн алхамд SOLD_OUT төлөвт шилжсэн боловч
hasCoin нь true хэвээр үлдсэн.

Иймээс I3 буюу hasCoin == (state == READY)
инвариант зөрчигдсөн.

Гүн 0 болон 1-д зөрчил илрээгүй.
Гүнийг өсгөж хайсан тул 2 үйлдэлтэй уг дараалал
хамгийн богино сөрөг жишээ мөн.

### C.5. B болон C хэсгийн харьцуулалт

B хэсгийн readyTurnCrankToSoldOut тестийн
assertFalse(m.hasCoin()) assertion уг алдааг
аль хэдийн илрүүлсэн.

Model checker мөн ижил алдааг автоматаар илрүүлж,
хамгийн богино сөрөг жишээг гаргасан.

B хэсэгт 13 үндсэн шилжилтийг тусгайлан сонгож
тестэлсэн бол C хэсэгт тодорхойлсон 4 үйлдлийн
0-5 урттай бүх дарааллыг шалгасан.

Ингэснээр ганц сонгосон тестээр хязгаарлагдахгүй,
196 дарааллын эцсийн төлөвт инвариант зөрчигдөж
байгааг тогтоосон.

Бүх богино prefix нь тусдаа дараалал болж шалгагдсан.
Starter эх кодыг энэ шатанд өөрчлөөгүй.

## D. Алдаа засах ба дахин баталгаажуулах

### D.1. Регресс тест — RED

Model checker-ийн олсон хамгийн богино сөрөг жишээг
GumballMachineTest.java файлд тусдаа JUnit тест болгон нэмсэн.

Тестийн нэр: `regressionLastGumballClearsCoin`

Эхний бохины тоо: 1.

Үйлдлийн дараалал: insertCoin() → turnCrank().

Тест нь SOLD_OUT төлөв, бохины үлдэгдэл 0,
dispensed утга 1 болон hasCoin=false байхыг шалгана.

Алдаа засахаас өмнө ажиллуулсан команд:

```bash
mvn test -Dtest=GumballMachineTest 2>&1 | tee results/mvn-test-regression-red.txt
```

Бодит үр дүн:

```text
Tests run: 19, Failures: 2, Errors: 0, Skipped: 0
BUILD FAILURE
```

Унасан тестүүд:

1. readyTurnCrankToSoldOut
2. regressionLastGumballClearsCoin

Регресс тестийн алдааны мэдээлэл:

```text
I3: SOLD_OUT must not retain a coin
expected: <false> but was: <true>
```

| Үзүүлэлт | Үр дүн |
|---|---:|
| Нийт тест | 19 |
| Амжилттай | 17 |
| Унасан | 2 |
| Errors | 0 |
| Skipped | 0 |

Нотолгоо: [results/mvn-test-regression-red.txt](results/mvn-test-regression-red.txt)

Регресс тест нь алдааг засахаас өмнө унаж байгааг
баталгаажуулсан. Энэ шатанд src/main доторх
starter эх кодыг өөрчлөөгүй.
