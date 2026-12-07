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

## Executive Summary:

This document presents the implementation of the Cairn Hiking Event Management System (CAR-HMS), a web-based application that lets the Cairn Hiking Club manage hiking events and share information about them with its members and the general public. It is intended for the club’s stakeholders, the project managers, and the developers and testers who will build and maintain the system. It describes the assumptions made during implementation and the resulting changes to the domain and application layers, and justifies the main architectural decisions: authentication and authorization, the confidentiality of hiker information, the handling of unavailable external services, concurrency, and the deployment and architecture style, supported by a deployment diagram. It also presents the user interface wireframes and storyboards, and links to a video demonstrating the running system.

## Team and Roles:

| Person | Team member | Code                                                                                                                                      | Document                                                                         |
| ------ | ----------- | ----------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------- |
| 1      | Nicole      | Factories and repositories with a database, docker compose setup, README build and run steps                                              | Deployment diagram, concurrency and architecture style                           |
| 2      | Savini      | Sign-in and sign-out end to end, password hashing, role based access, seeded test accounts, invitation codes                              | Authentication and authorization mechanism, confidentiality of hiker information |
| 3      | Tristan     | NCC trail, weather and email adapters, schedulers and manual triggers for close hike and send hike reminders, weather down fallback       | Unavailable external services mechanism                                          |
| 4      | Keno        | API and views: browse hikes, register hiker, sign-up, cancel sign-up, update hiker                                                        | UI wireframe, storyboards: sign-in, sign-out, sign-up for hike                   |
| 5      | Emily       | API and views: create hike, cancel hike, trail usage report, trigger buttons for close hike and send hike reminder, ensure contracts pass | Storyboard: create hike, assumptions and domain or application changes           |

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

| Change                                                                    | Reason                                                                                                                                                                   |
| :------------------------------------------------------------------------ | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| SignUpForHike.signUpForHike now returns SignUpResultDto                   | The UI must tell the hiker whether they were confirmed or waitlisted, and at which position.                                                                             |
| SignUpForHikeImpl: each precondition has its own error message            | The generic "a precondition was not met" didn't tell the hiker what to fix.                                                                                              |
| CancelSignUp: added listMySignUps(hikerId)                                | To list the hiker's cancellable sign-ups.                                                                                                                                |
| New DTOs SignUpResultDto and MySignUpDto                                  | Shows the results for Sign Up and the My Sign-ups list.                                                                                                                  |
| UpdateHiker: added getProfile, findHikerIdByEmail, and updateHikerAsAdmin | A query to prefill the profile form (updateHiker is a command and returns no data); allows an admin to look up a hiker by email and update the hiker.                    |
| UpdateHikerImpl now takes AuthenticationFacade and Clock                  | To check role changes and check certification expiry.                                                                                                                    |
| BrowseHikeResultDto: added canSignUp                                      | The Browse page enables the Sign up button by the Sign Up rule (active member, at most one level above), while matchesSkillLevel keeps the contract's highlighting rule. |

### Domain Layer

| Change                                                                                 | Reason                                                                                                             |
| :------------------------------------------------------------------------------------- | :----------------------------------------------------------------------------------------------------------------- |
| SignUpFacade: added getActiveSignUp(hikerId, hikeId) and getWaitlistPosition(signUpId) | To list My Sign-ups for the hiker and show their waitlist position for a full hike.                                |
| HikerFacade: added getProfile(hikerId)                                                 | To get the information for the full profile since no existing query returned phone, address, or emergency contact. |
| HikerFacade: added findIdByEmail(email)                                                | Allows an admin to find a hiker by email.                                                                          |
| HikerFacadeImpl.updateHiker applies organizerLevel only when provided                  | Prevents a hiker from changing their organizing level.                                                             |
| AuthenticationFacade: added grantRole and revokeRole                                   | Promotion and demotion of a hiker must update the login role used by SecurityConfig.                               |
| Added String.toAddressDto(), the reverse of toProfileAddress()                         | The stored address is one string, but the profile form edits street, unit, city, and postal code separately.       |

