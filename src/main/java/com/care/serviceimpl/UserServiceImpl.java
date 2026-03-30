package com.care.serviceimpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.care.model.User;
import com.care.service.UserService;

@Service
public class UserServiceImpl implements UserService {

	@Autowired
	private DataSource dataSource;

	@Override
	public User checkUserLogin(String email, String password) throws SQLException {

		String sql = "SELECT id,email,password,role,active,full_name,phone,staff_type,specialization,department,qualification, "
				+ "experience_years,license_number,shift_timing,created_at,updated_at "
				+ "FROM users WHERE email = ? AND password = ? AND active = 1 ";

		try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setString(1, email);
			ps.setString(2, password);

			try (ResultSet rs = ps.executeQuery()) {

				if (rs.next()) {
					User user = new User();

					user.setId(rs.getInt("id"));
					user.setEmail(rs.getString("email"));
					user.setPassword(rs.getString("password"));
					user.setRole(rs.getString("role"));
					user.setActive(rs.getBoolean("active"));

					user.setFullName(rs.getString("full_name"));
					user.setPhone(rs.getString("phone"));
					user.setStaffType(rs.getString("staff_type"));
					user.setSpecialization(rs.getString("specialization"));
					user.setDepartment(rs.getString("department"));
					user.setQualification(rs.getString("qualification"));
					user.setExperienceYears(rs.getInt("experience_years"));
					user.setLicenseNumber(rs.getString("license_number"));
					user.setShiftTiming(rs.getString("shift_timing"));

					Timestamp createdTs = rs.getTimestamp("created_at");
					if (createdTs != null) {
						user.setCreatedAt(createdTs.toLocalDateTime());
					}

					Timestamp updatedTs = rs.getTimestamp("updated_at");
					if (updatedTs != null) {
						user.setUpdatedAt(updatedTs.toLocalDateTime());
					}

					return user;
				}
			}
		}

		return null;
	}

	@Override
	public boolean emailExists(String email) {
		String sql = "SELECT COUNT(*) FROM users WHERE email = ?";

		try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, email);

			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return rs.getInt(1) > 0;
				}
			}
		} catch (SQLException e) {
			e.printStackTrace(); // or use logger
		}

		return false;
	}

	@Override
	public User getUsersbyemail(String email) throws SQLException {

		String sql = "SELECT id,email,password,role,active,full_name,phone,staff_type,specialization,department,qualification, "
				+ "experience_years,license_number,shift_timing,created_at,updated_at "
				+ "FROM users WHERE email = ? AND active = 1 ";

		try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setString(1, email);

			try (ResultSet rs = ps.executeQuery()) {

				if (rs.next()) {
					User user = new User();

					user.setId(rs.getInt("id"));
					user.setEmail(rs.getString("email"));
					user.setPassword(rs.getString("password"));
					user.setRole(rs.getString("role"));
					user.setActive(rs.getBoolean("active"));

					user.setFullName(rs.getString("full_name"));
					user.setPhone(rs.getString("phone"));
					user.setStaffType(rs.getString("staff_type"));
					user.setSpecialization(rs.getString("specialization"));
					user.setDepartment(rs.getString("department"));
					user.setQualification(rs.getString("qualification"));
					user.setExperienceYears(rs.getInt("experience_years"));
					user.setLicenseNumber(rs.getString("license_number"));
					user.setShiftTiming(rs.getString("shift_timing"));

					Timestamp createdTs = rs.getTimestamp("created_at");
					if (createdTs != null) {
						user.setCreatedAt(createdTs.toLocalDateTime());
					}

					Timestamp updatedTs = rs.getTimestamp("updated_at");
					if (updatedTs != null) {
						user.setUpdatedAt(updatedTs.toLocalDateTime());
					}

					return user;
				}
			}
		}

		return null;
	}

	@Override
	public void saveUser(User user) throws Exception {

		String sql = """
				    INSERT INTO users (
				         password, role, active,
				        full_name, email, phone,
				        staff_type, specialization, department,
				        qualification, experience_years,
				        license_number, shift_timing
				    ) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)
				""";

		try (Connection con = dataSource.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, user.getPassword());
			ps.setString(2, user.getRole());
			ps.setBoolean(3, user.getActive());

			ps.setString(4, user.getFullName());
			ps.setString(5, user.getEmail());
			ps.setString(6, user.getPhone());

			ps.setString(7, user.getStaffType());
			ps.setString(8, user.getSpecialization());
			ps.setString(9, user.getDepartment());
			ps.setString(10, user.getQualification());
			ps.setObject(11, user.getExperienceYears());
			ps.setString(12, user.getLicenseNumber());
			ps.setString(13, user.getShiftTiming());

			ps.executeUpdate();
		}
	}

	@Override
	public User getUserByUsername(String username) throws Exception {

		String sql = "SELECT * FROM users WHERE username = ?";

		try (Connection con = dataSource.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, username);

			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				return mapUser(rs);
			}
		}
		return null;
	}

	private User mapUser(ResultSet rs) throws SQLException {

		User user = new User();
		user.setId(rs.getInt("id"));
		user.setPassword(rs.getString("password"));
		user.setRole(rs.getString("role"));
		user.setActive(rs.getBoolean("active"));

		user.setFullName(rs.getString("full_name"));
		user.setEmail(rs.getString("email"));
		user.setPhone(rs.getString("phone"));

		user.setStaffType(rs.getString("staff_type"));
		user.setSpecialization(rs.getString("specialization"));
		user.setDepartment(rs.getString("department"));
		user.setQualification(rs.getString("qualification"));
		user.setExperienceYears(rs.getInt("experience_years"));
		user.setLicenseNumber(rs.getString("license_number"));
		user.setShiftTiming(rs.getString("shift_timing"));

		return user;
	}
	
	@Override
	public List<User> getAllMedicalStaff() throws Exception {

	    List<User> list = new ArrayList<>();

	    String sql = """
	        SELECT * FROM users
	        WHERE role <> 'ADMIN'
	    """;

	    try (Connection con = dataSource.getConnection();
	         PreparedStatement ps = con.prepareStatement(sql);
	         ResultSet rs = ps.executeQuery()) {

	        while (rs.next()) {

	            User user = new User();

	            user.setId(rs.getInt("id"));
	            user.setPassword(rs.getString("password"));
	            user.setRole(rs.getString("role"));
	            user.setActive(rs.getBoolean("active"));

	            user.setFullName(rs.getString("full_name"));
	            user.setEmail(rs.getString("email"));
	            user.setPhone(rs.getString("phone"));

	            user.setStaffType(rs.getString("staff_type"));
	            user.setSpecialization(rs.getString("specialization"));
	            user.setDepartment(rs.getString("department"));
	            user.setQualification(rs.getString("qualification"));
	            user.setExperienceYears(rs.getInt("experience_years"));
	            user.setLicenseNumber(rs.getString("license_number"));
	            user.setShiftTiming(rs.getString("shift_timing"));

	            list.add(user);
	        }
	    }
	    return list;
	}

}
