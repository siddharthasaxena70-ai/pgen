package com.mgtech.SOs;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ConnectionResponse<T> {

	/*
	 * private HttpStatus httpStatus; private T response; private List<ErrorDTO>
	 * errors;
	 * 
	 * public ConnectionResponse(HttpStatus httpStatus, T response) {
	 * this.httpStatus = httpStatus; this.response = response; }
	 */

	private T response;
	private List<ErrorDTO> errors;

	public ConnectionResponse(T response) {
		this.response = response;
	}

	public ConnectionResponse(List<ErrorDTO> errors) {
		this.errors = errors;
	}
}
