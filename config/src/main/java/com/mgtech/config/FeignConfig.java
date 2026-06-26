package com.mgtech.config;

import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cloud.client.loadbalancer.reactive.ReactiveLoadBalancer;
import org.springframework.cloud.loadbalancer.core.RoundRobinLoadBalancer;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.databind.ObjectMapper;

import feign.Response;
import feign.codec.DecodeException;
import feign.codec.Decoder;
import feign.jackson.JacksonDecoder;

import feign.Response;
import feign.codec.DecodeException;
import reactor.core.publisher.Mono;

@Configuration
public class FeignConfig {

	@Bean
	public ReactiveLoadBalancer reactiveLoadBalancer(Environment environment,
			ObjectProvider<ServiceInstanceListSupplier> serviceInstanceListSupplierProvider) {
		String name = "JIRA-CONNECTIONS";
		return new RoundRobinLoadBalancer(serviceInstanceListSupplierProvider, name);
	}

	/*@Bean
	public Decoder feignDecoder() {
		return new FeignDecoder();
	}

	public static class FeignDecoder implements Decoder {
		private final Decoder decoder;

		public FeignDecoder() {
			this.decoder = new JacksonDecoder(new ObjectMapper());
		}

		@Override
		public Object decode(Response response, Type type) throws IOException, DecodeException {
			return decoder.decode(response, type);
		}
	}*/
	
	@Bean
	public Decoder feignDecoder() {
	    return new ReactiveFeignDecoder();
	}
	
	public class ReactiveFeignDecoder implements Decoder {
	    @Override
	    public Object decode(Response response, Type type) throws IOException, DecodeException {
	        // Handle reactive types here
	        if (type instanceof ParameterizedType) {
	            ParameterizedType parameterizedType = (ParameterizedType) type;
	            if (parameterizedType.getRawType() == Mono.class) {
	                // Decode Mono response
	                return Mono.just(response.body());
	            }
	        }
	        // Handle other types
	        return ResponseEntity.ok(response.body());
	    }
	}
}