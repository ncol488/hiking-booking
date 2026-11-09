Feature: Send Hike Reminder
    Send hike reminder should notify confirmed hikers one day before a hike.

    Background:
        Given a reminder hike identified by hikeId exists
        And the hike takes place tomorrow
        And the hike has hikers with confirmed sign ups

    Scenario: Send reminder without weather warning
        Given the weather forecast is available
        And the forecast does not predict rain or snow
        When the system sends the hike reminder
        Then every confirmed hiker is emailed a reminder
        And the reminder includes the hike date
        And the reminder includes the hike start time
        And the reminder includes the trail
        And the reminder includes the starting point
        And the reminder does not include a weather warning

    Scenario: Send reminder with rain warning
        Given the weather forecast is available
        And the forecast predicts rain
        When the system sends the hike reminder
        Then every confirmed hiker is emailed a reminder
        And the reminder includes a weather warning

    Scenario: Send reminder with snow warning
        Given the weather forecast is available
        And the forecast predicts snow
        When the system sends the hike reminder
        Then every confirmed hiker is emailed a reminder
        And the reminder includes a weather warning

    Scenario: Send reminder when weather forecast is unavailable
        Given the weather forecast cannot be obtained
        When the system sends the hike reminder
        Then every confirmed hiker is emailed a reminder
        And the reminder does not include a weather warning
