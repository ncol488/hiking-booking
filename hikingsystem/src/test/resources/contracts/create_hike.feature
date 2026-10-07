Feature: Create Hike
    Create hike should allow a hiking organizer to create a valid hike on an NCC trail.

    Background:
        Given a hiking organizer is signed in
        And the organizer has a valid leader certification

    # organizer successfully creates a valid hike
    Scenario: Successful creation of a hike
        Given the organizer selects an NCC trail where hiking is permitted
        And the hike date is within the trail's open season
        And the registration deadline is no more than 2 weeks before the hike date
        And the organizer's certification is valid on the hike date
        And the organizer's level is at least the difficulty of the trail
        When the organizer enters valid and complete hike information
        Then the system creates the hike
        And the system assigns the hike a unique identifier
        And the hike status becomes open

    # organizer selects a trail where hiking is not permitted
    Scenario: Unsuccessful creation with invalid trail
        Given the organizer selects a trail where hiking is not permitted
        When the organizer submits the hike information
        Then the hike should not be created

    # organizer selects a date outside the trail's open season
    Scenario: Unsuccessful creation outside trail open season
        Given the organizer selects an NCC trail where hiking is permitted
        And the hike date is outside the trail's open season
        When the organizer submits the hike information
        Then the hike should not be created

    # registration deadline is more than two weeks before the hike
    Scenario: Unsuccessful creation with invalid registration deadline
        Given the organizer selects an NCC trail where hiking is permitted
        And the registration deadline is more than 2 weeks before the hike date
        When the organizer submits the hike information
        Then the hike should not be created

    # organizer certification expires before the hike date
    Scenario: Unsuccessful creation with expired certification
        Given the organizer selects an NCC trail where hiking is permitted
        And the organizer's certification expires before the hike date
        When the organizer submits the hike information
        Then the hike should not be created

    # organizer level is too low for the trail
    Scenario: Unsuccessful creation above organizer level
        Given the organizer selects an NCC trail where hiking is permitted
        And the trail difficulty is higher than the organizer's level
        When the organizer submits the hike information
        Then the hike should not be created
 
