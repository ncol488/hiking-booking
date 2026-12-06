# CAR-HMS Deliverable 3

## Cover Page

**Team:** SEG3102 Fall 2026 — Group 04

**Project:** Cairn Hiking Event Management System (CAR-HMS)

**Date:** December 6, 2026

**Course:** SEG 3102, Fall 2026

**Professor** Boqi Chen

**Deliverable:** 3 — Infrastructure and complete system

| Name               | GitHub username | Student number |
| ------------------ | --------------- | -------------: |
| Savini Welihinda   | savini847       |      300351565 |
| Emily Jette        | emilyjette      |      300355657 |
| Lining (Nicole) Ao | ncol488         |      300354172 |
| Keno Obuwoma       | oobuw041        |      300345036 |
| Tristan Lauter     | tristan017      |      300428312 |

## Executive Summary: TO BE UPDATED

This document presents the domain design of the Cairn Hiking Event Management System (CAR-HMS), a web-based application that lets the Cairn Hiking Club manage hiking events and share information about them with its members and the general public. It is intended for the club’s stakeholders, the project managers, and the developers and testers who will build and maintain the system. 


## Team and Roles:

| Person | Team member | Code | Document                                                                                        |
| ------ | ----------- | -------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------- |
| 1      | Nicole        | Factories and repositories with a database, docker compose setup, README build and run steps | Deployment diagram, concurrency and architecture style | 
| 2      | Savini      | Sign-in and sign-out end to end, password hashing, role based access, seeded test accounts, invitation codes | Authentication and authorization mechanism, confidentiality of hiker information |
| 3      | Tristan       | NCC trail, weather and email adapters, schedulers and manual triggers for close hike and send hike reminders, weather down fallback | Unavailable external services mechanism |
| 4      | Keno     | API and views: browse hikes, register hiker, sign-up, cancel sign-up, update hiker | UI wireframe, storyboards: sign-in, sign-out, sign-up for hike |
| 5      | Emily      | API and views: create hike, cancel hike, trail usage report, trigger buttons for close hike and send hike reminder, ensure contracts pass | Storyboard: create hike, assumptions and domain or application changes |

## Assumptions

### Authentication
- **Registration:** Hiker registration is publicly accessible because users must be able to create an account before they can authenticate and sign in to the system.
- **Ownership:** The hiker is always taken from the signed-in user, never from the URL or request body. A hiker can only view or change their own profile and sign-ups.

### Browse Hikes
- **Skill rule:** A hiker may sign up for a hike at most one level above their skill level, so hikes at or below their level are allowed (e.g., an intermediate hiker can sign up for beginner, intermediate, and expert hikes).
- **Highlighting:** Browse Hikes shows all open hikes and highlights those at the hiker's level or one level above, as specified by the Browse Hikes contract. Easier hikes are not highlighted, but their Sign up button stays enabled (each result also carries a separate `canSignUp` flag that follows the Sign Up rule).

