package com.care.controller;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttributes;

import com.care.model.Appointment;
import com.care.model.Doctor;
import com.care.model.LoginuserBean;
import com.care.model.Prescription;
import com.care.service.AppointmentService;
import com.care.service.DoctorService;

@Controller
@SessionAttributes("LoginuserBean")
public class DoctorController {

	@Autowired
	private DoctorService doctorService;

	@Autowired
	private AppointmentService appointmentService;

//	@GetMapping("/doctordashboard")
//	public String dashboard(Model model) {
//		return "doctor/doctordashboard";
//	}

	@GetMapping("/doctordashboard")
	public String doctorDashboard(Model model, @ModelAttribute("LoginuserBean") LoginuserBean lub) {
		// Add model attributes for doctor dashboard
		model.addAttribute("doctorName", "Dr. John Doe");
		model.addAttribute("specialization", "Cardiologist");
		model.addAttribute("appointmentCount", 15);
		model.addAttribute("patientCount", 245);
		model.addAttribute("pendingPrescriptions", 8);
		model.addAttribute("todayEarnings", "$2,850");

		// Add today's appointments
		List<Map<String, String>> todayAppointments = new ArrayList<>();

		Map<String, String> app1 = new HashMap<>();
		app1.put("patientName", "Sarah Johnson");
		app1.put("time", "09:00 AM");
		app1.put("type", "Consultation");
		app1.put("status", "Confirmed");
		todayAppointments.add(app1);

		Map<String, String> app2 = new HashMap<>();
		app2.put("patientName", "Michael Chen");
		app2.put("time", "10:30 AM");
		app2.put("type", "Follow-up");
		app2.put("status", "Confirmed");
		todayAppointments.add(app2);

		Map<String, String> app3 = new HashMap<>();
		app3.put("patientName", "Robert Wilson");
		app3.put("time", "02:00 PM");
		app3.put("type", "Procedure");
		app3.put("status", "Pending");
		todayAppointments.add(app3);

		Map<String, String> app4 = new HashMap<>();
		app4.put("patientName", "Emma Davis");
		app4.put("time", "04:15 PM");
		app4.put("type", "Consultation");
		app4.put("status", "Confirmed");
		todayAppointments.add(app4);

		model.addAttribute("todayAppointments", todayAppointments);

		return "doctor/doctordashboard";
	}

	@GetMapping("/doctorbydeparment")
	@ResponseBody
	public List<Doctor> getDoctorsByDepartment(@RequestParam("department") String department,
			@ModelAttribute("LoginuserBean") LoginuserBean lub, Model model) {
		return doctorService.getDoctorsByDepartment(department);
	}

	@PostMapping("/saveprescription")
	public String savePrescription(@ModelAttribute Prescription prescription,
			@ModelAttribute("LoginuserBean") LoginuserBean lub) throws SQLException {
		int doctId = lub.getLoginId();
		prescription.setDoctorId(doctId);
		doctorService.savePrescription(prescription);
		return "redirect:/doctordashboard";
	}

	@GetMapping("/docByprescriptions")
	public String viewPrescriptions(Model model, @ModelAttribute("LoginuserBean") LoginuserBean lub)
			throws SQLException {
		int docId = lub.getLoginId();
		List<Prescription> prescriptions = doctorService.getPrescriptionsByDoctor(docId);
		model.addAttribute("prescriptions", prescriptions);
		return "doctor/docprescription";
	}

	@GetMapping("/appointmentbydoctor")
	public String getDoctorAppointmentsByParam(@ModelAttribute("LoginuserBean") LoginuserBean lub, Model model)
			throws Exception {
		List<Appointment> appointments = appointmentService.getAppointmentListByDoctorId(lub.getLoginId());
		model.addAttribute("appointments", appointments);
		return "doctor/doctorappointments";
	}

	@GetMapping("/docassignpatients")
	public String getDoctorpatientsByParam(@ModelAttribute("LoginuserBean") LoginuserBean lub, Model model)
			throws Exception {
		List<Appointment> appointments = appointmentService.getPatientListByDoctorId(lub.getLoginId());
		model.addAttribute("appointments", appointments);
		return "doctor/docpatients";
	}

}
