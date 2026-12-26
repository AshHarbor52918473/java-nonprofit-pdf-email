package example.report;

public final class NonprofitReportService {
    public Report create(ReportKind kind, String recipient, String learnerName, int amountCents, int volunteerHours, int campaignResponses) {
        if (recipient == null || recipient.isBlank()) throw new IllegalArgumentException("recipient is required");
        if (learnerName == null || learnerName.isBlank()) throw new IllegalArgumentException("learnerName is required");
        return new Report(kind, recipient, learnerName, amountCents, volunteerHours, campaignResponses);
    }

    public String section(Report report) {
        return switch (report.kind()) {
            case DONOR_RECEIPT -> "Thank you for supporting " + report.learnerName() + "; receipt amount cents: " + report.amountCents();
            case VOLUNTEER_REMINDER -> "Please bring your learner check-in notes; recorded volunteer hours: " + report.volunteerHours();
            case CAMPAIGN_REPORT -> "Learner responses: " + report.campaignResponses() + "; volunteer hours: " + report.volunteerHours();
        };
    }
}
