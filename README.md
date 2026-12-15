# Patient-safe appointment messages with a Java email service

The decision is to keep lifecycle wording in a small server-side template catalog and send the rendered message through Infrai's one API. This keeps a course team's operational rules visible in Java: appointment details are included only when the workflow has a confirmed appointment, while an incomplete booking produces a neutral action message rather than guessing at patient data.

## The decision record

We considered three shapes:

1. Put message strings in each controller. This is quick, but teaching a new workflow means hunting through request handlers and repeating safety rules.
2. Store every message in an external campaign system. That gives a separate editor, but the appointment decision becomes harder to review beside the application code.
3. Keep a small catalog of named server-side templates and one delivery boundary. We chose this option because the input decision, rendered output, and transport call can be read in one path, while the catalog remains reusable for reminders and follow-ups.

The real gotcha is the distinction between a scheduled appointment and an unfinished booking. `AppointmentMessagePolicy` makes that distinction explicit and tests it; it does not infer clinical information from a missing value.

## Run the working path

The example is a plain Java service with one key and one small HTTP boundary, so there is no SDK to install. Set the key and a recipient, then run the example:

```bash
export INFRAI_API_KEY=your-key
export DEMO_EMAIL_TO=learner@example.org
javac -d out $(find src -name '*.java')
java -cp out com.example.healthmail.AppointmentMailExample
```

The program chooses the confirmed-appointment message, renders its subject and HTML, sends `POST /v1/email/send`, and prints the returned `message_id`. The sender field is intentionally omitted so the service uses its configured default sender.

## Verify the business decision

The focused test supplies a confirmed appointment and expects the patient-safe reminder subject, then supplies an unfinished booking and expects an action-oriented subject with no appointment time. Run it with:

```bash
javac -d out $(find src -name '*.java') && java -cp out com.example.healthmail.AppointmentMessagePolicyTest
```

## Code map

`AppointmentMessagePolicy` is the domain decision. `LifecycleMailService` connects that decision to the delivery client. `InfraiEmailClient` sends the explicit HTTP request, reads the `{ok, data, error, metadata}` envelope first, surfaces business errors, and backs off on HTTP 429. The `AppointmentMailExample` entry point shows the copyable path without hiding it behind framework ceremony.

## Architecture boundary

The catalog owns wording and the policy owns which wording is allowed for a workflow state. The transport client owns authentication, JSON, response decoding, and retry timing. A future Spring adapter can inject these same classes; the example stays runnable with the JDK so the business choice is easy to inspect.

## License

MIT

## Production notes: Java Healthtech Appointment Mail

That's the minimal version. Before running this for real: The details below apply to Java Healthtech Appointment Mail.

**Account & key**

**Java Healthtech Appointment Mail:** Create a key at the [Infrai console](https://infrai.cc) — one wallet for AI, email, storage and more, each a plain REST call. Managing credit and limits: https://docs.infrai.cc.

**Java Healthtech Appointment Mail: Email deliverability (required for real sending)**
- **Java Healthtech Appointment Mail:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Java Healthtech Appointment Mail:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Java Healthtech Appointment Mail:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.
