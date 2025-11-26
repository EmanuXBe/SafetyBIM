# Plan para mejorar el esquema de almacenamiento

Este plan describe cómo evolucionar la aplicación desde el estado actual (sin persistencia) hacia un esquema de almacenamiento local y sincronización remota para gestionar zonas de riesgo y evidencias.

## Objetivos
- Persistir zonas de riesgo capturadas en la app y listarlas sin depender del estado en memoria.
- Permitir adjuntar evidencias (fotos, notas) y estados de verificación.
- Facilitar la sincronización con un backend cuando esté disponible, manteniendo la app utilizable sin conexión.

## Modelo de datos propuesto
| Entidad | Campos principales | Propósito |
| --- | --- | --- |
| `RiskZoneEntity` | `id` (UUID), `name`, `description`, `createdAt`, `updatedAt`, `syncState` | Datos generales de la zona y estado de sincronización. |
| `HazardTypeEntity` | `id` (UUID), `label`, `category`, `color` | Catálogo de tipos de riesgo que pobla los checkboxes de `AddRiskZone`. |
| `RiskZoneHazardCrossRef` | `zoneId`, `hazardId` | Relación N:M entre zonas y tipos de riesgo. |
| `EvidenceEntity` | `id` (UUID), `zoneId`, `uri`, `note`, `createdAt`, `uploaded` | Evidencias asociadas a una zona (fotos o notas). |

> Las entidades usan UUIDs para generar IDs en el cliente y permitir colas de sincronización.

## Persistencia local (Room)
1. **Dependencias**: agregar `androidx.room:room-runtime`, `room-ktx` y `ksp` para el procesamiento de anotaciones.
2. **DAO y base de datos**: crear DAOs por entidad y una `SafetyDatabase` con versionado y migraciones.
3. **Repositorios**: exponer un `RiskZoneRepository` que combine DAOs y mapee a modelos de UI.
4. **Casos de uso en UI**:
   - `AddRiskZone`: en el botón **Guardar**, invocar `RiskZoneRepository.insert()` con los riesgos seleccionados.
   - `RiskZones`/`Home`: consumir un `Flow` de Room para listar zonas persistidas y mostrar estado de sincronización.
5. **Migraciones y pruebas**: incluir tests instrumentados con `Room.inMemoryDatabaseBuilder` y migraciones por versión.

## Sincronización remota (cuando haya backend)
- **Cola de cambios**: usar `syncState`/`uploaded` para saber qué enviar al servidor.
- **Estrategia offline-first**: leer siempre desde Room; el backend solo replica cambios.
- **Conflictos**: resolver por `updatedAt` o último escritor; registrar auditoría mínima (usuario, timestamp).

## Seguridad y privacidad
- Cifrar base de datos en repositorios que lo requieran (p. ej., SQLCipher) y limpiar URIs temporales.
- Solicitar permisos de cámara/almacenamiento al adjuntar evidencias y manejar revocaciones.

## Próximos pasos sugeridos
1. Integrar Room y los repositorios descritos.
2. Añadir listados y detalles que usen los `Flow` de Room en lugar de estado local.
3. Definir un contrato de API para sincronización y pruebas de resiliencia (fallos de red, conflictos).
