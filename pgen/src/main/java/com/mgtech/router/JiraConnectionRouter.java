package com.mgtech.router;

import com.mgtech.dto.ConnectionResponse;
import com.mgtech.dto.ErrorDTO;
import com.mgtech.handler.JiraConnectionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RequestPredicate;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import java.util.Collections;

@Configuration
public class JiraConnectionRouter {

    @Bean
    public RouterFunction<ServerResponse> route(JiraConnectionHandler handler) {

        return RouterFunctions
                .route(RequestPredicates.POST("/api/connection"), handler::createJiraConnection)
                .andRoute(RequestPredicates.POST("/api/testConnection"), handler::testConnectionForJira)
                .andRoute(RequestPredicates.GET("/api/connections"), handler::getAllConnections)
                
				.andRoute(RequestPredicates.GET("/api/projects"), handler::getProjects)
				.andRoute(RequestPredicates.GET("/api/fields"), handler::getAllFields)
				.andRoute(RequestPredicates.GET("/api/projects/{id}"), handler::getProjectUsingId)
				.andRoute(RequestPredicates.GET("/api/workflow-statuses"), handler::getWorkflowStatuses)
				.andRoute(RequestPredicates.GET("/api/issue-types"), handler::getIssueTypesAll)
				.andRoute(RequestPredicates.GET("/api/priorities"), handler::getPriorities)
				.andRoute(RequestPredicates.GET("/api/users"), handler::getUsers)
				.andRoute(RequestPredicates.GET("/api/search-user"), handler::searchUser)
				.andRoute(RequestPredicates.POST("/api/sync-project"), handler::syncProjectDetails)
				.andRoute(RequestPredicates.GET("/api/getClientBuilder"), handler::getWebClientBuild)
				.andRoute(RequestPredicates.GET("/api/getConnectionDetails"), handler::getConnectionDetails)
                
                .andRoute(RequestPredicates.GET("/api/connection/{connectionId}"), request -> {
                    String connectionId = request.pathVariable("connectionId");
                    if ("null".equals(connectionId)) {
                        return ServerResponse.badRequest()
                                .bodyValue(new ConnectionResponse<>(Collections.singletonList(new ErrorDTO("Please provide a valid connectionId"))));
                    } else {
                        return handler.getConnectionById(request);
                    }
                })
                .andRoute(RequestPredicates.DELETE("/api/connection/{connectionId}"), request -> {
                    String connectionId = request.pathVariable("connectionId");
                    if ("null".equals(connectionId)) {
                        return ServerResponse.badRequest()
                                .bodyValue(new ConnectionResponse<>(Collections.singletonList(new ErrorDTO("Please provide a valid connectionId"))));
                    } else {
                        return handler.deleteConnection(request);
                    }
                })
                .andRoute(RequestPredicates.PUT("/api/connection/{connectionId}"), request -> {
                    String connectionId = request.pathVariable("connectionId");
                    if ("null".equals(connectionId)) {
                        return ServerResponse.badRequest()
                                .bodyValue(new ConnectionResponse<>(Collections.singletonList(new ErrorDTO("Please provide a valid connectionId"))));
                    } else {
                        return handler.updateJiraConnection(request);
                    }
                })
                .andRoute(RequestPredicates.GET("/api/connection"),
                        req -> ServerResponse.badRequest()
                                .bodyValue(new ConnectionResponse<>(Collections.singletonList(new ErrorDTO("Please provide connectionId to get connection")))))
                .andRoute(RequestPredicates.GET("/api/connection/"),
                        req -> ServerResponse.badRequest()
                                .bodyValue(new ConnectionResponse<>(Collections.singletonList(new ErrorDTO("Please provide connectionId to get connection")))))
                .andRoute(RequestPredicates.PUT("/api/connection"),
                        req -> ServerResponse.badRequest()
                                .bodyValue(new ConnectionResponse<>(Collections.singletonList(new ErrorDTO("Please provide connectionId to update connection")))))
                .andRoute(RequestPredicates.PUT("/api/connection/"),
                        req -> ServerResponse.badRequest()
                                .bodyValue(new ConnectionResponse<>(Collections.singletonList(new ErrorDTO("Please provide connectionId to update connection")))))
                .andRoute(RequestPredicates.DELETE("/api/connection"),
                        req -> ServerResponse.badRequest()
                                .bodyValue(new ConnectionResponse<>(Collections.singletonList(new ErrorDTO("Please provide connectionId to delete connection")))))
                .andRoute(RequestPredicates.DELETE("/api/connection/"),
                        req -> ServerResponse.badRequest()
                                .bodyValue(new ConnectionResponse<>(Collections.singletonList(new ErrorDTO("Please provide connectionId to delete connection")))));
    }
}