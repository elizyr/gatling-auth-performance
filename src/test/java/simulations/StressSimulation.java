package simulations;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;
import scenarios.AuthScenarios;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

/**
 * StressSimulation — Execução isolada do stress test
 * Rode com: mvn gatling:test -Dgatling.simulationClass=simulations.StressSimulation
 */
public class StressSimulation extends Simulation {

    private static final HttpProtocolBuilder HTTP_PROTOCOL = http
        .baseUrl("https://reqres.in")
        .acceptHeader("application/json")
        .contentTypeHeader("application/json");

    {
        setUp(
            AuthScenarios.loginAndAccess.injectOpen(
                stressPeakUsers(100).during(20),
                nothingFor(10),
                stressPeakUsers(200).during(20),
                nothingFor(10),
                stressPeakUsers(300).during(20),
                nothingFor(10),
                stressPeakUsers(500).during(20)
            )
        )
        .protocols(HTTP_PROTOCOL)
        .assertions(
            global().responseTime().percentile(99).lt(2000),
            global().failedRequests().percent().lt(10.0)
        );
    }
}
