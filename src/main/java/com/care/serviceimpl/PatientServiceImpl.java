package com.care.serviceimpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.care.model.Patient;
import com.care.service.PatientService;

@Service
public class PatientServiceImpl implements PatientService {

	@Autowired
	private DataSource dataSource;

	@Override
	public void savePatient(Patient patient) {

		String sql = """
				    INSERT INTO patient
				    (first_name, last_name, age, gender, phone, email, address,
				     blood_group, allergies, medical_history, emergency_contact,
				     registered_date, registered_by)
				    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
				""";

		try (Connection con = dataSource.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, patient.getFirstName());
			ps.setString(2, patient.getLastName());
			ps.setInt(3, patient.getAge());
			ps.setString(4, patient.getGender());
			ps.setString(5, patient.getPhone());
			ps.setString(6, patient.getEmail());
			ps.setString(7, patient.getAddress());
			ps.setString(8, patient.getBloodGroup());
			ps.setString(9, patient.getAllergies());
			ps.setString(10, patient.getMedicalHistory());
			ps.setString(11, patient.getEmergencyContact());
			ps.setObject(12, patient.getRegisteredDate());
			ps.setLong(13, patient.getRegisteredBy());

			ps.executeUpdate();
		} catch (Exception e) {
			throw new RuntimeException("Error saving patient", e);
		}
	}

	@Override
	public List<Patient> getAllPatients() {

	    List<Patient> patients = new ArrayList<>();

	    String sql = """
	        SELECT
	            p.id,
	            p.first_name,
	            p.last_name,
	            p.age,
	            p.gender,
	            p.phone,
	            p.email,
	            p.address,
	            p.blood_group,
	            p.allergies,
	            p.medical_history,
	            p.emergency_contact,
	            p.registered_date,
	            p.registered_by,

	            CASE
	                WHEN EXISTS (
	                    SELECT 1
	                    FROM appointment a
	                    WHERE a.patient_id = p.id
	                      AND a.status = 'BOOKED'
	                )
	                THEN 1 ELSE 0
	            END AS has_appointment

	        FROM patient p
	        ORDER BY p.registered_date DESC
	    """;

	    try (Connection con = dataSource.getConnection();
	         PreparedStatement ps = con.prepareStatement(sql);
	         ResultSet rs = ps.executeQuery()) {

	        while (rs.next()) {

	            Patient p = new Patient();
	            p.setId(rs.getInt("id"));
	            p.setFirstName(rs.getString("first_name"));
	            p.setLastName(rs.getString("last_name"));
	            p.setAge(rs.getInt("age"));
	            p.setGender(rs.getString("gender"));
	            p.setPhone(rs.getString("phone"));
	            p.setEmail(rs.getString("email"));
	            p.setAddress(rs.getString("address"));
	            p.setBloodGroup(rs.getString("blood_group"));
	            p.setAllergies(rs.getString("allergies"));
	            p.setMedicalHistory(rs.getString("medical_history"));
	            p.setEmergencyContact(rs.getString("emergency_contact"));
	            p.setRegisteredDate(rs.getTimestamp("registered_date").toLocalDateTime());
	            p.setRegisteredBy(rs.getLong("registered_by"));

	            // NEW FLAG
	            p.setHasAppointment(rs.getInt("has_appointment") == 1);

	            patients.add(p);
	        }

	    } catch (Exception e) {
	        throw new RuntimeException("Error fetching patient list", e);
	    }

	    return patients;
	}


}
