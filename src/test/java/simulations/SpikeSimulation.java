package simulations;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;
import scenarios.AuthScenarios;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * SpikeSimulation — Execução isolada do spike test
 * Rode com: mvn gatling:test -Dgatling.simulationClass=simulations.SpikeSimulation
 */
public class SpikeSimulation extends Simulation {

    private static final HttpProtocolBuilder HTTP_PROTOCOL = http
        .baseUrl("https://reqres.in")
        .acceptHeader("application/json")
        .contentTypeHeader("application/json");

    {
        setUp(
            AuthScenarios.loginAndAccess.injectOpen(
                constantUsersPerSec(10).during(20),
                rampUsersPerSec(10).to(300).during(5),
                constantUsersPerSec(300).during(15),
                rampUsersPerSec(300).to(10).during(5),
                constantUsersPerSec(10).during(20)
            )
        )
        .protocols(HTTP_PROTOCOL)
        .assertions(
            global().responseTime().percentile(95).lt(1500),
            global().failedRequests().percent().lt(10.0)
        );
    }
}
