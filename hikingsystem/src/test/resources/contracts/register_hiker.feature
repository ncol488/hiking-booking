
#Precondition:
#The member has received a valid invitation code from club administrators.
#No existing hiker profile is associated with the provided member email address.
#
#
#Steps
#The member enters their invitation code and requests to register as a hiker.
#The system validates that the invitation code is active and unused, then presents the registration form.
#The member enters their personal information (email, name, phone number, home address, date of birth, emergency contact name and phone, and initial skill level) and accepts the liability waiver.
#The system validates the submission, marks the invitation code as consumed, creates the new hiker profile with an active membership status, and records waiver acceptance.
#Postcondition:
#A new hiker instance was created with the status Active
#The provided invitation code is now deactivated
#A LiabilityWaiver instance was created and associated with the hiker
#Include guardian name if under 18

Feature: Register Hiker

  Background:
    Given a valid invitation code exists with status 'Active' that is unused
    And no hiker profile is associated with the hiker's email address

  Scenario : Successful registration for an adult hiker
    Given the member accesses the registration page with a valid invitation code
    When the member submits the registration form with valid personal details
    And the memeber submits a date of birth indicating they are 18 or older
    And the member accepts the liability waiver
    Then a hiker profile for <email> should be created with status 'Active'
    And the inviation code should be deactivated
    And a liabilityWaiver instance should created and associated to the profile of <email>

  Scenario : Successful registration for a minor hiker
    Given the member accesses the registration page with a valid invitation code
    When the member submits the registration form with valid personal details
    And the memeber submits a date of birth indicating they are younger than 18
    And the member provides a valid guardian name
    And the member accepts the liability waiver
    Then a hiker profile for <email> should be created with status 'Active'
    And the guardian name should be associated to the profile
    And the inviation code should be deactivated
    And a liabilityWaiver instance should created and associated to the profile
