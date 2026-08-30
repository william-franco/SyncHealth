# SyncHealth — Protocolo BLE

Biblioteca Android mínima com o **contrato wire** entre SyncHealthApp e SyncHealthWear: modelos, `SyncEvent`, UUIDs GATT e codec JSON.

Visão geral do monorepo: [`../README.md`](../README.md)

## Conteúdo

| Pacote | Responsabilidade |
|--------|------------------|
| `core.models` | Modelos de domínio serializáveis |
| `core.sync` | `SyncEvent`, listeners |
| `core.ble` | `BleConnectionPhase`, `BleConnectionStatus` |
| `ble.protocol` | `BleUuids`, `BleMessageCodec` |

Analogia: este módulo é o **OpenAPI** do sync BLE — os apps não compartilham código além disso.

## Comandos Gradle

```bash
cd SyncHealthProtocol
./gradlew test
```

## Testes

- `BleMessageCodecTest` — round-trip JSON de eventos e estados
