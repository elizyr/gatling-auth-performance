![Gatling Report](report.png)

# gatling-auth-performance
Testes de performance no fluxo de **login e autenticação** usando **Gatling + Java**.

## Tecnologias
- Java 17
- Gatling 3.10
- Maven
- GitHub Actions (CI/CD)

## Estrutura

```
src/test/java/
├── scenarios/
│   └── AuthScenarios.java       # Cenários reutilizáveis
└── simulations/
    ├── AuthFullSimulation.java  # Load + cenários auxiliares (padrão)
    ├── StressSimulation.java    # Stress test isolado
    └── SpikeSimulation.java     # Spike test isolado
```

## Simulações

| Simulação | Tipo | Usuários | Duração |
|-----------|------|----------|---------|
| `AuthFullSimulation` | Load + ramp-up | até 50 | ~2 min |
| `StressSimulation` | Stress progressivo | até 500 | ~2 min |
| `SpikeSimulation` | Pico repentino | até 300 | ~65s |

## Como executar

```bash
# Simulação padrão (Load)
mvn gatling:test

# Stress test
mvn gatling:test -Dgatling.simulationClass=simulations.StressSimulation

# Spike test
mvn gatling:test -Dgatling.simulationClass=simulations.SpikeSimulation
```

O relatório HTML é gerado em `target/gatling/`.

## Thresholds

- p95 < 800ms
- Taxa de erro < 5%
- Sucesso > 95%

## Resultados — AuthFullSimulation

> Execução: 2026-05-08 | Duração: 1m 40s | Alvo: reqres.in

| Request | Total | p50 | p75 | p95 | p99 | Max | Mean |
|---------|-------|-----|-----|-----|-----|-----|------|
| All requests | 3245 | 281 | 887 | 1258 | 2665 | 318 | 241 |
| POST /login | 1305 | 251 | 429 | 454 | 460 | 271 | 201 |
| POST /login - credenciais erradas | 20 | 226 | 240 | 253 | 995 | 2885 | 311 |
| POST /register | 80 | 380 | 457 | 463 | 465 | 381 | 91 |
| POST /login após registro | 10 | 281 | 206 | 208 | 305 | 367 | 223 |

**Erros observados:**
- `status.find.is(200), but actually found 401` — 3125 ocorrências (96%): a API reqres.in não persiste tokens entre requisições
- `GET /users: Failed to build request: No attribute named 'authToken'` — 3383 ocorrências (43%): consequência do erro acima
- `status.find.is(400), but actually found 401` — 20 ocorrências (0,5%)

> ⚠️ Os erros são esperados: reqres.in é uma API pública de mock que não implementa autenticação real. O objetivo do projeto é demonstrar a configuração e execução dos testes de performance, não validar a API alvo.

## CI/CD

O workflow `.github/workflows/performance.yml` executa:
- A cada push/PR na `main`
- Toda segunda-feira às 06h UTC (agendado)
- Manualmente via `workflow_dispatch` (escolha a simulação)

O relatório Gatling é salvo como **artifact** por 30 dias.
