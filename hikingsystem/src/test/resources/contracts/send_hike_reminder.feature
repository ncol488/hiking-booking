 Feature: Send Hike Reminder
    Background:
      Given a hike exists in the system
      And the hike is scheduled for the following day
      And 1 or more hikers have confirmed signed up for the hike

      #reminder sent with no weather warning
    Scenario: Successful reminder without a weather warning
      Given the weather forecast is available
      And the weather forecast predicts no "rain" or "snow" at the trail starting point
      When the system prepares and sends hike reminders
      Then a reminder is sent to every confirmed hiker
      And each reminder contains:
        | field          |
        | hike_date      |
        | start_time     |
        | trail_name     |
        | starting_point |
      And the reminder does not contain a weather warning

      #reminder sent with weather warning
    Scenario: Successful reminder with a weather warning
      Given the weather forecast is available
      And the weather forecast predicts "rain" or "snow" at the trail starting point
      When the system prepares and sends hike reminders
      Then a reminder is sent to every confirmed hiker
      And each reminder contains:
        | field          |
        | hike_date      |
        | start_time     |
        | trail_name     |
        | starting_point |
        | weather_warning|
      And the reminder contains a weather_warning

  # weather forecast cannot be obtained
    Scenario: Successful reminder without weather forecast
      Given the weather forecast is not available
      When the system prepares and sends hike reminders
      Then a reminder is sent to every confirmed hiker
      And each reminder contains:
        | field          |
        | hike_date      |
        | start_time     |
        | trail_name     |
        | starting_point |
      And the reminder does not contain a weather warning