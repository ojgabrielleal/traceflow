# Remember - Memória do Projeto (TraceFlow)

Anotações rápidas de pendências, decisões e próximos passos do projeto.

## Pendências importantes

- Nenhuma pendência registrada no momento.

## Próximos passos sugeridos

- [ ] **Camada de factories para testes**: criar classes factory em `src/test/java/com/traceflow/traceflow/factories/` (ex.: `UserFactory`, `VisitorDeviceFactory`, `MonitoringEventFactory`) para reutilizar criação de entidades e DTOs nos testes sem duplicação.
- [ ] **Ingestão pública de eventos + CORS**: avaliar liberação da rota `POST` de eventos de monitoramento (ou autenticação por API key) e configuração de CORS no `SecurityConfig` para o frontend/SDK.
- [ ] **Consultas/analytics**: filtros por período, tipo de evento ou dispositivo para alimentar o dashboard.

## Convenções combinadas

- Subpacotes dentro de `service/` no plural: `service/interfaces/`, `service/redis/`, `service/validations/`.
- Usar Lombok (`@RequiredArgsConstructor`, `@Getter`, `@Setter`) para reduzir boilerplate.
- Expiração JWT: access token = 5 minutos (`300000` ms), refresh token = 1 semana (`604800000` ms).
