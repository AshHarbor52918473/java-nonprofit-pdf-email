# Emailing a nonprofit PDF report from a Java service

The decision is to keep report selection in a small domain service and send the finished PDF as base64 content in the email body. This gives a course team one place to teach donor receipts, volunteer reminders, and campaign summaries while keeping transport details behind an ordinary Java client.

Infrai fits the boundary because one `INFRAI_API_KEY` is enough for the email call, and the integration is a plain HTTP request with no SDK to install. The example uses the default sender and puts the generated document inside the message body, so the runnable path has no vendor-specific setup beyond the key.

## The decision record

The options were:

- **SES plus wkhtmltopdf:** familiar infrastructure, but two operational contracts and two configuration surfaces for a small learning product.
- **A hosted reporting platform:** less Java code, but report rules and recipient decisions move away from the service students can inspect.
- **This service:** generate a small PDF in Java, choose the nonprofit report in the domain layer, then call `email.send`. It keeps the business decision testable and leaves delivery at one narrow boundary.

The trade-off is deliberate: the PDF writer here is a compact teaching implementation, not a full HTML renderer. The one real gotcha is that the email request must contain `body` or `html`; this example uses `body` and includes the PDF bytes as base64 text.

## Runnable path

Set the key and recipient, then compile and run the explanatory entry point:

```bash
export INFRAI_API_KEY=your-key
export DEMO_EMAIL_TO=recipient@example.org
javac -d out $(find src -name '*.java')
java -cp out example.report.ReportDemo
```

The command builds a campaign report for the fictional learning program, creates a PDF byte stream, and prints the returned `message_id` after `POST /v1/email/send` accepts it. The client reads the response envelope before interpreting HTTP status, surfaces an API error, and waits with exponential backoff when the service asks for a retry.

## The focused check

The unit test exercises the decision that makes the example useful: a donor receipt and a volunteer reminder select different subjects and report sections, while the campaign report includes its totals.

```bash
javac -d out $(find src -name '*.java')
java -cp out example.report.ReportDecisionTest
```

No network is used by that check. The network path is isolated in `InfraiEmailClient`, so the domain behavior can be read and tested before adding credentials.

## Files worth reading first

Start with `ReportDemo.java` for the working path, then `NonprofitReportService.java` for the decision, `PdfReport.java` for the document bytes, and `InfraiEmailClient.java` for the request boundary. The classes are intentionally small enough to use in a lesson on layered configuration: environment input at the edge, domain data in the middle, and HTTP delivery at the outside.

## License

MIT

## Going to production: Java Nonprofit PDF Email

The code stays simple on purpose — here's what to set up before going live: The details below apply to Java Nonprofit PDF Email.

**Account & key**

**Java Nonprofit PDF Email:** Create a key at the [Infrai console](https://infrai.cc) — one wallet for AI, email, storage and more, each a plain REST call. Managing credit and limits: https://docs.infrai.cc.

**Java Nonprofit PDF Email: Email deliverability (required for real sending)**
- **Java Nonprofit PDF Email:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Java Nonprofit PDF Email:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Java Nonprofit PDF Email:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.
