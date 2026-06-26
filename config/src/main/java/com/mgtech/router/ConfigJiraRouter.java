package com.mgtech.router;

import java.util.Collections;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.mgtech.SOs.ConnectionResponse;
import com.mgtech.SOs.ErrorDTO;
import com.mgtech.handler.ConfigHandler;

@Configuration
public class ConfigJiraRouter {

	@Bean
	public RouterFunction<ServerResponse> route(ConfigHandler configHandler) {

		return RouterFunctions.route(RequestPredicates.GET("/api/issue-types"), configHandler::getIssueTypesAll)
				.andRoute(RequestPredicates.GET("/api/connection/{connectionId}"), request -> {
					String connectionId = request.pathVariable("connectionId");
					if ("null".equals(connectionId)) {
						return ServerResponse.badRequest().bodyValue(new ConnectionResponse<>(
								Collections.singletonList(new ErrorDTO("Please provide a valid connectionId"))));
					} else {
						try {
							return configHandler.getConnectionById(request);
						} catch (JsonProcessingException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
					}
					return null;
				}).andRoute(RequestPredicates.GET("/api/issues"), request -> {
					try {
						return configHandler.getAllIssuesData(request);
					} catch (JsonProcessingException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					return null;
				});
	}
}