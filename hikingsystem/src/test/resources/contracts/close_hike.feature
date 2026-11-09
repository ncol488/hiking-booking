Feature: Close Hike
    Close hike should close registration when the registration deadline of a hike is reached.

    Background:
        Given a lifecycle hike identified by hikeId exists

    # registration deadline is reached
    Scenario: Successful closing of hike
        Given the hike registration deadline has been reached
        When the system closes the hike
        Then the hike status becomes closed

    # hiker attempts to sign up after registration has closed
    Scenario: Unsuccessful sign up to closed hike
        Given the hike status is closed
        When a hiker attempts to sign up for the hike
        Then the sign up should not be accepted

    # hiker attempts to cancel after registration has closed
    Scenario: Unsuccessful cancellation after hike is closed
        Given the hike status is closed
        And the hiker has a confirmed or waitlisted sign up
        When the hiker attempts to cancel the sign up
        Then the cancellation should not be accepted
 
