package com.levchenko.cafemngmtsystem.controllers.impl;

import com.levchenko.cafemngmtsystem.constants.CafeConstants;
import com.levchenko.cafemngmtsystem.controllers.UserController;
import com.levchenko.cafemngmtsystem.service.UserService;
import com.levchenko.cafemngmtsystem.utils.CafeUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;


@RestController
public class UserControllerImpl implements UserController
{
	@Autowired
	private UserService userService;

	@Override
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
}
