package example.report;

public final class ReportDecisionTest {
    public static void main(String[] args) {
        NonprofitReportService service = new NonprofitReportService();
        Report receipt = service.create(ReportKind.DONOR_RECEIPT, "donor@example.org", "Maya", 2500, 0, 0);
        Report reminder = service.create(ReportKind.VOLUNTEER_REMINDER, "volunteer@example.org", "Maya", 0, 18, 0);
        check(receipt.subject().contains("donor receipt"), "receipt subject");
        check(service.section(receipt).contains("2500"), "receipt amount");
        check(service.section(reminder).contains("18"), "reminder hours");
        System.out.println("report decision checks passed");
    }

    private static void check(boolean condition, String name) { if (!condition) throw new AssertionError(name); }
}
