# CAR-HMS Deliverable 1

## Cover Page

Team Name: Group 4

Project Name:Cairn Hiking Event Management System (CAR-HMS)

Course:SEG 3102

Date:11th Oct 2026

Deliverable: 1

## Executive Summary:
Purpose of the document

## Team and Roles

| Member           | Task                                           | Percentage of Work |
| ---------------- | ---------------------------------------------- | ------------------ |
| Savini Welihinda | Subdomains, repository high-level structure    | 20%                |
| Emily Jette      | System context diagrams, initial contracts     | 20%                |
| Nicole Ao        | Use cases 1-4, query data                      | 20%                |
| Keno Obuwoma     | Use cases 5-8, applications                    | 20%                |
| Tristan Lauter   | Use cases 9-12, assumptions, initial contracts | 20%                |

## Assumptions

- Send Hike Reminder: We assume that each confirmed hiker receives one reminder on the day before the hike, at a time determined by the system. 

- Send Hike Reminder: We assume that any forecast indicating rain or snow is sufficient for a weather warning to be included in the reminder, since no precipitation threshold is specified.   

- Create Hike: We assume that the required hike information consists of the attributes defined for a hike: title, description, trail, start date and time, expected duration, registration deadline, and capacity.    

- Close Hike: We assume that a hike is closed automatically by the system when its registration deadline is reached, without requiring a user to manually close it.  

- Browse Hikes: We assume that a hike “matches” a signed-in hiker’s skill level when the hike difficulty is at the hiker’s skill level or one level above, following the eligibility rule. 

- Generate Trail Usage Report: We assume that a hike is included in a report when its scheduled hike date falls between the selected start and end dates, inclusive.  

- Generate Trail Usage Report: We assume that “number of participants” refers to the total number of confirmed participants for the hikes included in the report, rather than the number of unique hikers.
  
## System Context Diagram

## Subdomains

| Subdomains             | Type       | Rationale                                                                                                                                                                                                                                                                                                                                         |
| ---------------------- | ---------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Hike management**    | Core       | Hike management is the core functionality of the system as the purpose of the club is to organize and manage hiking events. It is a core subdomain as it defines the system and requires an in-house implementation. This domain mainly supports use cases: Browse Hikes, Sign Up for Hike, Cancel Sign Up, Close Hike, Create Hike, Cancel Hike. |
| **Hiker registration** | Supporting | Hiker registration supports managing hiker registration and waivers. This subdomain supports the system but gives no competitive advantage. This domain mainly supports the use case: Register Hiker.                                                                                                                                             |
| **Hiker management**   | Supporting | Hiker management supports managing hiker and organizer information including membership status and certifications. This system supports the system but gives no competitive advantage. This domain mainly supports the use cases: Register Hiker, Update Hiker.                                                                                   |
| **Authentication**     | Generic    | Authentication consists of user verification for account log in and access. This subdomain helps individuals sign in and sign out of their accounts. Different companies and organizations typically perform this in the same way and established solutions exist. This domain mainly supports use cases: Sign In, Sign Out.                      |
| **Notification**       | Generic    | Notification is a subdomain used for sending email/text notifications reminding hikers of hikes, providing weather warnings, notifying waitlisted hikers, and sending hike registration confirmations. This domain mainly supports use cases: Send Hike Reminder, Sign Up for Hike, Cancel Sign-Up.                                               |
| **Trail Information**  | Supporting | Trail information supports the system by providing trail and path data from the NCC (National Capital Commission) that is needed to manage and organize hikes. This domain mainly supports use case: Create Hike.                                                                                                                                 |
| **Reporting**          | Supporting | Reporting supports the club’s administrative activities by providing statistics about trail usage, hikes, and participants. Reporting is a supporting subdomain as it has simple business logic and provides no direct competitive advantage. This domain mainly supports use case: Generate Trail Usage Report.                                  |

## Use Case Analysis

## Use Case 1: Browse Hikes

| **Primary actor:** | Visitor or registered hiker                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| ------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Precondition:**  | None                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| **Steps:**         | 1. The user requests to view upcoming open hikes, optionally providing search criteria (trail name, date, or difficulty level).<br>2. The system retrieves all open hikes matching the criteria sorted chronologically by date.<br>3. For each open hike, the system displays the hike details (title, description, start date and time, duration), the organizer's name, and the count of available participant spots remaining.<br>4. If the user is authenticated as a registered hiker with an active membership, the system additionally highlights open hikes matching their registered skill level. |
| **Postcondition:** | None (read only, no domain state change occurs).                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                           |

## Use Case 2: Register Hiker

