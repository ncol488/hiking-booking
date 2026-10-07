Feature: Cancel Hike
    Cancel hike should allow the hike organizer or an administrator to cancel a hike before it starts.

    Background:
        Given a hike identified by hikeId exists
        And the hike has not started

    # organizer successfully cancels their hike
    Scenario: Successful cancellation by hiking organizer
        Given the signed in user is the organizer of the hike
        When the organizer cancels the hike and provides a reason
        Then the hike status becomes cancelled
        And all confirmed sign ups are cancelled
        And all waitlisted sign ups are cancelled
        And the system emails the affected hikers the cancellation reason

    # administrator successfully cancels a hike
    Scenario: Successful cancellation by administrator
        Given an administrator is signed in
        When the administrator cancels the hike and provides a reason
        Then the hike status becomes cancelled
        And all confirmed sign ups are cancelled
        And all waitlisted sign ups are cancelled
        And the system emails the affected hikers the cancellation reason
 
