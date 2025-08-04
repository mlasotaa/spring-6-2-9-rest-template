package com.example.demo;

import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.EntityDetails;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.HttpRequest;
import org.apache.hc.core5.http.io.entity.ByteArrayEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.message.BasicClassicHttpRequest;
import org.apache.hc.core5.http.protocol.HttpContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Configuration
public class RestTemplateConfiguration {

    @Bean
    public RestTemplate restTemplate() {
        CloseableHttpClient httpClient = HttpClients.custom()
                .addRequestInterceptorLast((HttpRequest request,
                                            EntityDetails entityDetails,
                                            HttpContext context) -> {

                    HttpEntity httpEntity = ((BasicClassicHttpRequest) request).getEntity();
                    try {
                        // FIXME – After upgrading Spring from 5.7.x to 6.2.9, HttpEntity#getContent is no longer
                        // implemented and now consistently throws an exception (even when the request is wrapped
                        // in a BufferingClientHttpRequestFactory). This breaks our internal request-body logging.
                        // Current workaround: cache the body manually before this point so that HttpEntity is
                        // backed by non-null content.
                        System.out.println("request body " + EntityUtils.toString(httpEntity));
                    } catch (UnsupportedOperationException e) {
                        System.out.println("request body bypass caching " + EntityUtils.toString(cacheHttpEntity(httpEntity)));
                        e.printStackTrace();
                    }
                })
                .build();

        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory(httpClient);
        return new RestTemplate(new BufferingClientHttpRequestFactory(factory));
    }

    // Temporal solution
    private static HttpEntity cacheHttpEntity(HttpEntity entity) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            entity.writeTo(baos);
            return new ByteArrayEntity(
                    baos.toByteArray(),
                    ContentType.parse(entity.getContentType()));
        } catch (IOException exception) {
            return entity;
        }
    }
}
