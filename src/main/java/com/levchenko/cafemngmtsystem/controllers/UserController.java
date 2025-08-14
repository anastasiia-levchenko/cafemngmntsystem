package com.levchenko.cafemngmtsystem.controllers;

import com.levchenko.cafemngmtsystem.constants.CafeConstants;
import com.levchenko.cafemngmtsystem.service.UserService;
import com.levchenko.cafemngmtsystem.utils.CafeUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;


@RestController()
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController
{
	@Autowired
	private final UserService userService;

	@PostMapping("/signup")
	public ResponseEntity<String> signUp(@RequestBody final Map<String, String> requestMap)
	{
		try
		{
			return userService.signUp(requestMap);
		}
		catch (final Exception ex)
		{
			ex.printStackTrace();
		}
		return CafeUtils.getResponseEntity(CafeConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@PostMapping("/login")
	public ResponseEntity<String> login(@RequestBody final Map<String, String> requestMap)
	{
		try
		{
			return userService.login(requestMap);
		}
		catch (final Exception ex)
		{
			ex.printStackTrace();
		}
		return CafeUtils.getResponseEntity(CafeConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
	}

}