| **Primary actor:** | Club member                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              |
| ------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Precondition:**  | • The member has received a valid invitation code from club administrators.<br>• No existing hiker profile is associated with the provided member email address.                                                                                                                                                                                                                                                                                                                                                                                                                         |
| **Steps:**         | 1. The member enters their invitation code and requests to register as a hiker.<br>2. The system validates that the invitation code is active and unused, then presents the registration form.<br>3. The member enters their personal information (email, name, phone number, home address, date of birth, emergency contact name and phone, and initial skill level) and accepts the liability waiver.<br>4. The system validates the submission, marks the invitation code as consumed, creates the new hiker profile with an active membership status, and records waiver acceptance. |
| **Alternative:**   | 3a. If the member is under 18 years of age, the liability waiver must be accepted by a legal guardian, whose name is entered and recorded.<br>4a. System validates the guardian information and completes registration.                                                                                                                                                                                                                                                                                                                                                                  |
| **Postcondition:** | • A unique identifier `hikerId` was generated.<br>• A new `Hiker` instance was created with the status `Active`.<br>• The provided invitation code is now deactivated.<br>• A `LiabilityWaiver` instance was created and associated with the hiker (including guardian name if under 18).                                                                                                                                                                                                                                                                                                |

## Use Case 3: Sign In

| **Primary actor:** | User                                                                                                                                                                                                                                                                                                                                                                                                                           |
| ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **Precondition:**  | • The user has an existing account in the system.<br>• The user is not currently authenticated in this session.                                                                                                                                                                                                                                                                                                                |
| **Steps:**         | 1. The user requests to log into the system.<br>2. The system prompts for user credentials (email address and password).<br>3. The user submits their email address and password.<br>4. The system validates the credentials against stored security records.<br>5. The system establishes an authenticated session and presents functionalities corresponding to the user's role (Hiker, Hiking Organizer, or Administrator). |
| **Postcondition:** | • An authenticated user session was established for the user corresponding to their role.                                                                                                                                                                                                                                                                                                                                      |

## Use Case 4: Sign Out

| **Primary actor:** | Authenticated user                                                                                                                                                             |
| ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **Precondition:**  | • The user is currently signed in.                                                                                                                                             |
| **Steps:**         | 1. The user requests to log out of the system.<br>2. The system invalidates and terminates the active session.<br>3. The system redirects the user to the public landing view. |
| **Postcondition:** | • The active authenticated session was terminated.                                                                                                                             |


## Use Case 5: Sign Up for Hike

| **Primary actor:** | Hiker                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    |
| ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **Precondition:**  | • Signed-in hiker with active membership<br>• There is an existing hike.                                                                                                                                                                                                                                                                                                                                                                                                                           |
| **Steps:**         | 1. Hiker selects an open hike whose difficulty is at most one level above their skill level.<br>2. System shows the hike information, the organizer, and the number of spots remaining and asks for confirmation.<br>3. Hiker confirms sign up.<br>4. If a spot is available, system confirms the sign-up. If it was the last spot, the hike becomes full.<br>4a. If the hike is full, system adds the sign-up to the waitlist in order of sign-up.<br>5. System emails the hiker the confirmation or waitlist position. |
| **Postcondition:** | • The hiker has a confirmed or waitlisted sign-up for the hike.<br>• The hike is full if its last spot was taken.<br>• The hiker was emailed.                                                                                                                                                                                                                                                                                                                                                                            |

## Use Case 6: Cancel Sign-Up

| **Primary actor:** | Hiker                                                                                                                                                                                                                                                                                                                                                                                             |
| ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Precondition:**  | • Signed-in hiker.<br>• Hiker has a confirmed or waitlisted sign-up for a hike whose registration deadline has not passed.                                                                                                                                                                                                                                                                        |
| **Steps:**         | 1. Hiker selects one of their waitlisted or confirmed sign-ups to cancel.<br>2. System asks for confirmation.<br>3. Hiker confirms the cancellation.<br>4. System cancels the sign-up.<br>5. If there is a waitlist, the system notifies the first waitlisted hiker.<br>6. If there is no waitlist, the system updates the number of spots remaining if the registration deadline has not passed. |
| **Postcondition:** | • The sign-up was cancelled.<br>• If a spot was freed, the first waitlisted hiker was signed up and notified; otherwise, the hike is open if it had been full.                                                                                                                                                                                                                                    |

## Use Case 7: Update Hiker

| **Primary actor:** | Hiker or Administrator                                                                                                                                                                                                                                                                                                                                                                                                                               |
| ------------------ | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Precondition:**  | • Signed-in hiker or Administrator with active membership.<br>• An existing hiker.                                                                                                                                                                                                                                                                                                                                                                   |
| **Steps:**         | 1. Hiker selects to update their information.<br>2. System presents a form with the current information.<br>3. Hiker modifies and submits the information.<br>4. System updates the hiker's information.                                                                                                                                                                                                                                             |
| **Alternative:**   | 1. Administrator selects a hiker to update their information.<br>2. System presents a form with the hiker's current information.<br>3. Administrator changes the membership status and/or records the certification (number, issue date, expiry date) and/or the organizer level, and submits.<br>4. System validates and updates the hiker's information.<br>5. If the hiker's organizer level is updated, then the hiker becomes a hike organizer. |
| **Postcondition:** | • The hiker's information was updated.<br>• If an organizer level was recorded, the hiker is now a hiking organizer.                                                                                                                                                                                                                                                                                                                                 |
## Use Case 8: Close Hike