## Architecture Justification

### Authentication and Authorization

Users sign in using their registered email address and password. The system uses Spring Security's HTTP Basic authentication to verify credentials. The `UserDetailsServiceImpl.kt` file retrieves the user's account from the database and provides the information needed to authenticate them. Passwords are hashed before being saved to the database using `BCryptPasswordEncoder` configured in the security implementation. When a user signs in, the submitted password is checked against the stored hash.

Only active accounts are permitted to authenticate. Accounts with a suspended or inactive status cannot sign in, even if the correct email address and password are provided. The backend uses stateless authentication and does not maintain server-side login sessions. Each authenticated request must include valid HTTP Basic credentials.

Spring Security applies authentication and role-based authorization to API endpoints according to the responsibilities of each user. Each account must have at least one assigned role: HIKER, HIKING_ORGANIZER, ADMINISTRATOR. Hiker registration also requires a valid invitation code. This helps control access to account creation and prevents users without an invitation from registering for the system.

The main access permissions are the following:

| Functionality                                                  | Access permissions                 |
| -------------------------------------------------------------- | ---------------------------------- |
| Browse available hikes                                         | Public                             |
| Register a hiker                                               | Public, with valid invitation code |
| Access hiker functionality, including hike sign-ups            | HIKER                              |
| Create and manage hikes                                        | HIKING_ORGANIZER                   |
| Cancel hikes                                                   | HIKING_ORGANIZER or ADMINISTRATOR  |
| Manage administrative functions and access trail usage reports | ADMINISTRATOR                      |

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

#### Architecture Style

CAR-HMS is a web application in three parts: an Angular app that runs in the user's browser, a Spring Boot server that provides a REST API, and a PostgreSQL database. The browser and the server communicate only by exchanging JSON over HTTP.

**Why a single-page application.** The project requires Angular on the front end and Spring Boot on the back end, so a browser app that talks to a REST API was the natural choice. The browser downloads the app once, and after that only data goes back and forth. Screens such as Browse Hikes and Sign Up update without reloading the page, and the server doesn't need to remember anything about a user between requests. A server rendered design, like the course's auction_system_spring_mvc example, would have tied every screen to the backend and left Angular with no real job. The frontend container also forwards API calls to the backend, so the browser only ever talks to one address and no cross-origin (CORS) setup is needed.

**How the backend is organized.** The backend follows a layered architecture based on domain-driven design. Each layer depends only on the layers inside it:

- **Domain layer:** the core business rules for hikes, hikers, sign-ups and so on. It is grouped into seven areas (bounded contexts), such as hike management, hiker management and notification. It knows nothing about Spring, the database or HTTP.
- **Application layer:** one use case per feature, such as Sign Up for Hike, Cancel Hike or Close Hike. It also states what it needs from the outside world, such as sending an email or getting a weather forecast, as interfaces, without saying how that is done.
- **Infrastructure layer:** It contains the REST controllers, security, database access, the Open-Meteo and email adapters, the NCC trail import and the scheduled jobs.

This arrangement is often called ports and adapters. In practice, it lets us swap parts without touching the business logic. For example, our contract tests run every use case against simple in-memory stand-ins instead of the real database, and the use cases don't change at all.

#### Deployment Diagram

The whole system starts with one `docker compose` command, which runs three containers. The Angular app itself runs in the user's browser.

