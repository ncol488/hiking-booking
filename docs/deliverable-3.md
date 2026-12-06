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

**Authentication and authorization:** Hiker registration is publicly accessible because users must be able to create an account before they can authenticate and sign in to the system.
**Trail Usage Report:** only confirmed sign-ups count as participants. Both dates in the range are included. A trail with no hikes returns zeros. 
**Create Hike:** the organizer is always the signed-in user and the duration is entered in hours (in half-hour steps)
**Cancel Hike:** the page lists the same hikes as Browse Hikes. An organizer can cancel only their own hikes. Cancelling an already-cancelled or started hike is rejected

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

### User Interface Wireframe 

### Storyboards

#### Sign In 

#### Sign Out

#### Create Hike
![Create_Hike_Storyboard.png](images/Create_Hike_Storyboard.png)

#### Sign Up for Hike

## Bonus feature: Hiking map

## Generative AI declaration:

Generative AI tools were used to sanity-check consistency across the project, assist with syntax checking and compilation troubleshooting, and clarify the process for setting up the CI workflow. The team reviewed and validated the resulting work.

## Demonstration
Link to demonstration video: 

## References

