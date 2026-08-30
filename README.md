# SyncHealth

App de saúde/fitness nativo Android (Kotlin) com **dois deployables independentes** — phone e Wear OS — sincronizados **somente via Bluetooth Low Energy (BLE GATT)**.

## Stack

| Camada | Tecnologias |
|--------|-------------|
| Protocol | Kotlin Serialization, Coroutines — contrato wire BLE |
| App (phone) | Jetpack Compose, MVVM, Koin, Room, BLE GATT client |
| Wear | Wear Compose, Health Services, sensores, BLE GATT server |
| JDK | **21** (todos os projetos) |

## Arquitetura

Três projetos Gradle **independentes** (cada um com seu próprio `gradlew`), no estilo [VirtualBank](../VirtualBank/):

| Projeto | Papel | Analogia VirtualBank |
|---------|-------|----------------------|
| [SyncHealthProtocol](SyncHealthProtocol/) | Modelos, `SyncEvent`, UUIDs, codec JSON | OpenAPI / contrato da API |
| [SyncHealthApp](SyncHealthApp/) | Client GATT, gráficos, metas, GPS | VirtualBankApp |
| [SyncHealthWear](SyncHealthWear/) | Server GATT, sensores, treino ativo | VirtualBankBackend (lado servidor) |

App e Wear **não dependem um do outro em compile-time** — apenas do protocolo via `includeBuild("../SyncHealthProtocol")`. A comunicação runtime é **exclusivamente BLE**.

Organização interna de cada app: **feature-first + MVVM + DIP + IoC (Koin)**.

## Pré-requisitos

- JDK 21
- Android Studio
- Dispositivo/emulador phone + relógio Wear OS (para testar sync BLE)

## SyncHealthProtocol

```bash
cd SyncHealthProtocol
./gradlew test
```

Contrato wire compartilhado — veja [README](SyncHealthProtocol/README.md).

## SyncHealthApp (phone)

```bash
cd SyncHealthApp
./gradlew :app:testDebugUnitTest
# ./gradlew :app:assembleDebug
```

Client BLE, Room, gráficos e GPS opcional — veja [README](SyncHealthApp/README.md).

## SyncHealthWear

```bash
cd SyncHealthWear
./gradlew :app:compileDebugKotlin
# ./gradlew :app:assembleDebug
```

Server BLE, sensores e treino ativo — veja [README](SyncHealthWear/README.md).

## CI (GitHub Actions)

A cada push, **3 workflows em paralelo**:

| Workflow | Projeto | Comando |
|----------|---------|---------|
| `synchealth-protocol-ci.yml` | SyncHealthProtocol | `./gradlew test` |
| `synchealth-app-ci.yml` | SyncHealthApp | `./gradlew :app:testDebugUnitTest` |
| `synchealth-wear-ci.yml` | SyncHealthWear | `./gradlew :app:compileDebugKotlin` |

Build de APK permanece comentado nos workflows de App e Wear.

## Estrutura do repositório

```
SyncHealth/
├── SyncHealthProtocol/    # contrato BLE
├── SyncHealthApp/         # app phone
├── SyncHealthWear/        # app Wear OS
└── README.md
```

## Examples of commits

```
git add . && git commit -m ":rocket: Initial commit." && git push
git add . && git commit -m ":building_construction: Added initial project architecture." && git push
git add . && git commit -m ":building_construction: Update project architecture." && git push
git add . && git commit -m ":memo: Updated project documentation." && git push
git add . && git commit -m ":memo: Updated code documentation." && git push
git add . && git commit -m ":white_check_mark: Added feature xyz." && git push
git add . && git commit -m ":wrench: Fixed xyz usage." && git push
git add . && git commit -m ":heavy_minus_sign: Removed xyz." && git push
git add . && git commit -m ":memo: Adjusted project imports." && git push
git add . && git commit -m ":arrow_up: Updated dependencies." && git push
git add . && git commit -m ":arrow_down: Removed dependencies." && git push
git add . && git commit -m ":wastebasket: Removed unused code." && git push
git add . && git commit -m ":test_tube: Added test functionality xyz." && git push
git add . && git commit -m ":construction_worker: Building in progress." && git push
git add . && git commit -m ":construction_worker: Added CI build system." && git push
```

## License

MIT License

Copyright (c) 2026 William Franco

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
