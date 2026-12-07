package com.academicerp.salary.service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import org.springframework.stereotype.Service;

import com.academicerp.salary.entity.Employee;
import com.academicerp.salary.entity.EmployeeSalary;
import com.academicerp.salary.util.IndianMoney;
import com.academicerp.salary.util.Months;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

/**
 * Renders one month's salary slip as a PDF (OpenPDF).
 * Must be called inside a transaction: employee and department are lazy.
 */
@Service
public class SalarySlipService {

    private static final Color HEADER_BG = new Color(31, 58, 95);
    private static final Color LIGHT_BG = new Color(238, 242, 247);

    private static final Font TITLE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Color.WHITE);
    private static final Font SUBTITLE = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.WHITE);
    private static final Font LABEL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.DARK_GRAY);
    private static final Font VALUE = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);
    private static final Font BOLD = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
    private static final Font SMALL = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY);

    public byte[] render(EmployeeSalary salary) {
        Employee emp = salary.getEmployee();
        YearMonth month = YearMonth.from(salary.getSalaryMonth());

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
        try {
            PdfWriter.getInstance(doc, out);
            doc.addTitle("Salary slip " + Months.label(month));
            doc.open();

            doc.add(header(month));
            doc.add(spacer(10));
            doc.add(employeeDetails(emp, salary));
            doc.add(spacer(12));
            doc.add(payTable(salary));
            doc.add(spacer(10));
            doc.add(netPay(salary.getAmount()));
            doc.add(spacer(18));

            Paragraph note = new Paragraph("This is a computer-generated salary slip and does not need a signature. "
                    + "Generated on " + LocalDate.now(Months.ZONE).format(Months.DATE) + ".", SMALL);
            doc.add(note);
        } catch (DocumentException e) {
            throw new IllegalStateException("Could not build salary slip", e);
        } finally {
            doc.close();
        }
        return out.toByteArray();
    }

    private PdfPTable header(YearMonth month) {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(HEADER_BG);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(12);
        Paragraph title = new Paragraph("Academic ERP - Salary Slip", TITLE);
        title.setAlignment(Element.ALIGN_CENTER);
        Paragraph sub = new Paragraph("Pay period: " + Months.label(month), SUBTITLE);
        sub.setAlignment(Element.ALIGN_CENTER);
        cell.addElement(title);
        cell.addElement(sub);
        t.addCell(cell);
        return t;
    }

    private PdfPTable employeeDetails(Employee emp, EmployeeSalary salary) {
        PdfPTable t = new PdfPTable(new float[]{1.2f, 2f, 1.2f, 2f});
        t.setWidthPercentage(100);
        addPair(t, "Employee ID", String.valueOf(emp.getId()));
        addPair(t, "Name", emp.getFullName());
        addPair(t, "Designation", nullToDash(emp.getTitle()));
        addPair(t, "Department", emp.getDepartment() == null ? "-" : emp.getDepartment().getName());
        addPair(t, "Email", emp.getEmail());
        addPair(t, "Payment date", salary.getPaymentDate().format(Months.DATE));
        addPair(t, "Slip no.", "SAL-" + salary.getId());
        addPair(t, "Remarks", nullToDash(salary.getDescription()));
        return t;
    }

    private PdfPTable payTable(EmployeeSalary s) {
        PdfPTable t = new PdfPTable(new float[]{2.2f, 1.3f, 2.2f, 1.3f});
        t.setWidthPercentage(100);
        headCell(t, "Earnings");
        headCell(t, "Amount (Rs.)");
        headCell(t, "Deductions");
        headCell(t, "Amount (Rs.)");

        row(t, "Basic pay", s.getBasicPay(), "Tax, PF and other deductions", s.getDeductions());
        row(t, "Allowances", s.getAllowances(), "", null);

        PdfPCell grossLabel = cell(new Phrase("Gross earnings", BOLD), LIGHT_BG);
        PdfPCell grossValue = amountCell(s.getGrossPay(), BOLD, LIGHT_BG);
        PdfPCell dedLabel = cell(new Phrase("Total deductions", BOLD), LIGHT_BG);
        PdfPCell dedValue = amountCell(s.getDeductions(), BOLD, LIGHT_BG);
        t.addCell(grossLabel);
        t.addCell(grossValue);
        t.addCell(dedLabel);
        t.addCell(dedValue);
        return t;
    }

    private PdfPTable netPay(BigDecimal amount) {
        PdfPTable t = new PdfPTable(new float[]{1.5f, 3f});
        t.setWidthPercentage(100);
        t.addCell(cell(new Phrase("Net pay", BOLD), LIGHT_BG));
        t.addCell(cell(new Phrase("Rs. " + IndianMoney.format(amount), BOLD), LIGHT_BG));
        t.addCell(cell(new Phrase("In words", LABEL), null));
        t.addCell(cell(new Phrase(IndianMoney.inWords(amount), VALUE), null));
        return t;
    }

    // ---- small cell helpers ----

    private void addPair(PdfPTable t, String label, String value) {
        t.addCell(cell(new Phrase(label, LABEL), LIGHT_BG));
        t.addCell(cell(new Phrase(value, VALUE), null));
    }

    private void headCell(PdfPTable t, String text) {
        PdfPCell c = cell(new Phrase(text, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE)), HEADER_BG);
        t.addCell(c);
    }

    private void row(PdfPTable t, String earning, BigDecimal earningAmount, String deduction, BigDecimal deductionAmount) {
        t.addCell(cell(new Phrase(earning, VALUE), null));
        t.addCell(amountCell(earningAmount, VALUE, null));
        t.addCell(cell(new Phrase(deduction, VALUE), null));
        t.addCell(amountCell(deductionAmount, VALUE, null));
    }

    private PdfPCell amountCell(BigDecimal amount, Font font, Color bg) {
        PdfPCell c = cell(new Phrase(amount == null ? "" : IndianMoney.format(amount), font), bg);
        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
        return c;
    }

    private PdfPCell cell(Phrase phrase, Color bg) {
        PdfPCell c = new PdfPCell(phrase);
        c.setPadding(6);
        c.setBorderColor(Color.LIGHT_GRAY);
        if (bg != null) {
            c.setBackgroundColor(bg);
        }
        return c;
    }

    private Paragraph spacer(float height) {
        Paragraph p = new Paragraph(" ");
        p.setSpacingAfter(height - 10 > 0 ? height - 10 : 0);
        return p;
    }

    private String nullToDash(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }
}