| **Primary actor:** |Time (deadline reached)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                  |
| ------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **Precondition:**  | • The hike exists <br>• Hike status is open <br> •Hike’s registration deadline has passed
                                                                                                                                                                                                                                                                                                                                                                                                                          |
| **Steps:**         | 1. System detects that the hike’s registration deadline has been reached.<br>2. The system sets the hike status to closed. |
| **Postcondition:** | • The hike’s status is closed.                                                                                                                                                                                                                                                                                                                                                                            |
Use Case 9 — Send Hike Reminder
Primary Actor: CAR-HMS
Supporting Actor: Weather Service
Preconditions

- A hike exists in the system.
- The hike is scheduled to take place the following day.
- One or more hikers have confirmed sign-ups for the hike.
  Main Steps

1. The system identifies all hikers with confirmed sign-ups for the hike.
2. The system requests the weather forecast for the hike date at the trail’s starting point.
3. The system prepares a reminder for each confirmed hiker.
4. The reminder includes the hike date, start time, trail, and starting point.
5. If rain or snow is predicted, the system adds a weather warning to the reminder.
6. The system emails the reminder to every hiker with a confirmed sign-up.
   Alternative Steps

- If the weather forecast cannot be obtained, the system sends the reminder without a weather warning.
  Postconditions
- Every hiker with a confirmed sign-up has been sent a reminder.
- If rain or snow is predicted and the forecast is available, the reminder includes a weather warning.

Use Case 10 — Create Hike
Primary Actor: Hiking Organizer
Supporting Actor: NCC Trail List
Preconditions

- A hiking organizer is signed in.
- The organizer has a leader certification.
- Trail information from the NCC is available.
  Main Steps

1. The organizer chooses to create a new hike.
2. The organizer selects a trail.
3. The organizer enters the hike information.
4. The system verifies that the selected trail is an NCC trail where hiking is permitted.
5. The system verifies that the hike date falls within the trail’s open season.
6. The system verifies that the registration deadline is no more than two weeks before the hike date.
7. The system verifies that the organizer’s certification is valid on the hike date.
8. The system verifies that the organizer’s level is equal to or higher than the difficulty of the trail.
9. The system verifies that the hike information is valid and complete.
10. The system assigns the hike a unique identifier.
11. The system records the hike with an open status.
    Alternative Steps

- If the selected trail does not permit hiking, the hike is not created.
- If the hike date is outside the trail’s open season, the hike is not created.
- If the registration deadline is more than two weeks before the hike date, the hike is not created.
- If the organizer’s certification expires before the hike date, the hike is not created.
- If the organizer’s level is below the trail difficulty, the hike is not created.
  Postconditions
- A new hike exists in the system.
- The hike has a unique identifier.
- The hike has an open status.
- Hikers can sign up for the hike.

Use Case 11 — Cancel Hike
Primary Actors: Hiking Organizer, Administrator
Preconditions

- The hike exists in the system.
- The hike has not started.
- The signed-in user is either the organizer of the hike or an administrator.
  Main Steps

1. The user selects the hike to cancel.
2. The user chooses to cancel the hike.
3. The user provides a reason for the cancellation.
4. The system changes the hike status to cancelled.
5. The system changes all confirmed sign-ups to cancelled.
6. The system changes all waitlisted sign-ups to cancelled.
7. The system emails the affected hikers.
8. The cancellation email includes the reason for the cancellation.
   Postconditions

- The hike has a cancelled status.
- All confirmed and waitlisted sign-ups for the hike have a cancelled status.
- The affected hikers have been notified by email.

Use Case 12 — Generate Trail Usage Report
Primary Actor: Administrator
Preconditions

- An administrator is signed in.
- Trail and hike information exists in the system.
  Main Steps

1. The administrator chooses to generate a trail usage report.
2. The administrator selects a trail.
3. The administrator enters a start date.
4. The administrator enters an end date.
5. The system identifies the hikes associated with the selected trail during the specified period.
6. The system calculates the number of hikes.
7. The system calculates the number of participants.
8. The system calculates the number of cancelled hikes.
9. The system displays the completed report to the administrator.
   Postconditions

- A trail usage report is produced for the selected trail and time period.
- The report includes:
  - the number of hikes;
  - the number of participants;
  - the number of cancelled hikes.

## Requirements Analysis - Bonus

## References
