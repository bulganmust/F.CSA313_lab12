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
