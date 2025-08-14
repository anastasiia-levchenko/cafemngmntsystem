package com.levchenko.cafemngmtsystem.service;

import org.springframework.http.ResponseEntity;

import java.util.Map;


public interface UserService
{
	ResponseEntity<String> signUp(final Map<String, String> requestMap);

	ResponseEntity<String> login(Map<String, String> requestMap);
}
