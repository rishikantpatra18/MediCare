package com.care.service;

import java.sql.SQLException;
import java.util.List;

import com.care.model.User;

public interface UserService {

	User checkUserLogin(String username, String password) throws SQLException;

	public boolean emailExists(String email);

	void saveUser(User user) throws Exception;

	User getUserByUsername(String username) throws Exception;

	List<User> getAllMedicalStaff() throws Exception;

	User getUsersbyemail(String email) throws SQLException;

}
