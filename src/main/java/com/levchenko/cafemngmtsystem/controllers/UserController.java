package com.levchenko.cafemngmtsystem.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Map;


@RequestMapping(path = "/user")
public interface UserController
{
	@PostMapping(path = "/signup")
	ResponseEntity<String> signUp(@RequestBody final Map<String, String> requestMap);
}
