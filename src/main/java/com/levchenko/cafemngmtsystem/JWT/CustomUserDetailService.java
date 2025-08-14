package com.levchenko.cafemngmtsystem.JWT;

import com.levchenko.cafemngmtsystem.dao.UserDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;


@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailService implements UserDetailsService
{
	private final UserDao userDao;

	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException
	{
		log.info("Inside loadUserByUsername {}", email);
		com.levchenko.cafemngmtsystem.model.User user = userDao.findByEmailId(email);

		if (user == null)
		{
			throw new UsernameNotFoundException("User not found.");
		}

		return new org.springframework.security.core.userdetails.User(
				user.getEmail(),
				user.getPassword(),
				new ArrayList<>() // роли
		);
	}
}
