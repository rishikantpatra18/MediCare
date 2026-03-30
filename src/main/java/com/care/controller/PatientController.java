package com.care.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttributes;

import com.care.model.LoginuserBean;
import com.care.model.Patient;
import com.care.service.PatientService;

@Controller
@SessionAttributes("LoginuserBean")
public class PatientController {

	@Autowired
	private PatientService patientService;

	@GetMapping("/newpatient")
	public String showPatientForm(Model model,@ModelAttribute("LoginuserBean") LoginuserBean lub) {
		model.addAttribute("patient", new Patient());
		return "staff/newpatient";
	}

	@PostMapping("/savepatient")
	public String savePatient(@ModelAttribute Patient patient, Model model,@ModelAttribute("LoginuserBean") LoginuserBean lub) {
		patient.setRegisteredDate(LocalDateTime.now());
		patient.setRegisteredBy(1L);
		patientService.savePatient(patient);
		model.addAttribute("success", "Patient registered successfully!");
		return "redirect:/employeedashboard";
	}

	@GetMapping("/patientlist")
	public String getAllPatients(Model model,@ModelAttribute("LoginuserBean") LoginuserBean lub) {
		List<Patient> patients = patientService.getAllPatients();
		model.addAttribute("patients", patients);
		return "staff/patientlist";
	}

}
