# Лаб 11: Mutation testing — PIT-ээр тестийн чанараа хэмжих

- **Овог нэр:** Э.Номинзул
- **Оюутны код:** `<ОЮУТНЫ_КОД>`
- **Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

### Орчин (бүтэн гаралт: [`results/env.txt`](results/env.txt))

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
mvn clean verify                                              # тест + JaCoCo (target/site/jacoco/index.html)
mvn test-compile org.pitest:pitest-maven:mutationCoverage     # PIT (target/pit-reports/index.html)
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
