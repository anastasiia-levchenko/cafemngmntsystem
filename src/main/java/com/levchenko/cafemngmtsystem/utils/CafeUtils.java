package com.levchenko.cafemngmtsystem.utils;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;


public class CafeUtils
{
	private CafeUtils() {}

	public static ResponseEntity<String> getResponseEntity(final String responseMessage, final HttpStatus httpStatus)
	{
		return new ResponseEntity<String>("{\"message\": \"" + responseMessage + "\"}", httpStatus);
	}
}
