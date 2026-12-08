# Versões usadas (compatíveis entre si)

| Peça | Versão |
|---|---|
| Gradle (instalado pela ação do GitHub) | 8.9 |
| Android Gradle Plugin (AGP) | 8.7.3 |
| Kotlin | 2.0.21 |
| Plugin do compilador Compose | 2.0.21 (sempre igual ao Kotlin) |
| Compose BOM | 2024.10.01 (Compose 1.7, Material 3 1.3) |
| Activity Compose | 1.9.3 |
| Navigation Compose | 2.8.4 |
| Lifecycle | 2.8.7 |
| Core KTX | 1.15.0 |
| JDK | 17 |
| compileSdk / targetSdk / minSdk | 35 / 35 / 24 |

## Regras para não partir nada
- Todas as versões estão num único sítio: `gradle/libs.versions.toml`.
- O Gradle é definido em `.github/workflows/build-apk.yml` (`gradle-version`).
- AGP 8.7 exige Gradle 8.9 ou superior e JDK 17.
- Kotlin e o plugin Compose têm de ter sempre o mesmo número de versão.
- Não mudes versões por tua conta: pede-me e eu valido a combinação.
- Não usamos o ficheiro "gradle wrapper": o GitHub instala o Gradle por nós.
