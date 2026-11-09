package seg3x02.hikingsystem.application.services

interface EmailService {
    fun sendEmail(
        recipient: String,
        subject: String,
        body: String
    )
}
