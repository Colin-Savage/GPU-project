package com.neueda.leap.src.Service;


import com.fasterxml.jackson.databind.JsonNode;
import com.neueda.leap.src.DTOs.Customer;
import com.neueda.leap.src.DTOs.CustomerRequest;
import com.neueda.leap.src.Enums.RoleEnum;
import com.neueda.leap.src.Exception.EmailConflictException;
import com.neueda.leap.src.Exception.RegistrationException;
import com.neueda.leap.src.Exception.ResourceNotFoundException;
import com.neueda.leap.src.repo.TradingRepository;

import org.apache.catalina.connector.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.graphql.GraphQlProperties.Http;
import org.springframework.context.support.BeanDefinitionDsl.Role;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

import java.net.http.HttpResponse;
import java.util.List;

@Service 
public class FauxnanceService {

private final String urlFront= "https://api.fauxnance.neueda.com/v1";
private RestTemplate restTemplate = new RestTemplate();
@Value("${spring.datasource.fauxnanceKey}")
private String key;

    public ResponseEntity<?> health(){
        String urlFinal = urlFront.concat("/health");
        

        ResponseEntity<String> responseEntity = restTemplate.getForEntity(urlFinal, String.class);
        return responseEntity;
    }

    public ResponseEntity<?> quote(String symbol){
        String urlFinal = urlFront.concat("/quotes/").concat(symbol);
        
    HttpHeaders headers = new HttpHeaders();
    headers.set("X-API-KEY", key);

    HttpEntity<Void> request = new HttpEntity<>(headers);

    return restTemplate.exchange(
            urlFinal,
            HttpMethod.GET,
            request,
            String.class
    );
    }


     public ResponseEntity<?> quotes(String symbols){
        String urlFinal = urlFront.concat("/quotes?symbols=").concat(symbols);
        
    HttpHeaders headers = new HttpHeaders();
    headers.set("X-API-KEY", key);

    HttpEntity<Void> request = new HttpEntity<>(headers);

    return restTemplate.exchange(
            urlFinal,
            HttpMethod.GET,
            request,
            String.class
    );
    }
}