```mermaid
flowchart LR
  subgraph UC["«device» User's computer"]
    subgraph BR["«execution environment» Web browser"]
      SPA["«artifact» Angular SPA<br/>(runs in the browser)"]
    end
    CLI["«artifact» API client<br/>(curl, Postman)"]
  end

  subgraph HOST["«device» Docker host (docker compose)"]
    subgraph FC["«container» frontend · nginx:1.29-alpine"]
      STATIC["«artifact» Angular build<br/>static files"]
      PROXY["«artifact» nginx.conf<br/>/api/ reverse proxy"]
    end
    subgraph BC["«container» backend · eclipse-temurin:25-jre"]
      JAR["«artifact» app.jar<br/>Spring Boot REST API<br/>schedulers · Flyway"]
      NCC["«artifact» ncc/trails.json<br/>replicated NCC data"]
    end
    subgraph DC["«container» db · postgres:17-alpine"]
      PG[("PostgreSQL 17<br/>database carhms")]
    end
    subgraph DISK["«device» host disk"]
      VOL[("«volume» db-data")]
    end
  end

  subgraph EXT[" "]
    direction TB
    subgraph EXTW["«external device» Weather service"]
      W["Open-Meteo API<br/>api.open-meteo.com"]
    end
    subgraph EXTM["«external device» Mail server"]
      M["SMTP server<br/>MAIL_HOST"]
    end
  end

  SPA -->|"«HTTP» :4200 → 80<br/>page and JS bundle"| STATIC
  SPA -->|"«HTTP» :4200 → 80<br/>/api/** JSON, Basic auth"| PROXY
  CLI -->|"«HTTP» :8080 → 8080<br/>direct API access"| JAR
  PROXY -->|"«HTTP» backend:8080"| JAR
  JAR -->|"«HTTPS» :443"| W
  JAR -->|"«SMTP» STARTTLS :587"| M
  JAR -.->|"read at startup"| NCC
  JAR -->|"«JDBC» db:5432"| PG
  PG ---|"mounted at<br/>/var/lib/postgresql/data"| VOL
  style EXT fill:none,stroke:none
```

If the diagram above does not render, see the [PNG version](images/deployment-diagram.png).

- **frontend (nginx):** gives the built Angular files to the browser and passes every `/api/` request on to the backend. It is reached on port 4200.
- **backend (Spring Boot):** runs the REST API and the two scheduled jobs (Close Hike and Send Hike Reminder), and creates or updates the database tables when it starts. It loads the NCC trail data from a file bundled with the app, and contacts Open-Meteo for weather and an SMTP server for email. Its port 8080 is also open, so testers can call the API directly with tools like curl or Postman.
- **db (PostgreSQL 17):** only the backend can reach it. Its data is kept in a Docker volume called `db-data`, so nothing is lost when the containers restart. The data is only erased by `docker compose down -v`.
- **Start-up order:** each container waits until the one before it is healthy: first the database, then the backend, then the frontend.

#### Concurrency

Many people can use CAR-HMS at the same time, because the server handles each request on its own thread. The server keeps no user data in memory between requests, since every request carries the user's credentials. The only thing requests share is the database, so that is where we handle two people doing something at the same time.

**All or nothing.**: Every use case runs inside a single database transaction, so its changes are saved together or not at all. For example, when a hiker takes the last spot on a hike, their sign-up and the hike being marked full are saved as one step. The system can never end up with one but not the other.

**No silent overwrites:**: Hikes, hikers, accounts and invitation codes carry a version number (optimistic locking). If two people change the same record at the same time, the first save wins and the second is refused instead of quietly overwriting it. The second person gets a "409 Conflict" response saying "Someone else changed this at the same time. Please try again." This covers cases such as:

- an organizer cancelling a hike at the moment the Close Hike job closes it
- two people registering with the same invitation code, so each code can be used only once
- an administrator and a hiker editing the same profile at the same time

**Rules the database enforces:** A few rules are also enforced by the database itself, so they hold even when two requests arrive at exactly the same moment:

- A hiker can have only one active sign-up per hike, so double-clicking Sign up cannot create two.
- Each email address can belong to only one account, ignoring upper and lower case.

