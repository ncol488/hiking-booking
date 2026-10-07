 Feature: Browse Hikes
    Browse hikes should allow a visitor or registered user to view and search open hikes.

    Background:
        Given open hikes exist in the system

    # user browses all open hikes
    Scenario: Successfully browse all open hikes
        When a user browses all open hikes
        Then the system displays all open hikes sorted by date
        And the system displays the information for each hike
        And the system displays the organizer for each hike
        And the system displays the number of remaining spots for each hike

    # user searches by trail name
    Scenario: Successfully search hikes by trail name
        When a user searches for open hikes by trail name
        Then the system displays open hikes matching the trail name

    # user searches by date
    Scenario: Successfully search hikes by date
        When a user searches for open hikes by date
        Then the system displays open hikes matching the date

    # user searches by difficulty
    Scenario: Successfully search hikes by difficulty
        When a user searches for open hikes by difficulty
        Then the system displays open hikes matching the difficulty

    # signed in hiker browses hikes
    Scenario: Signed in hiker browses matching hikes
        Given a hiker is signed in
        When the hiker browses open hikes
        Then the system displays the open hikes
        And the system identifies hikes matching the hiker's skill level
