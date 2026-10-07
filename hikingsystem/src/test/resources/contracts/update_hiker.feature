#Primary actor:
#Hiker or  Administrator
#Precondition:
#Signed-in hiker or Administrator with active membership.
#An existing hiker
#Steps:
#Hiker selects to update information.
#The system presents a form with current information.
#Hiker modifies and submits the information.
#The system updates the form.
#Alternative:
#The administrator selects a hiker to update their information.
#System presents a form with the hiker’s current information.
#Administrator changes the membership status and/or records the certification (number, issue date, expiry date) and/or the organizer level, and submits.
#System validates and updates the hiker’s information.
#If the hiker’s organizer level is updated, then the hiker becomes a hike organizer
#
# Post conditions:
#The hiker's information was updated.
#if an organizer level was recorded, the hiker is now a hiking organizer.

  Feature: Update Hiker
    Background:
      Given a hiker or administrator with an active membership is signed in
      And an existing hiker

  #postive scenarios
  #hiker updates information
    Scenario: Successful update to information done by hiker
      Given a hiker selects to update information
      And the systems presents a form with the current information
      When the hiker modifies the information and submits it
      Then the system updates the form

    #administrator changes membership status
    Scenario Outline: Successful update to membership status done by administrator
      Given an administrator selects a hiker to update information
      And the systems presents a form with the hiker's current information
      When the administrator modifies the <status>
      Then the system validates the information and updates the form
      And the hiker's status is now <new_status>
      Examples:
      |status|new_status|
      |active|inactive  |
      |inactive| active |

    #administrator records certification
    Scenario: Successful recording of certification done by administrator
      Given an administrator selects a hiker to update information
      And the systems presents a form with the hiker's current information
      When the administrator adds a new certification:
      |number|001|
      |issue date|14-04-2026|
      |expiry date|13-04-2028|
      Then the system validates the information and updates the form
      And a new certification instance is created and added to the hiker's profile

    #administrator updates organizer level
    Scenario: Successful update organizer level done by administrator
      Given an administrator selects a hiker to update information
      And the systems presents a form with the hiker's current information
      When the administrator updates the hiker's organizer level to be "hiking organizer"
      Then the system validates the information and updates the form
      And the hiker's new organizer level is "hiking organizer"