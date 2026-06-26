package com.mgtech.resourceHelper;

import java.text.SimpleDateFormat;

import org.json.JSONObject;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class MicroResponseConversionHelper {

	public <T> T responseConversionHelper(String response, Class<T> clazz) {
		String responseBody = new String();
		try {
			JSONObject jsonObject = new JSONObject(response);
			JSONObject responseJsonObject = jsonObject.getJSONObject("response");
			ObjectMapper mapper = new ObjectMapper();
			mapper.registerModule(new JavaTimeModule());
			T responseDTO = mapper.readValue(responseJsonObject.toString(), clazz);
			log.info("response Body****** " + responseJsonObject.toString());
			return responseDTO;
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		if (responseBody != null && !responseBody.trim().isEmpty()) {
			ObjectMapper objectMapper = new ObjectMapper();
			objectMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS"));

			try {
				return objectMapper.readValue(responseBody, clazz);
			} catch (JsonProcessingException e) {
				e.printStackTrace();
			}
		} else {
			log.error("Response body is empty");
			return null;
		}
		return null;
	}

}
