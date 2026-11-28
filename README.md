# Лаб 11: Mutation testing — PIT-ээр тестийн чанараа хэмжих

- **Овог нэр:** Э.Номинзул
- **Оюутны код:** B242270082
- **Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

### Орчин (бүтэн гаралт: [`result/env.txt`](results/env.txt))

```
$ java -version
openjdk version "17.0.13" 2024-10-15
OpenJDK Runtime Environment Temurin-17.0.13+11 (build 17.0.13+11)
OpenJDK 64-Bit Server VM Temurin-17.0.13+11 (build 17.0.13+11, mixed mode, sharing)

$ mvn -version
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Java version: 17.0.13, vendor: Eclipse Adoptium
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

### Ажиллуулах

```bash
mvn clean verify                                              
mvn test-compile org.pitest:pitest-maven:mutationCoverage     
```

`src/main` доторх код Starter commit-оос хойш **өөрчлөгдөөгүй** — зөвхөн `src/test` засагдсан.

---

## 1. Эхний хэмжилт (Starter тестүүд)

Нотолгоо: [`results/mvn-verify-start.txt`](results/mvn-verify-start.txt), [`results/jacoco-start.csv`](results/jacoco-start.csv), [`results/pit-start.txt`](results/pit-start.txt)

**JaCoCo:** Line **25/25 (100%)**, Branch **38/41** (3 branch missed — бүгд `scholarship()`-д).

![JaCoCo start](images/jacoco-start.png)

**PIT (STRONGER):**

```
>> Line Coverage (for mutated classes only): 25/25 (100%)
>> Generated 63 mutations Killed 17 (27%)
>> Mutations with no coverage 0. Test strength 27%
```

![PIT start](images/pit-start.png)

**Ажиглалт:** Line coverage 100% боловч mutation coverage ердөө 27% (63-аас 17) байна — тестүүд код бүрийг *ажиллуулж* байгаа ч үр дүнг нь бараг *шалгахгүй* байна гэсэн үг. `assertNotNull`, `assertTrue(0 <= x <= 100)` маягийн сул assertion нь буруу утга буцаасан ч тэнцдэг тул 46 мутант амьд үлдсэн. Өөрөөр хэлбэл хамралт нь "аль мөр ажилласан"-ыг, mutation score нь "алдаа гарвал тест барих уу"-г хэмждэг.

---

## A. Амьд мутантуудын ангилал (Starter дээр 46 SURVIVED)

PIT-ийн мөр бүрийн тайлан (улаан = SURVIVED, ногоон = KILLED):

![PIT start detail](images/pit-start-detail.png)

| Мөр | Мутаци (PIT-ийн тайлбар) | Тоо | Ангилал | Үндэслэл | Арга хэмжээ |
|---|---|---|---|---|---|
| 20 | changed conditional boundary (`score < 0` → `<= 0`, `score > 100` → `>= 100`) | 2 | Тест дутуу | 0 ба 100 оноо зөв дүн буцаах ёстой байтал мутант exception шиднэ — зан төлөв өөрчлөгддөг ч 0, 100-г тестлээгүй. | B2: `letterGrade(0)="F"`, `letterGrade(100)="A"` |
| 23, 24, 25, 26 | changed conditional boundary (`>= 90/80/70/60` → `>`) | 4 | Тест дутуу | 90, 80, 70, 60 яг заагт дүн нэг шат буурна — зан төлөв өөрчлөгддөг ч заагийн утга тестлэгдээгүй. | B2: 90/89.99, 80/79.99, 70/69.99, 60/59.99 |
| 23, 24, 25, 26 | removed conditional — replaced comparison check with true / with false | 8 | Тест дутуу (сул assertion) | Буруу үсгэн дүн буцаадаг ч `assertNotNull` ямар ч String-ийг зөвшөөрнө. | B1: `assertEquals("A", …)` гэх мэт яг утга |
| 23–27 | replaced return value with "" for `letterGrade` | 5 | Тест дутуу (сул assertion) | `""` нь null биш тул `assertNotNull` тэнцэнэ, гэхдээ спецификацид "A".."F" байх ёстой. | B1: яг үсгэн дүнгийн assertEquals |
| 36 | Changed switch default to be first case | 1 | Тест дутуу (сул assertion) | Голчийн утга өөрчлөгдөнө, гэвч `0 ≤ g ≤ 4` муж шалгалт үүнийг барихгүй. | B1: `gpa({40}) == 0.0` яг утга |
| 38, 40 | Replaced double addition with subtraction (`total += 3`, `total += 1`) | 2 | Тест дутуу (сул assertion) | B, D дүн хасах утга өгч голч өөрчлөгдөнө, гэвч муж шалгалт тэнцэнэ (жишээ нь (4−3)/2 = 0.5 ∈ [0,4]). | B1: `gpa({95,85}) == 3.5`, `gpa({75,65}) == 1.5` |
| 44 | replaced double return with 0.0d for `gpa` | 1 | Тест дутуу (сул assertion) | 0.0 нь [0,4] мужид багтдаг тул барихгүй. | B1: яг голчийн assertEquals |
| 48 | changed conditional boundary (`gpa < 0` → `<= 0`, `credits < 0` → `<= 0`) | 2 | Тест дутуу | gpa = 0 эсвэл credits = 0 хүчинтэй оролт байтал мутант exception шиднэ; эдгээр хязгаарыг тестлээгүй. | B2: `scholarship(0.0, 0, false) = 0`, `scholarship(3.0, 0, false) = 50` |
| 48 | removed conditional — replaced comparison check with true | 1 | Тест дутуу | Оролтын шалгалтын нэг нөхцөл унтарч хязгаараас гадуурх утга (сөрөг gpa) exception шидэхгүй болно; сөрөг gpa-гийн тест байгаагүй. | B2: `scholarship(-0.01, 10)` шиднэ |
| 51 | removed conditional — replaced equality check with true / with false (`hasViolation`) | 2 | Тест дутуу (сул assertion) | "Үргэлж 0" эсвэл "зөрчлийг үл тоох" болж өөрчлөгдөнө, гэвч 0..100 муж шалгалт хоёуланг нь зөвшөөрнө. | B1: `scholarship(4.0, 20, true) == 0` + `scholarship(3.9,16,false) == 100` |
| 52 | changed conditional boundary (`gpa >= 3.8` → `>`, `credits >= 15` → `>`) | 2 | Тест дутуу | 3.8/15 яг заагт 100 биш 70 буцаана — заагийн тест байхгүй. | B2: (3.8,15)=100, (3.79,15)=70, (3.8,14)=70 |
| 52 | removed conditional — replaced comparison check with true (×2) / with false (×2) | 4 | Тест дутуу | `&&`-ийн нэг талыг тогтмол болгоход өөр хувь буцаана; "нэг нөхцөл л үнэн" хослол тестлэгдээгүй, assertion сул. | B1 + B2: (3.5,16)=70, (3.9,13)=70 |
| 52 | replaced int return with 0 for `scholarship` | 1 | Тест дутуу (сул assertion) | 100-ийн оронд 0 буцаах нь 0..100 мужид багтана. | B1: `assertEquals(100, …)` |
| 53 | changed conditional boundary (`gpa >= 3.4` → `>`, `credits >= 12` → `>`) | 2 | Тест дутуу | 3.4/12 заагт 70 биш 50 буцаана. | B2: (3.4,12)=70, (3.39,12)=50, (3.4,11)=50 |
| 53 | removed conditional — replaced comparison check with true (×2) / with false (×2) | 4 | Тест дутуу | `&&`-ийн нэг тал тогтмол болж 70/50 солигдоно; хослол тестлэгдээгүй. | B1 + B2: (3.1,13)=50, (3.5,5)=50 |
| 53 | replaced int return with 0 | 1 | Тест дутуу (сул assertion) | 70-ийн оронд 0 нь мужид багтана. | B1: `assertEquals(70, …)` |
| 54 | changed conditional boundary (`gpa >= 3.0` → `>`) | 1 | Тест дутуу | gpa = 3.0 үед 50 биш 0 буцаана. | B2: (3.0,0)=50, (2.99,20)=0 |
| 54 | removed conditional — replaced comparison check with true / with false | 2 | Тест дутуу (сул assertion) | 50/0 солигдоно, муж шалгалт барихгүй. | B1: яг хувийн assertEquals |
| 54 | replaced int return with 0 | 1 | Тест дутуу (сул assertion) | 50-ийн оронд 0 нь мужид багтана. | B1: `assertEquals(50, …)` |
| | **Нийт** | **46** | **46 тест дутуу, 0 equivalent** | | |

**Equivalent мутант:** Энэ 63 мутантаас нэг нь ч equivalent биш — бүгдийг нь доорх B хэсгийн тестээр алж чадсан нь (63/63) үүнийг баталж байна. Жишээ нь 36-р мөрийн `switch` мутантыг эхэндээ equivalent гэж сэжиглэж болох байсан ч `gpa({40}) == 0.0` гэсэн яг утгын шалгалт түүнийг алсан.

---

## B. Тестүүдийг хүчтэй болгох

### B1 — Assertion-уудыг яг утгын болгосон

Оролтууд нь Starter-тай **ижил**, зөвхөн шалгалт өөрчлөгдсөн:

| Өмнө (сул) | Дараа (хүчтэй) |
|---|---|
| `assertNotNull(calc.letterGrade(95))` | `assertEquals("A", calc.letterGrade(95))` (B, C, D, F мөн адил) |
| `assertTrue(g1 >= 0 && g1 <= 4)` | `assertEquals(3.5, calc.gpa({95, 85}), 1e-9)`, `1.5`, `0.0` |
| `assertTrue(s1 >= 0 && s1 <= 100)` | `assertEquals(100, …)`, `70`, `50`, `0`, `0` |

```
>> Generated 63 mutations Killed 45 (71%)      (results/pit-B1.txt)
```

![PIT B1](images/pit-B1.png)

B1-ийн дараа үлдсэн 18 мутант бүгд **зааг утга** (boundary) болон `&&`-ийн **нэг талыг** тогтмол болгосон мутантууд — оролт нь заагаас хол байсан тул яг утга шалгасан ч барихгүй.

### B2 — Зааг утгын тестүүд нэмсэн

- `letterGrade`: 100, 90/89.99, 80/79.99, 70/69.99, 60/59.99, 0 + хүчинтэй мужийн яг гадна −0.01, 100.01
- `gpa`: switch-ийн үсгэн дүн бүрийг дангаар (A=4, B=3, C=2, D=1, F=0), бүх дүн хамт (= 2.0), заагийн оноонууд, 101 оноо шиднэ
- `scholarship`: 3.8/15 (100), 3.79/15 ба 3.8/14 (70), 3.4/12 (70), 3.39/12 ба 3.4/11 (50), 3.0 (50), 2.99 (0); оролтын хязгаар gpa 0 ба 4, credits 0; `&&`-ийн зөвхөн нэг тал үнэн 4 хослол; зөрчилтэй үед үргэлж 0; −0.01, 4.01, credits −1 шиднэ

```
>> Generated 63 mutations Killed 63 (100%)     (results/pit-B2.txt)
>> Mutations with no coverage 0. Test strength 100%
```

### Хэмжилтийн явц

| Хэмжилт | Тестийн тоо | Line coverage | Killed / Generated | Mutation coverage | Нотолгоо |
|---|---|---|---|---|---|
| Эхлэл (Starter) | 6 | 25/25 (100%) | 17 / 63 | **27%** | `results/pit-start.txt` |
| B1 (яг утгын assertion) | 6 | 25/25 (100%) | 45 / 63 | **71%** | `results/pit-B1.txt` |
| B2 (зааг утгууд) — эцсийн | 44 | 25/25 (100%) | 63 / 63 | **100%** | `results/pit-B2.txt` |

Line coverage гурван хэмжилтэд **ижил 100%** байхад mutation coverage 27% → 71% → 100% болж өссөн.

Эцсийн PIT тайлан:

![PIT final](images/pit-final.png)

Эцсийн JaCoCo: [`results/jacoco-final.csv`](results/jacoco-final.csv), [`results/mvn-verify-final.txt`](results/mvn-verify-final.txt) — Line 25/25, Branch **41/41** (эхэнд 38/41 байсан).

![JaCoCo final](images/jacoco-final.png)

---

## C. Гараар нэг мутант — PIT-гүйгээр

### Гар мутаци: `gpa >= 3.8` → `gpa > 3.8`

`scholarship()`-ийн 52-р мөрийг гараар өөрчилж `mvn test` ажиллуулсан ([`results/mvn-test-manual-mutant.txt`](results/mvn-test-manual-mutant.txt)):

```
[ERROR] Tests run: 44, Failures: 1, Errors: 0, Skipped: 0
[ERROR] mn.edu.must.sqat.ScholarshipCalculatorTest.scholarship_boundaries(double, int, int)[1] <<< FAILURE!
org.opentest4j.AssertionFailedError: expected: <100> but was: <70>
[ERROR]   ScholarshipCalculatorTest.scholarship_boundaries:142 expected: <100> but was: <70>
[INFO] BUILD FAILURE
```

- **Унасан тест:** `scholarship_boundaries[1]` — оролт `(3.8, 15, false)`, хүлээгдэж буй 100, мутант 70 буцаасан.
- Starter-ийн тестүүд энэ мутантыг барихгүй байсан (3.9 ашигладаг, муж л шалгадаг), B2-ийн заагийн тест барьсан.
- Дараа нь кодыг буцааж сэргээсэн — мутацитай код commit хийгдээгүй (`src/main` Starter-тай ижил).

### Өөрийн зохиосон equivalent мутант: `scores.length == 0` → `scores.length <= 0`

`gpa()`-ийн 31-р мөрийг `if (scores == null || scores.length <= 0)` болгож бүх 44 тестийг ажиллуулахад **бүгд тэнцсэн** ([`results/mvn-test-equivalent-mutant.txt`](results/mvn-test-equivalent-mutant.txt): `Tests run: 44, Failures: 0`). Java-д массивын урт хэзээ ч сөрөг байж чадахгүй тул `length <= 0` ба `length == 0` нь ямар ч оролтод яг ижил үр дүн өгнө. Зан төлөв огт өөрчлөгддөггүй тул ямар ч тест — хичнээн хүчтэй байсан ч — энэ мутантыг алж чадахгүй; иймээс үүнийг equivalent гэж үзэж mutation score-оос хасах нь зөв.

---

## Дүгнэлт

Code coverage нь тестийн явцад кодын аль мөр, салаа *ажилласныг* хэмждэг бол mutation score нь кодонд алдаа оруулахад тестүүд үүнийг *барьж чадах эсэхийг* хэмждэг. Энэ лабд Line coverage эхнээсээ 100% байсан ч mutation score ердөө 27% байсан нь хамралт өндөр байх нь тест сайн гэсэн үг биш болохыг харуулсан. Ялгаа нь assertion-д байсан: `assertNotNull`, муж шалгасан `assertTrue` нь буруу утгыг ч зөвшөөрдөг тул 46 мутант амьд үлдсэн. Assertion-уудыг яг утгын болгоход (B1) score 71% болж, зааг утгын тестүүд нэмэхэд (B2) 100% хүрсэн — хамралт энэ бүх хугацаанд өөрчлөгдөөгүй. AI-гаар тест бичүүлэхэд AI ихэвчлэн "код ажилладаг эсэх"-ийг шалгадаг, хамралт өндөр боловч assertion нь сул эсвэл заагийн утгыг алгассан тест үүсгэх магадлалтай. Мөн AI кодын одоогийн зан төлөвийг "зөв" гэж үзэн тест бичдэг тул спецификацитай зөрчилдсөн алдааг ч батлах эрсдэлтэй. Тиймээс AI-ийн бичсэн тестийг хамралтаар бус mutation score-оор шалгаж, амьд үлдсэн мутант бүрийг тест дутуу эсвэл equivalent гэж ангилж байж л тестийн чанарт итгэж болно.

---

## Файлын бүтэц

```
.
├── pom.xml                         # JUnit 5 + JaCoCo + PIT (STRONGER)
├── src/main/.../ScholarshipCalculator.java       # өөрчлөгдөөгүй (Starter-тай ижил)
├── src/test/.../ScholarshipCalculatorTest.java   # хүчтэй болгосон тестүүд (44)
├── results/
│   ├── env.txt                         # java -version, mvn -version
│   ├── mvn-verify-start.txt            # Starter тестийн mvn clean verify
│   ├── jacoco-start.csv                # Starter: Line 25/25, Branch 38/41
│   ├── pit-start.txt                   # PIT эхлэл: 17/63 (27%)
│   ├── pit-B1.txt                      # PIT B1-ийн дараа: 45/63 (71%)
│   ├── pit-B2.txt                      # PIT эцсийн: 63/63 (100%)
│   ├── mvn-verify-final.txt            # эцсийн тестийн mvn clean verify
│   ├── jacoco-final.csv                # эцсийн: Line 25/25, Branch 41/41
│   ├── mvn-test-manual-mutant.txt      # C: gpa > 3.8 гар мутаци (1 тест унав)
│   └── mvn-test-equivalent-mutant.txt  # C: equivalent мутант (бүх тест тэнцэв)
└── images/
    ├── jacoco-start.png, pit-start.png, pit-start-detail.png
    ├── pit-B1.png
    └── pit-final.png, jacoco-final.png
```
