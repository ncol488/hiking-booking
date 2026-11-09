Feature: Cancel Hike
    Cancel hike should allow the hike organizer or an administrator to cancel a hike before it starts.

    Background:
        Given a hike identified by hikeId exists
        And the hike has not started

    Scenario: Successful cancellation by hiking organizer
        Given the signed in user is the organizer of the hike
        And the hike has confirmed and waitlisted sign ups
        When the organizer cancels the hike with reason "Unsafe trail conditions"
        Then the hike status becomes cancelled
        And all confirmed sign ups for the hike are cancelled
        And all waitlisted sign ups for the hike are cancelled
        And the affected hikers are emailed the cancellation reason

    Scenario: Successful cancellation by administrator
        Given an administrator is signed in
        And the hike has confirmed and waitlisted sign ups
        When the administrator cancels the hike with reason "Trail closure"
        Then the hike status becomes cancelled
        And all confirmed sign ups for the hike are cancelled
        And all waitlisted sign ups for the hike are cancelled
        And the affected hikers are emailed the cancellation reason