**Hike capacity:** To decide whether a hiker is confirmed or waitlisted, the system counts how many confirmed sign-ups the hike already has. When several hikers sign up at the same moment, each one can do this count before the others' sign-ups are saved. We tested this against PostgreSQL: three hikers who signed up at the same time for a hike with two spots were all confirmed. To fix it, each new sign-up now also increases the hike's version number. Sign-ups for the same hike that happen at the same time then conflict like any other simultaneous change: one goes through, and the others are asked to try again. On the retry the count is correct, so those hikers are confirmed or waitlisted as they should be. After the fix, we repeated the test 15 times and the hike never went over capacity. Sign-ups for different hikes don't interfere with each other.

**Scheduled jobs:** The two scheduled jobs never run at the same time as each other. Close Hike runs every minute, and Send Hike Reminder runs every day at 8:00. Each hike is handled separately, so if something goes wrong with one hike, the problem is logged and the job moves on to the next. An administrator can also start either job by hand from the Admin Tools page, and this can happen while a scheduled run is in progress:

- Closing is still safe: a hike can't be closed twice. Either the version check stops the second attempt, or the rule that only open or full hikes can be closed does.
- Reminders are not protected: pressing Send Hike Reminders during the 8:00 run can email the same reminder twice.

## User Experience Design

### User Interface Wireframe and Storyboards:

Includes the Sign In, Sign Out, and Sign Up for Hike storyboards:
![Storyboard Design](images/wireframes-storyboards.png)

#### Create Hike

![Create_Hike_Storyboard.png](images/Create_Hike_Storyboard.png)

## Generative AI declaration:

Generative AI tools were used to sanity-check consistency across the project, assist with syntax checking and compilation troubleshooting, clarify the process for setting up the CI workflow, and help design the user interface. The team reviewed and validated the resulting work.

## Demonstration

Link to demonstration video: [CAR-HMS demo (Google Drive)](https://drive.google.com/file/d/1lp4xepf8SaKzlJc6g5lfMUp3hcg7WBdb/view?usp=sharing)

## References

1. _Introduction to Domain-Driven Design_. University of Ottawa. SEG3102 Software Design and Architecture, Fall 2026. Lecture slides (content adapted from Prof. Stéphane Somé).
2. _Domain-Driven Design: Strategic Design_. University of Ottawa. SEG3102 Software Design and Architecture, Fall 2026. Lecture slides (content adapted from Prof. Stéphane Somé).
3. _From Strategic to Tactic Design_. University of Ottawa. SEG3102 Software Design and Architecture, Fall 2026. Lecture slides (content adapted from Prof. Stéphane Somé).
4. _Introduction to Software Architecture_. University of Ottawa. SEG3102 Software Design and Architecture, Fall 2026. Lecture slides (content adapted from Prof. Stéphane Somé).
5. _From design to architecture_. University of Ottawa. SEG3102 Software Design and Architecture, Fall 2026. Lecture slides (content adapted from Prof. Stéphane Somé).
6. _Concurrency View I_. University of Ottawa. SEG3102 Software Design and Architecture, Fall 2026. Lecture slides (content adapted from Prof. Stéphane Somé).
7. _Services and web APIs_. University of Ottawa. SEG3102 Software Design and Architecture, Fall 2026. Lecture slides (content adapted from Prof. Stéphane Somé).
8. _REST APIs, OpenAPI and GraphQL_. University of Ottawa. SEG3102 Software Design and Architecture, Fall 2026. Lecture slides (content adapted from Prof. Stéphane Somé).
9. _External services and Docker_. University of Ottawa. SEG3102 Software Design and Architecture, Fall 2026. Lecture slides (content adapted from Prof. Stéphane Somé).
10. _The auction system infrastructure_. University of Ottawa. SEG3102 Software Design and Architecture, Fall 2026. Lecture slides (content adapted from Prof. Stéphane Somé).
11. _Docker Compose and Kubernetes_. University of Ottawa. SEG3102 Software Design and Architecture, Fall 2026. Lecture slides (content adapted from Prof. Stéphane Somé).
12. _Kubernetes, the cloud, and the module view_. University of Ottawa. SEG3102 Software Design and Architecture, Fall 2026. Lecture slides (content adapted from Prof. Stéphane Somé).
