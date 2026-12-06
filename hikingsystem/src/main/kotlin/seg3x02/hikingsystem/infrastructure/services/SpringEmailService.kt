package seg3x02.hikingsystem.infrastructure.services

import org.slf4j.LoggerFactory
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Service
import seg3x02.hikingsystem.application.services.EmailService

@Service
class SpringEmailService(
    private val mailSender: JavaMailSender
) : EmailService {

    private val logger = LoggerFactory.getLogger(SpringEmailService::class.java)

    override fun sendEmail(
        recipient: String,
        subject: String,
        body: String
    ) {
        try {
            val message = SimpleMailMessage()
            message.setTo(recipient)
            message.subject = subject
            message.text = body

            mailSender.send(message)
        } catch (exception: Exception) {
            logger.warn(
                "Unable to send email to {}: {}",
                recipient,
                exception.message
            )
        }
    }
}
