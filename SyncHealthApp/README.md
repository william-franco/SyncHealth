# SyncHealth — App Android (Phone)

App mobile do SyncHealth: **client BLE GATT**, dashboard de saúde, metas, gráficos e GPS opcional para treinos.

Visão geral do monorepo: [`../README.md`](../README.md)

## Stack

| Tecnologia | Uso |
|------------|-----|
| Jetpack Compose + Material 3 | UI |
| MVVM | ViewModels + StateFlow |
| Koin | Injeção de dependências |
| Room | Persistência local |
| BLE GATT | Sync com o relógio (`BleGattClient`) |
| Play Services Location | GPS complementar em treinos |

## Arquitetura

Organização **feature-first + DIP + IoC** dentro do módulo `:app`:

```
app/src/main/java/.../synchealthapp/
├── MainActivity.kt
├── SyncHealthApplication.kt
└── src/
    ├── ble/              # client GATT, fila, state machine
    ├── features/         # steps, hydration, heart_rate, sleep, workout, home, settings, sync
    ├── services/sync/    # *SyncHandler, SyncEventCoordinator
    ├── data/local/       # Room
    ├── di/AppModule.kt
    └── utils/
```

Depende do contrato wire via composite build:

```kotlin
implementation("br.com.williamfranco.synchealth:SyncHealthProtocol")
```

## Comandos Gradle

| Comando | Descrição |
|---------|-----------|
| `./gradlew :app:testDebugUnitTest` | Testes unitários |
| `./gradlew :app:assembleDebug` | Gera APK debug |

## Testes

Helpers, BLE state machine, ViewModels — em `app/src/test/`.

## Permissões

`BLUETOOTH_SCAN`, `BLUETOOTH_CONNECT`, `ACTIVITY_RECOGNITION`, `FOREGROUND_SERVICE`, `ACCESS_FINE_LOCATION`
