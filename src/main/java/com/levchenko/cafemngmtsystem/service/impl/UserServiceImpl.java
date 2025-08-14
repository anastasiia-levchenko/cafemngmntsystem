package com.levchenko.cafemngmtsystem.service.impl;

import com.levchenko.cafemngmtsystem.JWT.JwtService;
import com.levchenko.cafemngmtsystem.constants.CafeConstants;
import com.levchenko.cafemngmtsystem.dao.UserDao;
import com.levchenko.cafemngmtsystem.model.User;
import com.levchenko.cafemngmtsystem.service.UserService;
import com.levchenko.cafemngmtsystem.utils.CafeUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;


@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService
{
	private final AuthenticationManager authManager;
	private final UserDao userDao;
	private final JwtService jwtService;

	private final PasswordEncoder passwordEncoder;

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

	public ResponseEntity<String> login(Map<String, String> requestMap)
	{
		try
		{
			Authentication auth = authManager.authenticate(
					new UsernamePasswordAuthenticationToken(
							requestMap.get("email"),
							requestMap.get("password")
					));

			if (auth.isAuthenticated())
			{
				String email = ((UserDetails) auth.getPrincipal()).getUsername();
				com.levchenko.cafemngmtsystem.model.User user = userDao.findByEmailId(email);

				if ("true".equalsIgnoreCase(user.getStatus()))
				{
					final String token = jwtService.generateToken(user.getEmail(),
							user.getRole()); // generates new token every time (issued date and exp date is always different)
					return ResponseEntity.ok("{\"token\":\"" + token + "\"}");
				}
				else
				{
					return ResponseEntity.badRequest().body("{\"message\":\"Wait for admin approval\"}");
				}
			}

		}
		catch (Exception e)
		{
			e.printStackTrace();
		}

		return ResponseEntity.badRequest().body("{\"message\":\"Bad credentials\"}");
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
		user.setPassword(passwordEncoder.encode(requestMap.get("password")));
		user.setStatus("false");
		user.setRole("user");

		return user;
	}
}
