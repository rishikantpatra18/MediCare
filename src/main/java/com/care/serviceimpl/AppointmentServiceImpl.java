package com.care.serviceimpl;

import java.io.ByteArrayOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.care.model.Appointment;
import com.care.model.BillRequest;
import com.care.model.Prescription;
import com.care.service.AppointmentService;
import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

@Service
public class AppointmentServiceImpl implements AppointmentService {

	@Autowired
	private DataSource dataSource;

	@Override
	public List<Appointment> getAppointmentList() throws Exception {

		List<Appointment> list = new ArrayList<>();

		String sql = """
				    SELECT
				        a.id AS appointmentid,
				        a.patient_id AS patientId,
				        a.doctor_id AS doctorId,
				        a.appointment_date,
				        a.appointment_time,
				        a.department,
				        a.reason,
				        a.status,
				        a.booked_date,
				        a.booked_by,

				        CONCAT(p.first_name, ' ', p.last_name) AS patientName,
				        p.phone AS patientPhone,
				        p.gender,
				        p.age,

				        u.full_name AS doctorName,
				        u.specialization,
				        u.department AS doctorDepartment,
				        u.phone AS doctorPhone,

				        CASE
				            WHEN EXISTS (
				                SELECT 1
				                FROM prescriptions pr
				                WHERE pr.patient_id = a.patient_id
				                  AND pr.doctor_id = a.doctor_id
				            )
				            THEN 1 ELSE 0
				        END AS hasPrescription

				    FROM appointment a
				    JOIN patient p ON a.patient_id = p.id
				    JOIN users u ON a.doctor_id = u.id

				    ORDER BY a.appointment_date DESC, a.appointment_time DESC
				""";

		try (Connection con = dataSource.getConnection();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				Appointment a = new Appointment();

				a.setAppointmentid(rs.getInt("appointmentid"));
				a.setPatientId(rs.getInt("patientId"));
				a.setDoctorId(rs.getInt("doctorId"));

				a.setAppointmentDate(rs.getDate("appointment_date").toLocalDate());
				a.setAppointmentTime(rs.getTime("appointment_time").toLocalTime());

				a.setDepartment(rs.getString("department"));
				a.setReason(rs.getString("reason"));
				a.setStatus(rs.getString("status"));

				Timestamp bookedTs = rs.getTimestamp("booked_date");
				if (bookedTs != null) {
					a.setBookedDate(bookedTs.toLocalDateTime());
				}

				a.setBookedBy(rs.getLong("booked_by"));

				// Patient info
				a.setPatientName(rs.getString("patientName"));
				a.setPatientPhone(rs.getString("patientPhone"));
				a.setGender(rs.getString("gender"));
				a.setAge(rs.getInt("age"));

				// Doctor info
				a.setDoctorName(rs.getString("doctorName"));
				a.setSpecialization(rs.getString("specialization"));
				a.setDoctorDepartment(rs.getString("doctorDepartment"));
				a.setDoctorPhone(rs.getString("doctorPhone"));
				a.setHasPrescription(rs.getInt("hasPrescription") == 1);

				list.add(a);
			}
		}

