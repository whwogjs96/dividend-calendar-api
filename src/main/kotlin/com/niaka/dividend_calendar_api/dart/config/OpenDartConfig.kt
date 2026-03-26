package com.niaka.dividend_calendar_api.dart.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.web.client.RestClient

@Configuration
class OpenDartConfig {

    @Bean
    fun openDartRestClient(
        builder: RestClient.Builder,
        properties: OpenDartProperties,
    ): RestClient {
        val requestFactory = SimpleClientHttpRequestFactory().apply {
            setConnectTimeout(properties.connectTimeoutMillis)
            setReadTimeout(properties.readTimeoutMillis)
        }

        return builder
            .baseUrl(properties.baseUrl)
            .requestFactory(requestFactory)
            .build()
    }
}
