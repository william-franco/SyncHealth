# SyncHealth — App Wear OS

App Wear OS do SyncHealth: **server BLE GATT**, sensores de saúde, treino ativo e complicações.

Visão geral do monorepo: [`../README.md`](../README.md)

## Stack

| Tecnologia | Uso |
|------------|-----|
| Wear Compose Material 3 | UI do relógio |
| MVVM | ViewModels + StateFlow |
| Koin + WorkManager | DI e lembretes de hidratação |
| Health Services | Passos, BPM, treino |
| BLE GATT | Sync com o phone (`BleGattServer`) |
| Room | Persistência local |

## Arquitetura

Organização **feature-first + DIP + IoC** dentro do módulo `:app`:

```
app/src/main/java/.../synchealthwear/
├── MainActivity.kt
├── SyncHealthWearApplication.kt
└── src/
    ├── ble/              # server GATT, fila, state machine
    ├── features/         # steps, hydration, heart_rate, sleep, workout
    ├── services/sync/    # *SyncHandler, WearSyncEventCoordinator
    ├── sensors/          # Health Services, contadores
    ├── complications/
    ├── data/local/
    └── di/WearAppModule.kt
```

Depende do contrato wire via composite build:

```kotlin
implementation("br.com.williamfranco.synchealth:SyncHealthProtocol")
```

## Comandos Gradle

| Comando | Descrição |
|---------|-----------|
| `./gradlew :app:compileDebugKotlin` | Compilação (CI) |
| `./gradlew :app:assembleDebug` | Gera APK debug |

## Permissões

`BLUETOOTH_ADVERTISE`, `BLUETOOTH_CONNECT`, `BODY_SENSORS`, `ACTIVITY_RECOGNITION`, `FOREGROUND_SERVICE_HEALTH`
