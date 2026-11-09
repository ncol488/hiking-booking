Feature: Register Hiker
  Register Hiker should create a new hiker profile when valid invitation code used, valid personal details submitted, and liability waiver accepted

    #positive scenarios
  Scenario : Successful registration for an adult hiker
    Given the member accesses the registration page with a valid invitation code
    When the member submits the registration form with valid personal details:
      |email|email@example.com|
      |name|John doe |
      |phone number|1234567890|
      |home address|124 Name Street|
      |date of birth|20-1-1990|
      |emergency contact name|Joe Dirt|
      |emergency contact phone| 9999999999|
      |skill level|beginner|
      |guardian name ||
    And the member accepts the liability waiver
    Then a hiker profile for "email@example.com" should be created with status 'Active'
    And the invitation code should be deactivated
    And a liabilityWaiver instance should be created and associated to the profile of "email@example.com"

  Scenario : Successful registration for a minor hiker
    Given the member accesses the registration page with a valid invitation code
    When the member submits the registration form with valid personal details:
      |email|email@example.com|
      |name|John doe |
      |phone number|1234567890|
      |home address|124 Name Street|
      |date of birth|20-1-1990|
      |emergency contact name|Joe Dirt|
      |emergency contact phone| 9999999999|
      |skill level|beginner|
      |guardian name |Jane Doe |
    And the member accepts the liability waiver
    Then a hiker profile for "email@example.com" should be created with status 'Active'
    And the guardian name should be associated to the profile
    And the invitation code should be deactivated
    And a liabilityWaiver instance should created and associated to the profile of "email@example.com"

    #negative scenarios
  Scenario : No guardian provided for a minor hiker
    Given the member accesses the registration page with a valid invitation code
    When the member submits the registration form with valid personal details:
      |email|email@example.com|
      |name|John doe |
      |phone number|1234567890|
      |home address|124 Name Street|
      |date of birth|20-1-2010|
      |emergency contact name|Joe Dirt|
      |emergency contact phone| 9999999999|
      |skill level|beginner|
      |guardian name ||
    And the member accepts the liability waiver
    Then a hiker profile for "email@example.com" should not be created with status 'Active'
    And the member should see an error that no guardian name was submitted
    And the invitation code should remain active
    And no liability waiver instance should be created

  Scenario Outline : Liability waiver not accepted by a hiker
    Given the member accesses the registration page with a valid invitation code
    When the member submits the registration form with valid personal details
    And the member submits a date of birth indicating they are <age_group>
    And the member <guardian_action>
    And the member does not accept the liability waiver
    Then a hiker profile for "email@example.com" should not be created with status 'Active'
    And the invitation code should remain active
    And no liability waiver instance should be created
  Examples:
    |age_group|guardian_action|
    |18 or older| does not provide a guardian name|
    |younger than 18| provides a valid guardian name |

    #preconditions not met
  Scenario Outline: Registration blocked when nonvalid invitation code used
    Given an invitation code exists with state <code_state>
    When member enters the invitation code
    Then the request should be rejected with <error_reason> error
    And the registration form should not be displayed
    Examples:
    |code_state|error_reason|
    |does not exist|invalid code|
    |deactivated   |inactive code|

  Scenario: Registration blocked when email is already registered to a hiker profile
    Given an active hiker profile exists for "existing@example.com"
    And the member has a valid invitation code
    When the member submits the registration form with "existing@example.com"
    Then the registration form should not be displayed
    And the member should see an error that the email is already in use
    And the invitation code should remain active