package simulations;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;
import scenarios.AuthScenarios;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * AuthFullSimulation — Testes de performance no fluxo de autenticação
 *
 * Cobre 3 perfis de carga:
 *  - LOAD   : carga progressiva (ramp-up) — comportamento normal
 *  - STRESS : aumento até o ponto de ruptura
 *  - SPIKE  : pico repentino de usuários
 *
 * Alvo: https://reqres.in (API pública REST)
 */
public class AuthFullSimulation extends Simulation {

    // ── Configuração HTTP base ────────────────────────────────────────────────
    private static final HttpProtocolBuilder HTTP_PROTOCOL = http
        .baseUrl("https://reqres.in")
        .acceptHeader("application/json")
        .contentTypeHeader("application/json")
        .userAgentHeader("Gatling-Performance-Test");

    // ── Thresholds de aceitação ───────────────────────────────────────────────
    // p95 < 800ms | error rate < 5%
    private static final int P95_THRESHOLD_MS = 800;
    private static final double MAX_ERROR_RATE = 0.05;

    // ─────────────────────────────────────────────────────────────────────────
    // PERFIL 1 — LOAD TEST (carga normal com ramp-up)
    // Sobe de 1 até 50 usuários em 30s, mantém por 1min, desce em 10s
    // ─────────────────────────────────────────────────────────────────────────
    private static final PopulationBuilder LOAD_TEST =
        AuthScenarios.loginAndAccess.injectOpen(
            rampUsers(50).during(30),
            constantUsersPerSec(50).during(60),
            rampUsersPerSec(50).to(1).during(10)
        );

    // ─────────────────────────────────────────────────────────────────────────
    // PERFIL 2 — STRESS TEST (aumenta até quebrar)
    // Incrementos de 50 usuários a cada 30s até 500
    // ─────────────────────────────────────────────────────────────────────────
    private static final PopulationBuilder STRESS_TEST =
        AuthScenarios.loginAndAccess.injectOpen(
            stressPeakUsers(100).during(20),
            nothingFor(10),
            stressPeakUsers(200).during(20),
            nothingFor(10),
            stressPeakUsers(300).during(20),
            nothingFor(10),
            stressPeakUsers(500).during(20)
        );

    // ─────────────────────────────────────────────────────────────────────────
    // PERFIL 3 — SPIKE TEST (pico repentino)
    // 10 usuários normais → spike de 300 → volta ao normal
    // ─────────────────────────────────────────────────────────────────────────
    private static final PopulationBuilder SPIKE_TEST =
        AuthScenarios.loginAndAccess.injectOpen(
            constantUsersPerSec(10).during(20),
            rampUsersPerSec(10).to(300).during(5),   // spike em 5s
            constantUsersPerSec(300).during(15),
            rampUsersPerSec(300).to(10).during(5),   // volta ao normal
            constantUsersPerSec(10).during(20)
        );

    // ─────────────────────────────────────────────────────────────────────────
    // PERFIL 4 — CENÁRIOS AUXILIARES (login inválido + registro)
    // ─────────────────────────────────────────────────────────────────────────
    private static final PopulationBuilder INVALID_LOGIN_TEST =
        AuthScenarios.loginInvalid.injectOpen(
            rampUsers(20).during(20)
        );

    private static final PopulationBuilder REGISTER_TEST =
        AuthScenarios.registerAndLogin.injectOpen(
            rampUsers(10).during(20)
        );

    // ── Assertions globais ────────────────────────────────────────────────────
    {
        setUp(
            LOAD_TEST,
            INVALID_LOGIN_TEST,
            REGISTER_TEST
        )
        .protocols(HTTP_PROTOCOL)
        .assertions(
            global().responseTime().percentile(95).lt(P95_THRESHOLD_MS),
            global().failedRequests().percent().lt(MAX_ERROR_RATE * 100),
            global().successfulRequests().percent().gt(95.0)
        );
    }
}
