package com.care.service;

import java.sql.SQLException;
import java.util.List;

import com.care.model.Doctor;
import com.care.model.Prescription;

public interface DoctorService {

	public List<Doctor> getDoctorsByDepartment(String department);

	void savePrescription(Prescription prescription) throws SQLException;

	List<Prescription> getPrescriptionsByDoctor(int doctorId) throws SQLException;

	List<Prescription> getAllPrescriptions() throws SQLException;

}
