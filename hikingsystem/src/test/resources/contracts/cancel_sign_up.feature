Feature: Cancel Sign Up
    Background:
      Given a hiker with an active membership is signed in

  #positive scenarios
  #cancels signup for a hike with no waitlist, that was not full
    Scenario: Successful cancellation of sign up to hike that is not full
      Given a hiker selects an open hike, that has 1 spot available
      When the system asks for confirmation of cancellation
      Then the hiker confirms cancellation
      And the system confirms the cancellation
      And the hike has 2 spots available

  #cancels signup for a hike with no waitlist, that was full
    Scenario: Successful cancellation of sign up to hike that is full with no waitlist
      Given a hiker selects an open hike that has 0 spots available and 0 hikers on the waitlist
      When the system asks for confirmation of cancellation
      Then the hiker confirms cancellation
      And the system confirms the cancellation
      And the hike has 1 spot available

  #cancels sign up for a hike with a waitlist
    Scenario: Successful cancellation of sign up to hike that is full with a waitlist
      Given a hiker selects an open hike, that has 0 spots available and 2 hikers on the waitlist,
      When the system asks for confirmation of cancellation
      Then the hiker confirms cancellation
      And the system confirms the cancellation
      And the system signs up the first hiker on the waitlist
      And the system emails the formerly waitlisted hiker the confirmation of sign up
      And there is 1 hiker on the waitlist
      And there are 0 spots available

  #cancels waitlist registration
    Scenario Outline: Successful cancellation from waitlist
      Given a hiker selects an open hike, that has <waitlist_len> people on the waitlist
      And the hiker is in position <waitlist_pos> of the waitlist
      When the system asks for confirmation of cancellation
      Then the hiker confirms cancellation
      And the system confirms the cancellation
      And there are <curr_wl_len> people on the waitlist
      Examples:
        |waitlist_len|waitlist_pos|curr_wl_len|
        |4           |3           |3          |
        |1           |1           |0          |

        #negative scenarios
  #attempt to cancel closed hike
    Scenario: Unsuccessful cancellation on closed hike
      Given a hiker selects a closed hike
      When the hiker attempts to cancel their sign up
      Then the hiker should see an error that the registration deadline has passed
      And the hiker's sign up or waitlist position remain unchanged
