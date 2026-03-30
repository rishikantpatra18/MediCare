package com.care.controller;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttributes;

import com.care.model.Appointment;
import com.care.model.LoginuserBean;
import com.care.model.Prescription;
import com.care.service.DoctorService;
import com.care.service.StaffService;

@Controller
@SessionAttributes("LoginuserBean")
public class StaffController {

	@Autowired
	private StaffService staffService;

	@Autowired
	private DoctorService doctorService;

	@GetMapping("/employeedashboard")
	public String dashboard(Model model, @ModelAttribute("LoginuserBean") LoginuserBean lub) {
		return "staff/staffdashboard";
	}
	

	@GetMapping("/financedashboard")
	public String financedashboard(Model model, @ModelAttribute("LoginuserBean") LoginuserBean lub) {
		return "accountant/accountantdashboard";
	}

	@PostMapping("/bookappointment")
	public String saveAppointment(Appointment appointment, @ModelAttribute("LoginuserBean") LoginuserBean lub) {
		appointment.setStatus("BOOKED");
		appointment.setBookedDate(LocalDateTime.now());
		appointment.setBookedBy(1L);
		staffService.saveAppointment(appointment);
		return "redirect:/patientlist";
	}

	@GetMapping("/allprescriptions")
	public String viewPrescriptions(Model model, @ModelAttribute("LoginuserBean") LoginuserBean lub)
			throws SQLException {
		List<Prescription> prescriptions = doctorService.getAllPrescriptions();
		model.addAttribute("prescriptions", prescriptions);
		return "staff/allprescription";
	}

}
