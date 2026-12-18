package it.pagopa.ecommerce.payment.requests.configurations.webclients

import io.netty.channel.ChannelOption
import io.netty.handler.timeout.ReadTimeoutHandler
import java.util.concurrent.TimeUnit
import org.springframework.http.client.reactive.ReactorClientHttpConnector
import reactor.netty.http.client.HttpClient

internal object WebClientTransport {
  fun connector(readTimeout: Int, connectionTimeout: Int): ReactorClientHttpConnector =
    ReactorClientHttpConnector(
      HttpClient.create()
        .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectionTimeout)
        .doOnConnected { connection ->
          connection.addHandlerLast(ReadTimeoutHandler(readTimeout.toLong(), TimeUnit.MILLISECONDS))
        }
        .resolver { it.ndots(1) })
}
