package br.com.mariorusso.vendazap.integration;

import io.quarkus.test.junit.QuarkusIntegrationTest;

/**
 * Executes the full end-to-end integration test suite against the compiled
 * GraalVM / Mandrel Native executable when running `./mvnw verify -Dnative`.
 */
@QuarkusIntegrationTest
class VendaZapNativeIT extends VendaZapIntegrationTest {
}
