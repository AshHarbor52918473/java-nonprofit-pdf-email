package example.report;

import java.nio.charset.StandardCharsets;

public final class PdfReport {
    public byte[] render(Report report, String section) {
        String text = "Report: " + report.subject() + "\\n" + section;
        String stream = "BT /F1 12 Tf 72 720 Td (" + escape(text) + ") Tj ET";
        String pdf = "%PDF-1.4\n1 0 obj<< /Type /Catalog /Pages 2 0 R >>endobj\n"
                + "2 0 obj<< /Type /Pages /Kids [3 0 R] /Count 1 >>endobj\n"
                + "3 0 obj<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Resources<< /Font<< /F1 4 0 R >> >> /Contents 5 0 R >>endobj\n"
                + "4 0 obj<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>endobj\n"
                + "5 0 obj<< /Length " + stream.length() + " >>stream\n" + stream + "\nendstream endobj\n%%EOF";
        return pdf.getBytes(StandardCharsets.US_ASCII);
    }

    private String escape(String value) { return value.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)").replace("\n", " "); }
}
