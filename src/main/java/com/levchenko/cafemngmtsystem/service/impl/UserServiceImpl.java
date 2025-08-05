package com.levchenko.cafemngmtsystem.service.impl;

import com.levchenko.cafemngmtsystem.constants.CafeConstants;
import com.levchenko.cafemngmtsystem.dao.UserDao;
import com.levchenko.cafemngmtsystem.model.User;
import com.levchenko.cafemngmtsystem.service.UserService;
import com.levchenko.cafemngmtsystem.utils.CafeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;


@Slf4j
@Service
public class UserServiceImpl implements UserService
{
	@Autowired
	private UserDao userDao;

	@Override
	public ResponseEntity<String> signUp(final Map<String, String> requestMap)
	{
		log.info("Inside signUp {}", requestMap);
		try
		{
			if (validateSignUpMap(requestMap))
			{
				final User user = userDao.findByEmailId(requestMap.get("email"));
				if (Objects.isNull(user))
				{
					userDao.save(createUserFromSignUpData(requestMap));
					return CafeUtils.getResponseEntity("Successfully registered", HttpStatus.OK);
				}
				else
				{
					return CafeUtils.getResponseEntity("Email already exists", HttpStatus.BAD_REQUEST);
				}
			}
			else
			{
				return CafeUtils.getResponseEntity(CafeConstants.INVALID_DATA, HttpStatus.BAD_REQUEST);
			}
		}
		catch (final Exception ex)
		{
			ex.printStackTrace();
		}
		return CafeUtils.getResponseEntity(CafeConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	private boolean validateSignUpMap(final Map<String, String> requestMap)
	{
		return requestMap.containsKey("name")
				&& requestMap.containsKey("contactNumber")
				&& requestMap.containsKey("email")
				&& requestMap.containsKey("password");
	}

	private User createUserFromSignUpData(final Map<String, String> requestMap)
	{
		final User user = new User();

		user.setName(requestMap.get("name"));
		user.setContactNumber(requestMap.get("contactNumber"));
		user.setEmail(requestMap.get("email"));
		user.setPassword(requestMap.get("password"));
		user.setStatus("false");
		user.setRole("user");

		return user;
	}
}
