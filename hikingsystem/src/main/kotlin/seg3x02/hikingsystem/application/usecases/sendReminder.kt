package seg3x02.hikingsystem.application.usecases

import seg3x02.hikingsystem.application.dtos.queries.SendHikeReminderDto

interface SendReminder {
    fun sendReminder(request: SendHikeReminderDto)

}