		return list;
	}

	@Override
	public List<Appointment> getBillingAppointmentList() throws Exception {

		List<Appointment> list = new ArrayList<>();

		String sql = """
									SELECT
				    a.id AS appointmentid,
				    a.patient_id AS patientId,
				    a.doctor_id AS doctorId,

				    a.appointment_date,
				    a.appointment_time,
				    a.department,
				    a.reason,
				    a.status,
				    a.booked_date,
				    a.booked_by,

				    CONCAT(p.first_name, ' ', p.last_name) AS patientName,
				    p.phone AS patientPhone,
				    p.gender,
				    p.age,

				    u.full_name AS doctorName,
				    u.specialization,
				    u.department AS doctorDepartment,
				    u.phone AS doctorPhone,

				    pr.id AS prescriptionId,

				    CASE
				        WHEN pr.id IS NOT NULL THEN 1 ELSE 0
				    END AS hasPrescription,

				    pb.bill_id AS billId,
				    pb.status AS billStatus,

				    CASE
				        WHEN pb.status = 'PAID' THEN 1 ELSE 0
				    END AS paid

				FROM appointment a
				JOIN patient p ON a.patient_id = p.id
				JOIN users u ON a.doctor_id = u.id

				LEFT JOIN prescriptions pr
				       ON pr.patient_id = a.patient_id
				      AND pr.doctor_id = a.doctor_id

				LEFT JOIN patient_bills pb
				       ON pb.prescription_id = pr.id

				ORDER BY a.appointment_date DESC, a.appointment_time DESC;

								""";

		try (Connection con = dataSource.getConnection();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {

				Appointment a = new Appointment();

				a.setAppointmentid(rs.getInt("appointmentid"));
				a.setPatientId(rs.getInt("patientId"));
				a.setDoctorId(rs.getInt("doctorId"));

				a.setPrescriptionId(rs.getInt("prescriptionId"));
				a.setHasPrescription(rs.getInt("hasPrescription") == 1);

				a.setAppointmentDate(rs.getDate("appointment_date").toLocalDate());
				a.setAppointmentTime(rs.getTime("appointment_time").toLocalTime());
				a.setDepartment(rs.getString("department"));
				a.setReason(rs.getString("reason"));
				a.setStatus(rs.getString("status"));

				Timestamp bookedTs = rs.getTimestamp("booked_date");
				if (bookedTs != null) {
					a.setBookedDate(bookedTs.toLocalDateTime());
				}

				a.setBookedBy(rs.getLong("booked_by"));

				a.setPatientName(rs.getString("patientName"));
				a.setPatientPhone(rs.getString("patientPhone"));
				a.setGender(rs.getString("gender"));
				a.setAge(rs.getInt("age"));

				a.setDoctorName(rs.getString("doctorName"));
				a.setSpecialization(rs.getString("specialization"));
				a.setDoctorDepartment(rs.getString("doctorDepartment"));
				a.setDoctorPhone(rs.getString("doctorPhone"));
				a.setHasPrescription(rs.getInt("hasPrescription") == 1);

				a.setBillId(rs.getLong("billId"));
				a.setBillStatus(rs.getString("billStatus"));
				a.setPaid(rs.getInt("paid") == 1);

				list.add(a);
			}
		}

		return list;
	}

	@Override
	public List<Appointment> getAppointmentListByDoctorId(int doctorId) throws Exception {

		List<Appointment> list = new ArrayList<>();

		String sql = """
								SELECT
				    a.id AS appointmentid,
				    a.patient_id AS patientId,
				    a.doctor_id AS doctorId,
				    a.appointment_date,
				    a.appointment_time,
				    a.department,
				    a.reason,
				    a.status,
				    a.booked_date,
				    a.booked_by,

				    CONCAT(p.first_name, ' ', p.last_name) AS patientName,
				    p.phone AS patientPhone,
				    p.gender,
				    p.age,

				    u.full_name AS doctorName,
				    u.specialization,
				    u.department AS doctorDepartment,
				    u.phone AS doctorPhone,

				    EXISTS (
				        SELECT 1
				        FROM prescriptions pr
				        WHERE pr.patient_id = a.patient_id
				          AND pr.doctor_id = a.doctor_id
				          AND DATE(pr.prescribed_date) = a.appointment_date
				    ) AS prescribed

				FROM appointment a
				JOIN patient p ON a.patient_id = p.id
				JOIN users u ON a.doctor_id = u.id

				WHERE a.doctor_id = ?
				  AND a.appointment_date = CURRENT_DATE

				ORDER BY a.appointment_time DESC;

								""";

		try (Connection con = dataSource.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setLong(1, doctorId);

			try (ResultSet rs = ps.executeQuery()) {

				while (rs.next()) {
					Appointment a = new Appointment();

					a.setAppointmentid(rs.getInt("appointmentid"));
					a.setPatientId(rs.getInt("patientId"));
					a.setDoctorId(rs.getInt("doctorId"));

					a.setAppointmentDate(rs.getDate("appointment_date").toLocalDate());
					a.setAppointmentTime(rs.getTime("appointment_time").toLocalTime());

					a.setDepartment(rs.getString("department"));
					a.setReason(rs.getString("reason"));
					a.setStatus(rs.getString("status"));

					Timestamp bookedTs = rs.getTimestamp("booked_date");
					if (bookedTs != null) {
						a.setBookedDate(bookedTs.toLocalDateTime());
					}

					a.setBookedBy(rs.getLong("booked_by"));

					// Patient info
					a.setPatientName(rs.getString("patientName"));
					a.setPatientPhone(rs.getString("patientPhone"));
					a.setGender(rs.getString("gender"));
					a.setAge(rs.getInt("age"));

					// Doctor info
					a.setDoctorName(rs.getString("doctorName"));
					a.setSpecialization(rs.getString("specialization"));
					a.setDoctorDepartment(rs.getString("doctorDepartment"));
					a.setDoctorPhone(rs.getString("doctorPhone"));

					a.setPrescribed(rs.getInt("prescribed"));

					list.add(a);
				}
			}
		}

		return list;
	}

	@Override
	public List<Appointment> getPatientListByDoctorId(int doctorId) throws Exception {

		List<Appointment> list = new ArrayList<>();

		String sql = """
				    SELECT
				        a.id AS appointmentid,a.patient_id AS patientId,a.doctor_id AS doctorId,
				        a.appointment_date,a.appointment_time,a.department,a.reason,a.status,
				        a.booked_date,a.booked_by,CONCAT(p.first_name, ' ', p.last_name) AS patientName,
				        p.phone AS patientPhone,p.gender,
				        p.age,u.full_name AS doctorName,u.specialization,u.department AS doctorDepartment,
				        u.phone AS doctorPhone FROM appointment a JOIN patient p ON a.patient_id = p.id
				        JOIN users u   ON a.doctor_id  = u.id WHERE a.doctor_id = ?
				    ORDER BY a.appointment_date DESC, a.appointment_time DESC
				""";

		try (Connection con = dataSource.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			// 🔑 pass doctorId here
			ps.setLong(1, doctorId);

			try (ResultSet rs = ps.executeQuery()) {

				while (rs.next()) {
					Appointment a = new Appointment();

					a.setAppointmentid(rs.getInt("appointmentid"));
					a.setPatientId(rs.getInt("patientId"));
					a.setDoctorId(rs.getInt("doctorId"));

					a.setAppointmentDate(rs.getDate("appointment_date").toLocalDate());
					a.setAppointmentTime(rs.getTime("appointment_time").toLocalTime());

					a.setDepartment(rs.getString("department"));
					a.setReason(rs.getString("reason"));
					a.setStatus(rs.getString("status"));

					Timestamp bookedTs = rs.getTimestamp("booked_date");
					if (bookedTs != null) {
						a.setBookedDate(bookedTs.toLocalDateTime());
					}

					a.setBookedBy(rs.getLong("booked_by"));

					// Patient info
					a.setPatientName(rs.getString("patientName"));
					a.setPatientPhone(rs.getString("patientPhone"));
					a.setGender(rs.getString("gender"));
					a.setAge(rs.getInt("age"));

					// Doctor info
					a.setDoctorName(rs.getString("doctorName"));
					a.setSpecialization(rs.getString("specialization"));
					a.setDoctorDepartment(rs.getString("doctorDepartment"));
					a.setDoctorPhone(rs.getString("doctorPhone"));

					list.add(a);
				}
			}
		}

		return list;
	}

	@Override
	public List<Prescription> getPrescriptions(int patientId, int doctorId) {

		List<Prescription> list = new ArrayList<>();

		String sql = """
				    SELECT id, medicine, dosage, notes
				    FROM prescriptions
				    WHERE patient_id = ? AND doctor_id = ?
				    ORDER BY prescribed_date DESC
				""";

		try (Connection con = dataSource.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, patientId);
			ps.setInt(2, doctorId);

			ResultSet rs = ps.executeQuery();

			while (rs.next()) {
				Prescription p = new Prescription();
				p.setId(rs.getInt("id"));
				p.setMedicine(rs.getString("medicine"));
				p.setDosage(rs.getString("dosage"));
				p.setNotes(rs.getString("notes"));
				list.add(p);
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		}

		return list;
	}

	@Override
	public byte[] generateBillPdf(long billId, BillRequest req) throws Exception {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();

		PdfWriter writer = new PdfWriter(baos);
		PdfDocument pdf = new PdfDocument(writer);
		Document document = new Document(pdf, PageSize.A4, false);

		PdfFont bold = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD);
		PdfFont regular = PdfFontFactory.createFont(StandardFonts.HELVETICA);

		Paragraph hospitalName = new Paragraph("MEDICARE HOSPITAL").setFont(bold).setFontSize(18)
				.setTextAlignment(TextAlignment.CENTER);
		document.add(hospitalName);

		Paragraph billTitle = new Paragraph("Patient Bill").setFont(bold).setFontSize(14)
				.setTextAlignment(TextAlignment.CENTER).setMarginBottom(20);
		document.add(billTitle);

		// Patient & Bill Info Table
		Table infoTable = new Table(new float[] { 1, 2 });
		infoTable.setWidth(UnitValue.createPercentValue(50));
		infoTable.addCell(new Cell().add(new Paragraph("Bill ID")).setBorder(Border.NO_BORDER).setFont(bold));
		infoTable.addCell(new Cell().add(new Paragraph(String.valueOf(billId))).setBorder(Border.NO_BORDER));

		infoTable.addCell(new Cell().add(new Paragraph("Date")).setBorder(Border.NO_BORDER).setFont(bold));
		infoTable.addCell(new Cell().add(new Paragraph(LocalDate.now().toString())).setBorder(Border.NO_BORDER));

		infoTable.addCell(new Cell().add(new Paragraph("Patient Name")).setBorder(Border.NO_BORDER).setFont(bold));
		infoTable.addCell(new Cell().add(new Paragraph(req.getPatientName() != null ? req.getPatientName() : "-"))
				.setBorder(Border.NO_BORDER));

		document.add(infoTable);
		document.add(new Paragraph("\n"));

		float[] columnWidths = { 3, 2, 3, 2 };
		Table table = new Table(columnWidths);
		table.setWidth(UnitValue.createPercentValue(100));

		String[] headers = { "Medicine", "Dosage", "Notes", "Amount (₹)" };
		for (String header : headers) {
			Cell cell = new Cell().add(new Paragraph(header).setFont(bold));
			cell.setBackgroundColor(ColorConstants.LIGHT_GRAY);
			cell.setTextAlignment(TextAlignment.CENTER);
			cell.setPadding(5);
			table.addHeaderCell(cell);
		}

		// Table Data
		List<Prescription> prescriptions = req.getPrescriptions();
		if (prescriptions != null && !prescriptions.isEmpty()) {
			for (Prescription p : prescriptions) {
				table.addCell(
						new Cell().add(new Paragraph(p.getMedicine() != null ? p.getMedicine() : "-")).setPadding(5));
				table.addCell(new Cell().add(new Paragraph(p.getDosage() != null ? p.getDosage() : "-")).setPadding(5));
				table.addCell(new Cell().add(new Paragraph(p.getNotes() != null ? p.getNotes() : "-")).setPadding(5));
				table.addCell(new Cell().add(new Paragraph(String.valueOf(p.getAmount())))
						.setTextAlignment(TextAlignment.RIGHT).setPadding(5));
			}
		} else {
			Cell cell = new Cell(1, 4).add(new Paragraph("No prescriptions available"))
					.setTextAlignment(TextAlignment.CENTER).setPadding(10);
			table.addCell(cell);
		}

		document.add(table);

		// --- Summary Table ---
		document.add(new Paragraph("\n")); // spacing
		Table summaryTable = new Table(new float[] { 3, 2 });
		summaryTable.setWidth(UnitValue.createPercentValue(30));
		summaryTable.setHorizontalAlignment(HorizontalAlignment.RIGHT);

		summaryTable.addCell(new Cell().add(new Paragraph("Subtotal")).setBorder(Border.NO_BORDER));
		summaryTable.addCell(new Cell().add(new Paragraph("₹ " + req.getSubtotal())).setBorder(Border.NO_BORDER)
				.setTextAlignment(TextAlignment.RIGHT));

		summaryTable.addCell(
				new Cell().add(new Paragraph("GST (" + req.getGstPercent() + "%)")).setBorder(Border.NO_BORDER));
		summaryTable.addCell(new Cell().add(new Paragraph("₹ " + req.getGstAmount())).setBorder(Border.NO_BORDER)
				.setTextAlignment(TextAlignment.RIGHT));

		summaryTable.addCell(new Cell().add(new Paragraph("Total Amount")).setBold().setBorder(Border.NO_BORDER));
		summaryTable.addCell(new Cell().add(new Paragraph("₹ " + req.getTotalAmount())).setBold()
				.setBorder(Border.NO_BORDER).setTextAlignment(TextAlignment.RIGHT));

		document.add(summaryTable);

		document.close();
		return baos.toByteArray();
	}

	@Override
	public long insertBill(BillRequest req) {

		String sql = """
				  INSERT INTO patient_bills
				  (patient_id, doctor_id, appointment_id, prescription_id,
				   subtotal, gst_percent, gst_amount, total_amount)
				  VALUES (?, ?, ?, ?, ?, ?, ?, ?)
				""";

		try (Connection con = dataSource.getConnection();
				PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

			ps.setLong(1, req.getPatientId());
			ps.setLong(2, req.getDoctorId());
			ps.setLong(3, req.getAppointmentId());
			ps.setLong(4, req.getPrescriptionId());
			ps.setBigDecimal(5, req.getSubtotal());
			ps.setBigDecimal(6, req.getGstPercent());
			ps.setBigDecimal(7, req.getGstAmount());
			ps.setBigDecimal(8, req.getTotalAmount());

			ps.executeUpdate();

			ResultSet rs = ps.getGeneratedKeys();
			if (rs.next())
				return rs.getLong(1);

		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return 0;
	}

	@Override
	public BillRequest getBillRequestByBillId(long billId) throws Exception {

		BillRequest req = new BillRequest();
		long prescriptionId;

		// -----------------------------
		// 1️⃣ Bill + Patient Details
		// -----------------------------
		String billSql = """
					SELECT
					    pb.subtotal,
					    pb.gst_percent,
					    pb.gst_amount,
					    pb.total_amount,
					    pb.prescription_id,
					    CONCAT(p.first_name, ' ', IFNULL(p.last_name, '')) AS patientName
					FROM patient_bills pb
					JOIN patient p ON pb.patient_id = p.id
					WHERE pb.bill_id = ?
				""";

		try (Connection con = dataSource.getConnection(); PreparedStatement ps = con.prepareStatement(billSql)) {

			ps.setLong(1, billId);

			try (ResultSet rs = ps.executeQuery()) {
				if (!rs.next()) {
					throw new RuntimeException("Bill not found for ID: " + billId);
				}

				req.setPatientName(rs.getString("patientName"));
				req.setSubtotal(rs.getBigDecimal("subtotal"));
				req.setGstPercent(rs.getBigDecimal("gst_percent"));
				req.setGstAmount(rs.getBigDecimal("gst_amount"));
				req.setTotalAmount(rs.getBigDecimal("total_amount"));

				prescriptionId = rs.getLong("prescription_id");
			}
		}

		// -----------------------------
		// 2️⃣ Prescription Details
		// -----------------------------
		String prescriptionSql = """
					SELECT
					    medicine,
					    dosage,
					    notes
					FROM prescriptions
					WHERE id = ?
				""";

		List<Prescription> prescriptions = new ArrayList<>();

		try (Connection con = dataSource.getConnection();
				PreparedStatement ps = con.prepareStatement(prescriptionSql)) {

			ps.setLong(1, prescriptionId);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					Prescription p = new Prescription();
					p.setMedicine(rs.getString("medicine"));
					p.setDosage(rs.getString("dosage"));
					p.setNotes(rs.getString("notes"));

					// ⚠️ Amount is not stored per medicine in DB
					// Setting 0.0 to avoid null/format issues in PDF
					p.setAmount(0.0);

					prescriptions.add(p);
				}
			}
		}

		req.setPrescriptions(prescriptions);

		return req;
	}

}
