package com.ot.testing.Testing.basicserver.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.SerializationFeature;

public class Json {
	
	private static ObjectMapper mapper=defaultObjectMapper();
	
	public static ObjectMapper defaultObjectMapper() {
		ObjectMapper map=new ObjectMapper();
		map.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		return map;
	}
	
	public static JsonNode parse(String jsonSource) throws JsonMappingException, JsonProcessingException {
		return mapper.readTree(jsonSource);
	}
	
	public static <A> A fromJson(JsonNode node, Class<A> clazz) throws JsonProcessingException, IllegalArgumentException {
		return mapper.treeToValue(node, clazz);
	}
	
	public static JsonNode toJson(Object obj) {
		return mapper.valueToTree(obj);
	}
	
	public static String stringify(JsonNode node) throws JsonProcessingException {
		return generateJson(node, false);
	}
	
	public static String stringifyPretty(JsonNode node) throws JsonProcessingException {
		return generateJson(node, true);
	}

	private static String generateJson(Object obj, boolean pretty) throws JsonProcessingException {
		ObjectWriter writer = mapper.writer();
		if (pretty) {
			writer = writer.with(SerializationFeature.INDENT_OUTPUT);
		}
		return writer.writeValueAsString(obj);
	}
}
