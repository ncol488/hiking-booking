Feature: Browse Hikes
    Browse hikes displays open hikes to visitors and registered hikers.

    Background:
        Given open hikes exist in the system

    Scenario: Active hiker sees hikes within one level of their skill
        Given an active hiker with skill level "INTERMEDIATE" is signed in
        When the hiker browses open hikes
        Then the system returns open hikes sorted by date
        And the hiker's profile is used to highlight hikes at their level or one level above

    Scenario: Visitor browses without requesting a hiker profile
        When a visitor browses all open hikes
        Then the system returns open hikes sorted by date
        And the hiker profile is not requested

    Scenario: Inactive member browses open hikes
        Given an inactive hiker with skill level "INTERMEDIATE" is signed in
        When the hiker browses open hikes
        Then the hiker profile is used but no hikes are highlighted

    Scenario: No open hikes are available
        Given no open hikes exist
        When a visitor browses all open hikes
        Then the system returns no hikes
