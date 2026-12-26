package example.report;

public final class ReportDemo {
    public static void main(String[] args) throws Exception {
        String recipient = System.getenv("DEMO_EMAIL_TO");
        NonprofitReportService reports = new NonprofitReportService();
        Report report = reports.create(ReportKind.CAMPAIGN_REPORT, recipient, "Maya", 2500, 18, 42);
        byte[] pdf = new PdfReport().render(report, reports.section(report));
        String messageId = new InfraiEmailClient(System.getenv("INFRAI_API_KEY")).send(report, pdf);
        System.out.println("sent campaign report: " + messageId);
    }
}
