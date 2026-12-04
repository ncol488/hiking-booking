package seg3x02.hikingsystem.infrastructure.services

import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Service
import seg3x02.hikingsystem.application.services.EmailService

@Service
class SpringEmailService(
    private val mailSender: JavaMailSender
) : EmailService {

    override fun sendEmail(
        recipient: String,
        subject: String,
        body: String
    ) {
        val message = SimpleMailMessage()
        message.setTo(recipient)
        message.subject = subject
        message.text = body

        mailSender.send(message)
    }
}
