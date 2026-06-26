package com.mgtech.exception;

import com.mgtech.dto.ConnectionResponse;
import com.mgtech.dto.ErrorDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.util.Collections;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class JiraConnectionExceptionHandler {

    @ExceptionHandler(ServerWebInputException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Mono<ServerResponse> handleValidationErrors(BeanPropertyBindingResult bindingResult) {
        ConnectionResponse<?> connectionResponse = new ConnectionResponse<>();
        connectionResponse.setErrors(bindingResult.getAllErrors().stream()
                .map(error -> new ErrorDTO(error.getDefaultMessage()))
                .collect(Collectors.toList()));
        return ServerResponse.badRequest().bodyValue(connectionResponse);
    }

    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(JiraConnectionGlobalBusinessException.class)
    public Mono<ConnectionResponse<?>> handleServiceException(JiraConnectionGlobalBusinessException exception) {
        ConnectionResponse<?> connectionResponse = new ConnectionResponse<>();
        connectionResponse.setErrors(Collections.singletonList(new ErrorDTO(exception.getMessage())));
        log.error("Error in request: {}", exception.getMessage());
        return Mono.just(connectionResponse);
    }

    @ResponseStatus(HttpStatus.REQUEST_TIMEOUT)
    @ExceptionHandler(TimeoutException.class)
    public Mono<ConnectionResponse<?>> handleTimeOutException(TimeoutException timeoutException) {
        ConnectionResponse<?> connectionResponse = new ConnectionResponse<>();
        connectionResponse.setErrors(Collections.singletonList(new ErrorDTO(timeoutException.getMessage())));
        log.error("Error in request: {}", timeoutException.getMessage());
        return Mono.just(connectionResponse);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Mono<ServerResponse> handleIllegalArgumentException(IllegalArgumentException ex) {
        ConnectionResponse<?> connectionResponse = new ConnectionResponse<>();
        connectionResponse.setErrors(Collections.singletonList(new ErrorDTO(ex.getMessage())));
        log.error("Error due to invalid input: {}", ex.getMessage());
        return ServerResponse.badRequest().bodyValue(connectionResponse);
    }

    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Mono<ServerResponse> handleDataAccessException(DataAccessException ex) {
        ConnectionResponse<?> connectionResponse = new ConnectionResponse<>();
        connectionResponse.setErrors(Collections.singletonList(new ErrorDTO(ex.getMessage())));
        log.error("Error due to data access: {}", ex.getMessage());
        return ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValue(connectionResponse);
    }

    @ExceptionHandler(InvalidTokenException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Mono<ServerResponse> handleInvalidTokenException(InvalidTokenException ex) {
        ConnectionResponse<?> connectionResponse = new ConnectionResponse<>();
        connectionResponse.setErrors(Collections.singletonList(new ErrorDTO(ex.getMessage())));
        log.error("Error due to invalid token: {}", ex.getMessage());
        return ServerResponse.status(HttpStatus.UNAUTHORIZED).bodyValue(connectionResponse);
    }
}
