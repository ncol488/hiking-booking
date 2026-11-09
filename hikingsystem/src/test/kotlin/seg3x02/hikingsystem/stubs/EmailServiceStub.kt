package seg3x02.hikingsystem.contracts.stubs

import seg3x02.hikingsystem.application.services.EmailService

data class SentEmail(
    val recipient: String,
    val subject: String,
    val body: String
)

class EmailServiceStub : EmailService {

    val sentEmails = mutableListOf<SentEmail>()

    override fun sendEmail(
        recipient: String,
        subject: String,
        body: String
    ) {
        sentEmails.add(
            SentEmail(
                recipient = recipient,
                subject = subject,
                body = body
            )
        )
    }

    fun clear() {
        sentEmails.clear()
    }
}
