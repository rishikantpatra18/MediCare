package com.care.controller;

import java.io.OutputStream;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttributes;

import com.care.model.Appointment;
import com.care.model.BillRequest;
import com.care.model.LoginuserBean;
import com.care.model.Prescription;
import com.care.service.AppointmentService;

import jakarta.servlet.http.HttpServletResponse;

@Controller
@SessionAttributes("LoginuserBean")
public class AppointmentController {

	@Autowired
	private AppointmentService appointmentService;

	@GetMapping("/appointmentlist")
	public String appointmentList(Model model, @ModelAttribute("LoginuserBean") LoginuserBean lub) throws Exception {
		List<Appointment> appointments = appointmentService.getAppointmentList();
		model.addAttribute("appointments", appointments);
		return "staff/appointmentlist";
	}

	@GetMapping("/allappointment")
	public String allappointmentList(Model model, @ModelAttribute("LoginuserBean") LoginuserBean lub) throws Exception {
		List<Appointment> appointments = appointmentService.getAppointmentList();
		model.addAttribute("appointments", appointments);
		return "user/allappointmentlist";
	}

	@GetMapping("/billappointment")
	public String billappointmentList(Model model, @ModelAttribute("LoginuserBean") LoginuserBean lub)
			throws Exception {
		List<Appointment> appointments = appointmentService.getBillingAppointmentList();
		model.addAttribute("appointments", appointments);
		return "accountant/billpatient";
	}

	@GetMapping("/billingpat")
	@ResponseBody
	public List<Prescription> getPrescriptions(@ModelAttribute("LoginuserBean") LoginuserBean lub,
			@RequestParam("patientId") int patientId, @RequestParam("doctorId") int doctorId) {
		return appointmentService.getPrescriptions(patientId, doctorId);
	}

	@PostMapping(value = "/generatebill")
	public void generateBill(@RequestBody BillRequest request, HttpServletResponse response) throws Exception {
		appointmentService.insertBill(request);
	}

	@GetMapping("/billing/bill/pdf/{billId}")
	public void downloadBillPdf(@PathVariable("billId") long billId, HttpServletResponse response) throws Exception {

		// 👉 Fetch BillRequest (patient, prescription, amounts, etc.)
		BillRequest req = appointmentService.getBillRequestByBillId(billId);

		byte[] pdfBytes = appointmentService.generateBillPdf(billId, req);

		response.setContentType("application/pdf");
		response.setHeader("Content-Disposition", "inline; filename=bill-" + billId + ".pdf");
		response.setContentLength(pdfBytes.length);

		OutputStream os = response.getOutputStream();
		os.write(pdfBytes);
		os.flush();
	}

}
