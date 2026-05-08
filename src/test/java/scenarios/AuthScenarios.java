package scenarios;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

public class AuthScenarios {

    // ── Cenário 1: Login e acesso a recurso protegido ─────────────────────────
    public static ScenarioBuilder loginAndAccess = scenario("Login e Acesso Protegido")
        .exec(
            http("POST /login")
                .post("/api/login")
                .header("Content-Type", "application/json")
                .body(StringBody("""
                    { "email": "eve.holt@reqres.in", "password": "cityslicka" }
                    """))
                .check(status().is(200))
                .check(jsonPath("$.token").saveAs("authToken"))
        )
        .pause(1)
        .exec(
            http("GET /users (autenticado)")
                .get("/api/users?page=1")
                .header("Authorization", "Bearer #{authToken}")
                .check(status().is(200))
                .check(jsonPath("$.data[0].id").exists())
        );

    // ── Cenário 2: Login com credenciais inválidas ────────────────────────────
    public static ScenarioBuilder loginInvalid = scenario("Login Inválido")
        .exec(
            http("POST /login - credenciais erradas")
                .post("/api/login")
                .header("Content-Type", "application/json")
                .body(StringBody("""
                    { "email": "invalid@test.com", "password": "wrongpass" }
                    """))
                .check(status().is(400))
                .check(jsonPath("$.error").exists())
        );

    // ── Cenário 3: Registro + Login ───────────────────────────────────────────
    public static ScenarioBuilder registerAndLogin = scenario("Registro e Login")
        .exec(
            http("POST /register")
                .post("/api/register")
                .header("Content-Type", "application/json")
                .body(StringBody("""
                    { "email": "eve.holt@reqres.in", "password": "pistol" }
                    """))
                .check(status().is(200))
                .check(jsonPath("$.token").saveAs("registerToken"))
        )
        .pause(1)
        .exec(
            http("POST /login após registro")
                .post("/api/login")
                .header("Content-Type", "application/json")
                .body(StringBody("""
                    { "email": "eve.holt@reqres.in", "password": "cityslicka" }
                    """))
                .check(status().is(200))
                .check(jsonPath("$.token").saveAs("authToken"))
        );
}
