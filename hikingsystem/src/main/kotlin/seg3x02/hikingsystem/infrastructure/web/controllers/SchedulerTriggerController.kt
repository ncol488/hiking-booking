package seg3x02.hikingsystem.infrastructure.web.controllers

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RestController
import seg3x02.hikingsystem.infrastructure.scheduling.CloseHikeScheduler
import seg3x02.hikingsystem.infrastructure.scheduling.SendHikeReminderScheduler

data class SchedulerTriggerResponse(
    val message: String
)

@RestController
class SchedulerTriggerController(
    private val closeHikeScheduler: CloseHikeScheduler,
    private val sendHikeReminderScheduler: SendHikeReminderScheduler
) {

    @PostMapping("/api/admin/triggers/close-hikes")
    fun triggerCloseHikes(): ResponseEntity<SchedulerTriggerResponse> {
        closeHikeScheduler.closeExpiredHikes()

        return ResponseEntity.ok(
            SchedulerTriggerResponse(
                message = "Close Hike scheduler triggered successfully"
            )
        )
    }

    @PostMapping("/api/admin/triggers/hike-reminders")
    fun triggerHikeReminders(): ResponseEntity<SchedulerTriggerResponse> {
        sendHikeReminderScheduler.sendUpcomingHikeReminders()

        return ResponseEntity.ok(
            SchedulerTriggerResponse(
                message = "Send Hike Reminder scheduler triggered successfully"
            )
        )
    }
}
