package com.investmenthindsight.infrastructure.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.investmenthindsight.application.error.ProviderAccessException;
import com.investmenthindsight.infrastructure.config.ProviderHttpProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.URI;
import java.net.http.HttpClient;
import java.util.function.Consumer;

@Component
public class ProviderHttpClient {

    private final RestClient restClient;
    private final int maxAttempts;

    public ProviderHttpClient(RestClient.Builder builder, ProviderHttpProperties properties) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(properties.connectTimeout())
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(properties.readTimeout());
        this.restClient = builder.requestFactory(requestFactory).build();
        this.maxAttempts = Math.max(1, properties.maxAttempts());
    }

    public JsonNode get(String provider, URI uri, Consumer<HttpHeaders> headers) {
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                JsonNode response = restClient.get()
                        .uri(uri)
                        .headers(headers)
                        .retrieve()
                        .body(JsonNode.class);
                if (response == null) {
                    throw ProviderAccessException.badResponse(provider, "Provider returned an empty body", null);
                }
                return response;
            } catch (HttpStatusCodeException exception) {
                HttpStatusCode status = exception.getStatusCode();
                if (status.value() == 429) {
                    throw ProviderAccessException.unavailable(provider, "Provider rate limit was reached", exception);
                }
                if (status.is4xxClientError()) {
                    throw ProviderAccessException.badResponse(provider,
                            "Provider rejected the request with status " + status.value(), exception);
                }
                if (attempt == maxAttempts) {
                    throw ProviderAccessException.badResponse(provider,
                            "Provider returned a server error after one retry", exception);
                }
            } catch (ProviderAccessException exception) {
                throw exception;
            } catch (RestClientException exception) {
                if (attempt == maxAttempts) {
                    throw ProviderAccessException.unavailable(provider,
                            "Provider could not be reached after one retry", exception);
                }
            }
        }
        throw ProviderAccessException.unavailable(provider, "Provider request failed");
    }
}
