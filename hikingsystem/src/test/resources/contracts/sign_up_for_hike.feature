Feature: Sign Up For Hike
  Sign up for hike should sign a hiker up for a hike with available spots or add them to the waitlist if the hike is full.


  Background:
    Given a hiker with an active membership is signed in
    And a hike identified by hikeId exists

  #positive scenarios
  # hiker signs up for hike with multiple spots available
  Scenario: Successful sign up to hike with more than one spot available
  Given a hiker selects an open hike that has 3 spots available
  And the hike difficultly is within one of the hiker's skill level
  When the hiker confirms sign up
  Then the system confirms the sign up
  And the systems emails the hiker the confirmation of sign up

   # hiker signs up for hike with one spot available
    Scenario: Successful sign up to hike with one spot available
      Given a hiker selects an open hike that has 1 spot available
      And the hike difficultly is within one of the hiker's skill level
      When the hiker confirms sign up
      Then the system confirms the sign up
      And the system emails the hiker the confirmation of sign up
      And the hike becomes full

  #hiker signs up to waitlist for hike with no available spots
    Scenario: Successful sign up to waitlist
      Given a hiker selects an open hike that has 2 hikers on the waitlist
      And the hike difficultly is within one of the hiker's skill level
      When the hiker confirms sign up
      Then the hiker is added to the waitlist at position 3
      And the system emails the hiker their waitlist position

  #negative scenarios
  # hiker selects hike that is too difficult (beginner cannot select expert hike)
    Scenario: Unsuccessful sign up to difficult hike
      Given a hiker selects an open hike
      When a hiker with skill level "beginner" selects a hike with difficulty "expert"
      Then the hiker should see an error that the hike is too difficult

#hello