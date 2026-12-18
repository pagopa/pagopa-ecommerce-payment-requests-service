package it.pagopa.ecommerce.payment.requests.configurations.webclients

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import it.pagopa.ecommerce.payment.requests.utils.soap.Jaxb2SoapDecoder
import it.pagopa.ecommerce.payment.requests.utils.soap.Jaxb2SoapEncoder
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType
import org.springframework.http.codec.ClientCodecConfigurer
import org.springframework.http.codec.json.Jackson2JsonDecoder
import org.springframework.http.codec.json.Jackson2JsonEncoder
import org.springframework.web.reactive.function.client.ExchangeStrategies
import org.springframework.web.reactive.function.client.WebClient

@Configuration
class WebClientsConfig {

  @Bean
  fun nodoWebClient(
    @Value("\${nodo.hostname}") nodoHostname: String,
    @Value("\${nodo.readTimeout}") nodoReadTimeout: Int,
    @Value("\${nodo.connectionTimeout}") nodoConnectionTimeout: Int
  ): WebClient {
    val exchangeStrategies =
      ExchangeStrategies.builder()
        .codecs { clientCodecConfigurer: ClientCodecConfigurer ->
          val mapper = ObjectMapper()
          mapper.registerModule(JavaTimeModule())
          mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
          clientCodecConfigurer.registerDefaults(false)
          clientCodecConfigurer.customCodecs().register(Jaxb2SoapDecoder())
          clientCodecConfigurer.customCodecs().register(Jaxb2SoapEncoder())
          clientCodecConfigurer
            .customCodecs()
            .register(Jackson2JsonDecoder(mapper, MediaType.APPLICATION_JSON))
          clientCodecConfigurer
            .customCodecs()
            .register(Jackson2JsonEncoder(mapper, MediaType.APPLICATION_JSON))
        }
        .build()
    return WebClient.builder()
      .baseUrl(nodoHostname)
      .clientConnector(WebClientTransport.connector(nodoReadTimeout, nodoConnectionTimeout))
      .exchangeStrategies(exchangeStrategies)
      .build()
  }

  @Bean
  fun objectFactoryNodeForPsp(): it.pagopa.ecommerce.generated.transactions.model.ObjectFactory =
    it.pagopa.ecommerce.generated.transactions.model.ObjectFactory()
}
