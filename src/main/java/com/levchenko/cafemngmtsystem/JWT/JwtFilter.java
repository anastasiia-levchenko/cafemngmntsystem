package com.levchenko.cafemngmtsystem.JWT;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Objects;


@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter
{
	private final JwtService jwtUtil;
	private final CustomUserDetailService userDetailService;

	private Claims claims;
	private String username;

	@Override
	protected void doFilterInternal(final HttpServletRequest httpServletRequest, final HttpServletResponse httpServletResponse,
			final FilterChain filterChain) throws ServletException, IOException
	{
		if (httpServletRequest.getServletPath().matches("/user/login|/user/forgetPassword|/user/signup"))
		{
			filterChain.doFilter(httpServletRequest, httpServletResponse);
		}
		else
		{
			final String authorizationHeader = httpServletRequest.getHeader("Authorization");
			String token = null;

			if (Objects.nonNull(authorizationHeader) && authorizationHeader.startsWith("Bearer "))
			{
				token = authorizationHeader.substring(7);
				username = jwtUtil.extractUserNameFromToken(token);
				claims = jwtUtil.extractAllClaims(token);
			}

			if (Objects.nonNull(username) && SecurityContextHolder.getContext().getAuthentication() == null)
			{
				final UserDetails userDetails = userDetailService.loadUserByUsername(username);
				if (jwtUtil.validateToken(token, userDetails))
				{
					final UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
							userDetails, null, userDetails.getAuthorities());
					usernamePasswordAuthenticationToken.setDetails(
							new WebAuthenticationDetailsSource().buildDetails(httpServletRequest));
					SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
				}
			}
			filterChain.doFilter(httpServletRequest, httpServletResponse);
		}
	}

	public boolean isAdmin()
	{
		return "admin".equalsIgnoreCase((String) claims.get("role"));
	}

	public boolean isUser()
	{
		return "user".equalsIgnoreCase((String) claims.get("role"));
	}

	public String getCurrentUser()
	{
		return username;
	}
}
