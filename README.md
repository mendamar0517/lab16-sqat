# Лаб 16 — Эцсийн нэгтгэсэн даалгавар

F.CSA313 Программ хангамжийн чанарын баталгаа ба тест (2026 намар)

- **Оюутан:** О.Мэнд-Амар
- **Оюутны код:** B232270001
- **GitHub:** [mendamar0517](https://github.com/mendamar0517)
- **Review:** ганцаарчилсан self-review

### Орчин (`results/versions.txt`)

```text
openjdk version "17.0.19" 2026-04-21
OpenJDK Runtime Environment Homebrew (build 17.0.19+0)
OpenJDK 64-Bit Server VM Homebrew (build 17.0.19+0, mixed mode, sharing)
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
Maven home: /opt/homebrew/Cellar/maven/3.9.16/libexec
Java version: 17.0.19, vendor: Homebrew, runtime: /opt/homebrew/Cellar/openjdk@17/17.0.19/libexec/openjdk.jdk/Contents/Home
Default locale: en_MN, platform encoding: UTF-8
OS name: "mac os x", version: "27.2.1", arch: "aarch64", family: "mac"
```

Кино театрын тасалбарын үнийн логик (`TicketPricing`) — спецификацитай, гэхдээ хэрэгжүүлэлтэд хэд хэдэн алдаа нуугдсан байсан.

## Командууд

```bash
mvn -B verify                                                  # 3 хаалга: Checkstyle + тест + хамралт (80%)
mvn -B test-compile org.pitest:pitest-maven:mutationCoverage   # тайлан: target/pit-reports/index.html
```

## 0. Эхлэлийн байдал: ногоон, 100% хамралт — гэхдээ алдаатай

Эхлэлийн 8 тест, хамралт, mutation score (`results/mvn-verify-start.txt`, `results/jacoco-start.csv`, `results/pit-start.txt`):

```text
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
[INFO] All coverage checks have been met.
[INFO] BUILD SUCCESS

jacoco-start.csv:
GROUP,PACKAGE,CLASS,INSTRUCTION_MISSED,INSTRUCTION_COVERED,BRANCH_MISSED,BRANCH_COVERED,LINE_MISSED,LINE_COVERED,COMPLEXITY_MISSED,COMPLEXITY_COVERED,METHOD_MISSED,METHOD_COVERED
lab16-final,mn.edu.must.sqat,TicketPricing,0,61,1,15,0,18,1,10,0,3

>> Line Coverage (for mutated classes only): 18/18 (100%)
>> Generated 31 mutations Killed 23 (74%)
>> Mutations with no coverage 0. Test strength 74%
```

8 тест бүгд ногоон, мөрийн хамралт 18/18 байсан ч 31 мутантаас 8 нь амьд үлдсэн бөгөөд кодод 3 алдаа байсан.

## 1. Тест дизайн

Спецификаци (`TicketPricing.java`-гийн Javadoc)-аас тестээс өмнө бөглөсөн: **[test-design.md](test-design.md)** — basePrice-д 6 EP анги (E1–E6), finalPrice-д 6 нэмэлт анги (F1–F6), 8 BVA зааг (-1/0, 5/6, 17/18, 64/65, 120/121, groupSize 0/1 ба 9/10, weekend), 22 тестийн төлөвлөгөө (T1–T22). Энэ файл тестийн commit-оос өмнө тусдаа commit-оор орсон (`docs: EP/BVA test design from specification`).

## 2. Репо ба хамгаалагдсан main

`main` дээрх ruleset (Active): Require a pull request (approvals 0, ганцаарчилсан), Require status checks — `build` (up to date), Block force pushes, Bypass list хоосон. Шууд push татгалзсан (`results/direct-push-rejected.txt`):

```text
remote: error: GH013: Repository rule violations found for refs/heads/main.
remote: Review all repository rules at https://github.com/mendamar0517/lab16-sqat/rules?ref=refs%2Fheads%2Fmain
remote: - Changes must be made through a pull request.
remote: - Required status check "build" is expected.
 ! [remote rejected] main -> main (push declined due to repository rule violations)
error: failed to push some refs to 'https://github.com/mendamar0517/lab16-sqat.git'
```

## 3. PR #1 — тестүүд алдааг илчилж, засагдав

- **PR #1:** https://github.com/mendamar0517/lab16-sqat/pull/1
- test-design.md-ийн төлөвлөгөөг `@ParameterizedTest` + `@CsvSource`/`@ValueSource` ашиглан 22 тест болгосон; эхлэлийн 8 тестийг регресс болгож хадгалсан (нийт 30).
- Засваргүй код дээр 7 тест улаан (`results/mvn-test-red.txt`):

```text
[ERROR] Tests run: 30, Failures: 7, Errors: 0, Skipped: 0, Time elapsed: 0.100 s <<< FAILURE! -- in mn.edu.must.sqat.TicketPricingTest
[ERROR]   TicketPricingTest.basePriceAtBoundaries:89 basePrice(6) ==> expected: <5000> but was: <0>
[ERROR]   TicketPricingTest.basePriceAtBoundaries:89 basePrice(65) ==> expected: <4000> but was: <10000>
[ERROR]   TicketPricingTest.finalPriceCombinations:113 finalPrice(30, true, 1) ==> expected: <12000> but was: <10500>
[ERROR]   TicketPricingTest.finalPriceCombinations:113 finalPrice(30, true, 10) ==> expected: <10200> but was: <8925>
[ERROR]   TicketPricingTest.finalPriceCombinations:113 finalPrice(12, true, 1) ==> expected: <6000> but was: <5250>
[ERROR]   TicketPricingTest.finalPriceCombinations:113 finalPrice(70, true, 10) ==> expected: <4080> but was: <3570>
[ERROR]   TicketPricingTest.finalPriceCombinations:113 finalPrice(6, false, 1) ==> expected: <5000> but was: <0>
[ERROR] Tests run: 30, Failures: 7, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

### Алдааны хүснэгт

| Алдаа № | Мөр / код | Спецификаци юу гэдэг | Тест яаж барив | Төрөл |
|---|---|---|---|---|
| 1 | `basePrice`: `if (age <= 6) { return 0; }` | 0–5 нас үнэгүй, 6–17 нас 5000 | `basePriceAtBoundaries` — `basePrice(6) ==> expected: <5000> but was: <0>`; мөн `finalPriceCombinations` — `finalPrice(6, false, 1) ==> expected: <5000> but was: <0>` | Зааг (off-by-one, 5/6) |
| 2 | `basePrice`: `if (age > 65) { return 4000; }` | 65–120 нас 4000 | `basePriceAtBoundaries` — `basePrice(65) ==> expected: <4000> but was: <10000>` | Зааг (`>` ба `>=`, 64/65) |
| 3 | `finalPrice`: `price = price + price / 20;` | weekend бол суурь үнэ дээр **20%** нэмэгдэл | `finalPriceCombinations` — `finalPrice(30, true, 1) ==> expected: <12000> but was: <10500>` (мөн `(30, true, 10)`, `(12, true, 1)`, `(70, true, 10)`) | Тогтмол (`/ 20` = 5%) |

Унасан 7 тест 3 өөр алдаанаас үүдэлтэй: алдаа 1 — 2 тест, алдаа 2 — 1 тест, алдаа 3 — 4 тест.

### Засвар (зөвхөн `src/main`, алдаа бүрд нэг commit)

| Commit | Өөрчлөлт | Үлдсэн улаан тест |
|---|---|---|
| `fix(#1)` | `age <= 6` → `age <= 5` | 5 |
| `fix(#2)` | `age > 65` → `age >= 65` | 4 |
| `fix(#3)` | `price + price / 20` → `price * 120 / 100` | 0 |

PR-ын Checks-д commit бүрийн дүн улаанаас ногоон болсон түүхээр хадгалагдсан. Засварын дараах `mvn -B clean verify` (`results/mvn-verify-fixed.txt`):

```text
[INFO] You have 0 Checkstyle violations.
[INFO] Tests run: 30, Failures: 0, Errors: 0, Skipped: 0
[INFO] All coverage checks have been met.
[INFO] BUILD SUCCESS
```

### Self-review (PR #1, inline сэтгэгдлүүд)

| # | Мөр | Checklist-ийн чиглэл | Олдвор | Шийдвэр |
|---|---|---|---|---|
| R1 | `TicketPricingTest.java` — `weekendCostsMore`-ийн `assertTrue(... > ...)` | 2. Тестүүд | Зөвхөн чиглэлийг шалгадаг сул assert; 5%-ийн алдаатай код дээр ч ногоон байсан. | Зассан: T12 (`30, true, 1, 12000`) яг утгыг шалгана; эхлэлийн тестийг регресс болгож хадгалсан. |
| R2 | `TicketPricing.java` — `price = price * 120 / 100;` | 1. Зөв байдал | int overflow болон бүхэл хуваалтын таслалт 20%-ийг өөрчлөх эсэх. | Шалгасан, өөрчлөлтгүй: хамгийн их үржвэр 1 200 000; бүх суурь үнэ 5-д хуваагддаг тул таслалтгүй. |
| R3 | `TicketPricing.java` — `if (age >= 65) {` | 3. Уншигдах байдал | Заагууд ба үнэ magic number хэлбэртэй. | Энэ PR-д няцаасан: алдааны засварыг хамгийн бага өөрчлөлттэй байлгав. |

## 4. PR #2 — mutation testing (PIT)

- **PR #2:** https://github.com/mendamar0517/lab16-sqat/pull/2

| Хэмжилт | Үе шат | Generated | Killed | Score |
|---|---|---|---|---|
| `pit-start.txt` | Эхлэлийн 8 тест, алдаатай код | 31 | 23 | 74% |
| `pit-before.txt` | PR #1-ийн дараа (30 тест, зассан код) | 31 | 31 | 100% |
| `pit-after.txt` | PR #2-ын дараа (36 тест) | 31 | 31 | 100% |

`results/pit-before.txt`:

```text
>> Line Coverage (for mutated classes only): 18/18 (100%)
>> Generated 31 mutations Killed 31 (100%)
>> Mutations with no coverage 0. Test strength 100%
>> Ran 113 tests (3.65 tests per mutation)
```

`results/pit-after.txt`:

```text
>> Line Coverage (for mutated classes only): 18/18 (100%)
>> Generated 31 mutations Killed 31 (100%)
>> Mutations with no coverage 0. Test strength 100%
>> Ran 127 tests (4.1 tests per mutation)
```

### Алагдсан мутантуудын тайлбар

Эхлэлийн 8 амьд мутантыг `pit-start.txt`-ийн mutator бүрийн тоо (ConditionalsBoundary 5, RemoveConditional ORDER_ELSE 1, ORDER_IF 1, Math 1) ба эхлэлийн тестүүдийн оролтоор тодорхойлов. Бүгдийг нь PR #1-ийн зааг тестүүд алсан:

| # | Мутант (эхлэлийн кодод) | Яагаад амьд үлдсэн | PR #1-ийн аль тест алав |
|---|---|---|---|
| M1 | `age < 0` → `age <= 0` | 0 насыг шалгасан тест байгаагүй | `basePriceAtBoundaries` (0 → 0) |
| M2 | `age > 120` → `age >= 120` | 120 насыг шалгаагүй | `basePriceAtBoundaries` (120 → 4000) |
| M3 | `age <= 6` → `age < 6` (засварын дараа `age <= 5` → `age < 5`) | 5, 6 насыг шалгаагүй | `basePriceAtBoundaries` (5 → 0) |
| M4 | `age <= 17` → `age < 17` | 17 насыг шалгаагүй | `basePriceAtBoundaries` (17 → 5000) |
| M5 | `age > 65` → `age >= 65` (засварын дараа `age >= 65` → `age > 65`) | 65 насыг шалгаагүй | `basePriceAtBoundaries` (65 → 4000) |
| M6 | `age > 120` нөхцөлийг үргэлж худал болгох | 120-оос дээш насыг шалгаагүй | `basePriceOutOfRangeThrows` (121) |
| M7 | `groupSize >= 10` нөхцөлийг үргэлж үнэн болгох | Ганц тестийн хоёр тал хоёулаа хөнгөлөгдөж `>` харьцаа хэвээр үлддэг | `finalPriceCombinations` (`30, false, 1` → 10000; `30, false, 9` → 10000) |
| M8 | нэмэгдлийн `/` → `*` | `weekendCostsMore` зөвхөн "их эсэх"-ийг шалгадаг | `finalPriceCombinations` (`30, true, 1` → 12000 яг утга) |

Ийм учраас PR #2-ын эхэнд амьд мутант үлдээгүй (`pit-before.txt`: 31/31). Шинээр алах мутант байхгүй тул PR #2-т спецификацийн **шинж чанарын (invariant) тестүүд** нэмсэн: үнэ хэзээ ч сөрөг биш; бүлгийн хөнгөлөлт үнийг хэзээ ч өсгөхгүй; амралтын өдөр ажлын өдрөөс хэзээ ч хямд биш; 10 ба түүнээс дээш бүлэгт хөнгөлөлт ижил — бүгдийг 0–120 насны бүх утгаар шалгана. Score 100% хэвээр (31/31). Эдгээр тестийг алдаатай код дээр ажиллуулахад бүгд ногоон гарсан — өөрөөр хэлбэл 3 алдааны алийг нь ч барихгүй байсан нь шинж чанарын тест нь яг утгыг шалгадаг зааг тестийг орлож чадахгүйг харуулсан.

## Дүгнэлт

Эхлэлийн 8 тест ангиудын дунд утгыг (3, 12, 30, 70 нас) л шалгадаг байсан тул мөрийн хамралт 100% байсан ч гурван алдааны алийг нь ч илрүүлээгүй. Хоёр алдаа (6 нас, 65 нас) яг ангийн зааг дээр байсан бөгөөд тэдгээрийг зөвхөн BVA-гийн зааг утгын тестүүд барьсан. Гурав дахь алдаа (5% нэмэгдэл) тогтмолын алдаа байсан бөгөөд эхлэлийн `weekendCostsMore` нь "үнэ өссөн эсэх"-ийг л шалгадаг сул assert тул түүнийг өнгөрөөсөн; спецификациас тооцсон яг утгатай тест (12000) л барьсан. Хамралт нь "аль мөр ажилласныг", харин mutation score нь "тест өөрчлөлтийг илрүүлж чадах эсэхийг" хэмждэг — эхэнд хамралт 100% байхад score 74% байсан нь энэ ялгааг тоогоор харуулсан. Амьд үлдсэн 8 мутантын 5 нь заагийн (`<=` ↔ `<`) мутант байсан нь тестүүд заагийг огт шалгадаггүйг шууд зааж байсан. PR #1-ийн зааг тестүүд нэмэгдсэний дараа бүх 31 мутант үхсэн тул PIT нь EP/BVA дизайн бүрэн болсныг баталгаажуулсан. PR #2-ын шинж чанарын тестүүд хэрэгтэй хамгаалалт боловч алдаатай код дээр ногоон байсан нь тодорхой утгын oracle-гүй тест сул байдгийг харуулсан. Git workflow нь процессыг баримтжуулсан: дизайн тестээс өмнө, улаан тест засвараас өмнө орсон нь commit түүх болон PR-ын Checks-ээс харагдана. Бодит ажилд би энэ урсгалыг шинэ функц бүрт хэрэглэнэ: спецификациас EP/BVA хүснэгт гаргаж тестээ эхэлж бичих, CI-д хамралтын хаалгатай байлгах, гол модулиудад үе үе PIT ажиллуулж тестийн сохор цэгийг хайх.

## Review

PR бүрийг `review-checklist.md`-ээр шалгасан.
