package it.pagopa.ecommerce.payment.requests.configurations.confidential

import io.netty.handler.timeout.ReadTimeoutException
import it.pagopa.generated.pdv.v1.api.TokenApi
import it.pagopa.generated.pdv.v1.dto.PiiResourceDto
import java.time.Duration
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.web.reactive.function.client.WebClientRequestException
import reactor.core.publisher.Mono
import reactor.netty.http.server.HttpServer

@ExtendWith(MockitoExtension::class)
class ConfidentialConfigTests {
  private val confidentialConfig = ConfidentialConfig()

  @Test
  fun `should return valid emailConfidentialDataManager`() = runTest {
    assertDoesNotThrow { confidentialConfig.emailConfidentialDataManager(TokenApi()) }
  }

  @Test
  fun `should apply PDV read timeout when the server does not respond`() {
    val server =
      HttpServer.create().host("127.0.0.1").port(0).handle { _, _ -> Mono.never<Void>() }.bindNow()
    try {
      val tokenApi =
        confidentialConfig.personalDataVaultApiClient(
          "test-api-key", "http://127.0.0.1:${server.port()}", 200, 1_000)

      val error =
        assertThrows<WebClientRequestException> {
          tokenApi.saveUsingPUT(PiiResourceDto().pii("test")).block(Duration.ofSeconds(5))
        }
      assertInstanceOf(ReadTimeoutException::class.java, error.cause)
    } finally {
      server.disposeNow()
    }
  }
}
