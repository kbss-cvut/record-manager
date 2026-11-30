package cz.cvut.kbss.study.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import cz.cvut.kbss.study.persistence.PersistenceFactory;
import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.impl.DefaultRedirectStrategy;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.client.support.BasicAuthenticationInterceptor;
import org.springframework.http.converter.FormHttpMessageConverter;
import org.springframework.http.converter.ResourceHttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;

@Configuration
public class ServiceConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Primary
    @Bean
    public RestTemplate restTemplate(ObjectMapper objectMapper) {
        return createRestTemplate(objectMapper);
    }


    @Bean("db-server")
    public RestTemplate dataServerRestTemplate(ObjectMapper objectMapper, Environment environment) {
        final RestTemplate restTemplate = createRestTemplate(objectMapper);

        if(environment.getProperty(PersistenceFactory.USERNAME_PROPERTY) != null){
            restTemplate.getInterceptors().add(new BasicAuthenticationInterceptor(
                    Objects.requireNonNull(environment.getProperty(PersistenceFactory.USERNAME_PROPERTY)),
                    Objects.requireNonNull(environment.getProperty(PersistenceFactory.PASSWORD_PROPERTY))
            ));
        }
        return restTemplate;
    }

    private RestTemplate createRestTemplate(ObjectMapper objectMapper) {
        final RestTemplate restTemplate = new RestTemplate();

        // HttpClient 5 default redirect strategy automatically follows POST redirects as well
        final HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
        final HttpClient httpClient = HttpClientBuilder.create()
                .setRedirectStrategy(new DefaultRedirectStrategy())
                .build();
        factory.setHttpClient(httpClient);
        restTemplate.setRequestFactory(factory);

        final MappingJackson2HttpMessageConverter jacksonConverter = new MappingJackson2HttpMessageConverter();
        jacksonConverter.setObjectMapper(objectMapper);
        final StringHttpMessageConverter stringConverter = new StringHttpMessageConverter(StandardCharsets.UTF_8);
        restTemplate.setMessageConverters(Arrays.asList(
                stringConverter,
                jacksonConverter,
                new ResourceHttpMessageConverter(),
                new FormHttpMessageConverter()
        ));
        return restTemplate;
    }
}
