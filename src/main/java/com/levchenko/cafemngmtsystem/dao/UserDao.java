package com.levchenko.cafemngmtsystem.dao;

import com.levchenko.cafemngmtsystem.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

public interface UserDao extends JpaRepository<User, Integer>
{
	User findByEmailId(@Param("email") final String email);
}
