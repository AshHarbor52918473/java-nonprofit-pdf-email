package example.report;

public record Report(ReportKind kind, String recipient, String learnerName, int amountCents, int volunteerHours, int campaignResponses) {
    public String subject() {
        return switch (kind) {
            case DONOR_RECEIPT -> "Learning program donor receipt for " + learnerName;
            case VOLUNTEER_REMINDER -> "Volunteer reminder for the learning program";
            case CAMPAIGN_REPORT -> "Campaign learning report for " + learnerName;
        };
    }
}
