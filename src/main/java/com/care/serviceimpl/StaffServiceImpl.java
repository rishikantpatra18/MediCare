package com.care.serviceimpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.care.model.Appointment;
import com.care.service.StaffService;

@Service
public class StaffServiceImpl implements StaffService {

	@Autowired
	private DataSource dataSource;

	@Override
	public void saveAppointment(Appointment a) {
		String sql = """
				    INSERT INTO appointment
				    (patient_id, doctor_id, appointment_date, appointment_time,
				     department, reason, status, booked_date, booked_by)
				    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
				""";

		try (Connection con = dataSource.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, a.getPatientId());
			ps.setInt(2, a.getDoctorId());
			ps.setDate(3, Date.valueOf(a.getAppointmentDate()));
			ps.setTime(4, Time.valueOf(a.getAppointmentTime()));
			ps.setString(5, a.getDepartment());
			ps.setString(6, a.getReason());
			ps.setString(7, a.getStatus());
			ps.setTimestamp(8, Timestamp.valueOf(a.getBookedDate()));
			ps.setLong(9, a.getBookedBy());

			ps.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
