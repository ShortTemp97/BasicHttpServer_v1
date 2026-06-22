package com.ot.testing.Testing.basicserver.EnumTesting;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum StaticLookup {

	    GET,
	    POST,
	    PUT;

	    private static final Map<String, StaticLookup> LOOKUP =
	            Stream.of(values())
	                    .collect(Collectors.toMap(
	                            Enum::name,
	                            e -> e
	                    ));

	    public static StaticLookup from(String value) {
	        return LOOKUP.get(value.toUpperCase());
	    }
}
