package com.levchenko.cafemngmtsystem.JWT;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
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
	private final JwtService jwtService;
	private final CustomUserDetailService userDetailService;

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
			String username = null;

			if (Objects.nonNull(authorizationHeader) && authorizationHeader.startsWith("Bearer "))
			{
				token = authorizationHeader.substring(7);
				username = jwtService.extractUserNameFromToken(token);
			}

			if (Objects.nonNull(username) && SecurityContextHolder.getContext().getAuthentication() == null)
			{
				final UserDetails userDetails = userDetailService.loadUserByUsername(username);
				if (jwtService.validateToken(token, userDetails))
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

	public boolean isRole(final String role)
	{
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.getAuthorities() != null)
		{
			return auth.getAuthorities().stream()
					.anyMatch(a -> a.getAuthority().equalsIgnoreCase(role));
		}
		return false;
	}

	public String getCurrentUsername()
	{
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.getPrincipal() instanceof UserDetails)
		{
			return ((UserDetails) auth.getPrincipal()).getUsername();
		}
		return null;
	}

}