### Sign Up / Cancel Sign-Up
- My Sign-ups shows only active sign-ups on hikes that still accept cancellations (open or full, so the registration deadline hasn't passed).

### Register Hiker
- This is a public page; signed-in users are redirected away from it, and after a successful registration, the hiker is signed in automatically.

### Update Hiker
- Hikers cannot change their email because it is used to sign into their account, but they can update their skill level by themselves.
- An administrator finds a hiker by email and may change only membership status, leader certification, and organizer level, but not the hiker’s personal details.
- Promoting a hiker to Organizer Level requires a valid leader certification: number, issue date, and expiry date entered together, with the expiry date in the future.
- Demotion of a hiker keeps the certification on file: the certification is a credential, while the organizer level is a permission.
- Administrator accounts have no hiker profile, so administrators cannot sign up for hikes or have a hiker profile.

### Create Hike
- The organizer is always the signed-in user, and the duration is entered in hours (in half-hour steps).

### Cancel Hike
- The page lists the same hikes as Browse Hikes. An organizer can cancel only their own hikes. Cancelling an already-cancelled or started hike is rejected.

### Trail Usage Report
- Only confirmed sign-ups count as participants. Both dates in the range are included. A trail with no hikes returns zeros.

## Changes to the Domain and Application Layers

### Application Layer

| Change | Reason |
| :--- | :--- |
| SignUpForHike.signUpForHike now returns SignUpResultDto | The UI must tell the hiker whether they were confirmed or waitlisted, and at which position. |
| SignUpForHikeImpl: each precondition has its own error message | The generic "a precondition was not met" didn't tell the hiker what to fix. |
| CancelSignUp: added listMySignUps(hikerId) | To list the hiker's cancellable sign-ups. |
| New DTOs SignUpResultDto and MySignUpDto | Shows the results for Sign Up and the My Sign-ups list. |
| UpdateHiker: added getProfile, findHikerIdByEmail, and updateHikerAsAdmin | A query to prefill the profile form (updateHiker is a command and returns no data); allows an admin to look up a hiker by email and update the hiker. |
| UpdateHikerImpl now takes AuthenticationFacade and Clock | To check role changes and check certification expiry. |
| BrowseHikeResultDto: added canSignUp | The Browse page enables the Sign up button by the Sign Up rule (active member, at most one level above), while matchesSkillLevel keeps the contract's highlighting rule. |

### Domain Layer

| Change | Reason |
| :--- | :--- |
| SignUpFacade: added getActiveSignUp(hikerId, hikeId) and getWaitlistPosition(signUpId) | To list My Sign-ups for the hiker and show their waitlist position for a full hike. |
| HikerFacade: added getProfile(hikerId) | To get the information for the full profile since no existing query returned phone, address, or emergency contact. |
| HikerFacade: added findIdByEmail(email) | Allows an admin to find a hiker by email. |
| HikerFacadeImpl.updateHiker applies organizerLevel only when provided | Prevents a hiker from changing their organizing level. |
| AuthenticationFacade: added grantRole and revokeRole | Promotion and demotion of a hiker must update the login role used by SecurityConfig. |
| Added String.toAddressDto(), the reverse of toProfileAddress() | The stored address is one string, but the profile form edits street, unit, city, and postal code separately. |

## Architecture Justification

### Authentication and Authorization
Users sign in using their registered email address and password. The system uses Spring Security's HTTP Basic authentication to verify credentials. The `UserDetailsServiceImpl.kt` file retrieves the user's account from the database and provides the information needed to authenticate them. Passwords are hashed before being saved to the database using `BCryptPasswordEncoder` configured in the security implementation. When a user signs in, the submitted password is checked against the stored hash. 

Only active accounts are permitted to authenticate. Accounts with a suspended or inactive status cannot sign in, even if the correct email address and password are provided. The backend uses stateless authentication and does not maintain server-side login sessions. Each authenticated request must include valid HTTP Basic credentials. 

Spring Security applies authentication and role-based authorization to API endpoints according to the responsibilities of each user. Each account must have at least one assigned role: HIKER, HIKING_ORGANIZER, ADMINISTRATOR. Hiker registration also requires a valid invitation code. This helps control access to account creation and prevents users without an invitation from registering for the system. 

The main access permissions are the following:

| Functionality | Access permissions |
|---|---|
| Browse available hikes | Public |
| Register a hiker | Public, with valid invitation code |
| Access hiker functionality, including hike sign-ups | HIKER |
| Create and manage hikes | HIKING_ORGANIZER |
| Cancel hikes | HIKING_ORGANIZER or ADMINISTRATOR |
| Manage administrative functions and access trail usage reports | ADMINISTRATOR |

### Confidentiality of Hiker Information

CAR-HMS protects hiker information through authentication, password hashing, and role-based access control. Passwords are stored as BCrypt hashes instead of plain-text passwords to reduce the risk of actual passwords being exposed if the database is compromised. 

Access to protected API endpoints is restricted through Spring Security. This prevents unauthenticated users from accessing information and functionality intended for registered users. Hikers can only access and update their own information, while sensitive details such as membership and certification information should be restricted to administrators.

The authenticated user endpoint returns only the information needed by the frontend, such as the user's email, roles, and associated hiker ID. Password hashes are never included in responses sent to the frontend. Additionally, ownership and authorization checks are enforced in situations where a request concerns a specific hiker. For instance, a hiker should not be permitted to retrieve or modify another hiker's private profile information because they both have the HIKER role. 

### Unavailability of External Services
CAR-HMS depends on external services for weather information and email delivery. To prevent these services from becoming single points of failure, the application accesses them through interfaces in the application layer. The infrastructure layer provides the concrete implementations, including the Open-Meteo weather adapter and the Spring email adapter. This keeps the application logic independent from a specific external provider.

The weather adapter is designed to fail gracefully. If Open-Meteo cannot be reached, times out, returns an error, or does not provide a valid forecast, the adapter logs the failure and returns `null`. The Send Hike Reminder use case continues and sends the reminder without a weather warning. Therefore, a temporary weather-service outage does not prevent hikers from receiving the rest of the reminder information.

Email delivery is also treated as an external service that may be unavailable. If the configured SMTP service fails, the email adapter catches the exception and logs a warning instead of propagating the failure back to the application use case. As a result, operations such as cancelling a hike are not rolled back simply because a notification email could not be sent.

NCC trail information is implemented using a replicated data source. A bundled JSON file contains the trail records used by the system, and an infrastructure import service reads this replicated NCC data and updates the trail database when the application starts. This avoids coupling the domain and application layers to the NCC data source and provides a predictable data source for testing and demonstrations.

These mechanisms improve system availability by allowing the core application to continue operating when an external service is temporarily unavailable.


### Concurrency and Deployment Architecture Style

## User Experience Design


### User Interface Wireframe and Storyboards:
Includes the Sign In, Sign Out, and Sign Up for Hike storyboards:
![Storyboard Design](images/wireframes-storyboards.png)

#### Create Hike
![Create_Hike_Storyboard.png](images/Create_Hike_Storyboard.png)

## Bonus feature: Hiking map

## Generative AI declaration:

Generative AI tools were used to sanity-check consistency across the project, assist with syntax checking and compilation troubleshooting, and clarify the process for setting up the CI workflow. The team reviewed and validated the resulting work.

## Demonstration
Link to demonstration video: 

## References

