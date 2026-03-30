package com.care.service;

import java.util.List;

import com.care.model.Appointment;
import com.care.model.BillRequest;
import com.care.model.Prescription;

public interface AppointmentService {

	List<Appointment> getAppointmentList() throws Exception;

	List<Appointment> getPatientListByDoctorId(int doctorId) throws Exception;

	List<Appointment> getAppointmentListByDoctorId(int doctorId) throws Exception;

	List<Prescription> getPrescriptions(int patientId, int doctorId);
	
	public byte[] generateBillPdf(long billId, BillRequest req) throws Exception ;
	
	public long insertBill(BillRequest req);
	
	public List<Appointment> getBillingAppointmentList() throws Exception;
	
	public BillRequest getBillRequestByBillId(long billId) throws Exception;

}
