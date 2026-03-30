package com.care.serviceimpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.care.model.Doctor;
import com.care.model.Prescription;
import com.care.service.DoctorService;

@Service
public class DoctorServiceImpl implements DoctorService {

	@Autowired
	private DataSource dataSource;

	@Override
	public List<Doctor> getDoctorsByDepartment(String department) {

		List<Doctor> doctors = new ArrayList<>();

		String sql = "SELECT id, full_name FROM users WHERE department = ? and role='DOCTOR' ";

		try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql);) {

			ps.setString(1, department);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					Doctor d = new Doctor();
					d.setId(rs.getLong("id"));
					d.setName(rs.getString("full_name"));
					doctors.add(d);
				}
			}

		} catch (SQLException e) {
			throw new RuntimeException("Error fetching doctors by department", e);
		}

		return doctors;
	}

	@Override
	public void savePrescription(Prescription prescription) throws SQLException {

		String sql = "INSERT INTO prescriptions " + "(patient_id, doctor_id, medicine, dosage, notes) "
				+ "VALUES (?, ?, ?, ?, ?)";

		try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setInt(1, prescription.getPatientId());
			ps.setInt(2, prescription.getDoctorId());
			ps.setString(3, prescription.getMedicine());
			ps.setString(4, prescription.getDosage());
			ps.setString(5, prescription.getNotes());

			ps.executeUpdate();
		}
	}

	@Override
	public List<Prescription> getPrescriptionsByDoctor(int doctorId) throws SQLException {

		List<Prescription> prescriptions = new ArrayList<>();

		String sql = """
				SELECT
				    p.id,
				    p.patient_id,
				    p.doctor_id,
				    p.medicine,
				    p.dosage,
				    p.notes,
				    p.prescribed_date,
				    CONCAT(pt.first_name, ' ', pt.last_name) AS patient_name
				FROM prescriptions p
				JOIN users u ON p.doctor_id = u.id
				JOIN patient pt ON p.patient_id = pt.id
				WHERE u.role = 'Doctor'
				  AND u.id = ?
				ORDER BY p.prescribed_date DESC
				""";

		try (Connection conn = dataSource.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setInt(1, doctorId);

			try (ResultSet rs = ps.executeQuery()) {

				while (rs.next()) {
					Prescription prescription = new Prescription();
					prescription.setId(rs.getInt("id"));
					prescription.setPatientId(rs.getInt("patient_id"));
					prescription.setDoctorId(rs.getInt("doctor_id"));
					prescription.setMedicine(rs.getString("medicine"));
					prescription.setDosage(rs.getString("dosage"));
					prescription.setNotes(rs.getString("notes"));
					prescription.setPrescribedDate(rs.getTimestamp("prescribed_date"));
					System.out.println("prescription.setPrescribedDate " + prescription.getPrescribedDate());
					prescription.setPatientName(rs.getString("patient_name"));

					prescriptions.add(prescription);
				}
			}
		}
		return prescriptions;
	}

	@Override
	public List<Prescription> getAllPrescriptions() throws SQLException {

		List<Prescription> prescriptions = new ArrayList<>();

		String sql = """
				SELECT
				    p.id,
				    p.patient_id,
				    p.doctor_id,
				    p.medicine,
				    p.dosage,
				    p.notes,
				    p.prescribed_date,
				    CONCAT(pt.first_name, ' ', pt.last_name) AS patient_name,
				    u.full_name AS doctor_name
				FROM prescriptions p
				JOIN users u ON p.doctor_id = u.id
				JOIN patient pt ON p.patient_id = pt.id
				ORDER BY p.prescribed_date DESC
				""";

		try (Connection conn = dataSource.getConnection();
				PreparedStatement ps = conn.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				Prescription prescription = new Prescription();
				prescription.setId(rs.getInt("id"));
				prescription.setPatientId(rs.getInt("patient_id"));
				prescription.setDoctorId(rs.getInt("doctor_id"));
				prescription.setMedicine(rs.getString("medicine"));
				prescription.setDosage(rs.getString("dosage"));
				prescription.setNotes(rs.getString("notes"));
				prescription.setPrescribedDate(rs.getTimestamp("prescribed_date"));
				prescription.setPatientName(rs.getString("patient_name"));
				prescription.setDoctorName(rs.getString("doctor_name"));

				prescriptions.add(prescription);
			}
		}

		return prescriptions;
	}

}
