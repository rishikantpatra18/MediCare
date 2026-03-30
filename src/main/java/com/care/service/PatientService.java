package com.care.service;

import java.util.List;

import com.care.model.Patient;

public interface PatientService {
	
	 public void savePatient(Patient patient);
	 
	  List<Patient> getAllPatients(); 

}
