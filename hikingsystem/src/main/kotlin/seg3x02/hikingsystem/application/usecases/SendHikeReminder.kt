package seg3x02.hikingsystem.application.usecases

import seg3x02.hikingsystem.application.dtos.queries.SendHikeReminderCommand

interface SendHikeReminder {
    fun sendHikeReminder(request: SendHikeReminderCommand)
}
