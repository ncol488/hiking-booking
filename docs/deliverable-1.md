# CAR-HMS Deliverable 1

## Cover Page

Team Name: 

Project Name: 

Course: 

Date:  

Deliverable: 1  



## Executive Summary



## Team and Roles

| Member | Task | Percentage of Work |
|---|---|---|
| Savini Welihinda |Subdomains, repository high-level structure | 20% |
| Emily Jette |System context diagrams, initial contracts |20%|
| Nicole Ao |Use cases 1-4, query data |20% |
| Keno Obuwoma |Use cases 5-8, applications |20% |
| Tristan Lauter |Use cases 9-12, assumptions, initial contracts|20% |



## Assumptions


## System Context Diagram


## Subdomains

| Subdomains | Type | Rationale |
|---|---|---|
| **Hike management**  |Core | Hike management is the core functionality of the system as the purpose of the club is to organize and manage hiking events. It is a core subdomain as it defines the system and requires an in-house implementation. This domain mainly supports use cases: Browse Hikes, Sign Up for Hike, Cancel Sign Up, Close Hike, Create Hike, Cancel Hike. |
| **Hiker registration** |Supporting |Hiker registration supports managing hiker registration and waivers. This subdomain supports the system but gives no competitive advantage. This domain mainly supports the use case: Register Hiker.|
| **Hiker management** |Supporting |Hiker management supports managing hiker and organizer information including membership status and certifications. This system supports the system but gives no competitive advantage.  This domain mainly supports the use cases: Register Hiker, Update Hiker.|
| **Authentication** |Generic |Authentication consists of user verification for account log in and access. This subdomain helps individuals sign in and sign out of their accounts. Different companies and organizations typically perform this in the same way and established solutions exist. This domain mainly supports use cases: Sign In, Sign Out.|
| **Notification** |Generic |Notification is a subdomain used for sending email/text notifications reminding hikers of hikes, providing weather warnings, notifying waitlisted hikers, and sending hike registration confirmations. This domain mainly supports use cases: Send Hike Reminder, Sign Up for Hike, Cancel Sign-Up. |
| **Trail Information** |Supporting|Trail information supports the system by providing trail and path data from the NCC (National Capital Commission) that is needed to manage and organize hikes. This domain mainly supports use case: Create Hike.|
| **Reporting** |Supporting|Reporting supports the club’s administrative activities by providing statistics about trail usage, hikes, and participants. Reporting is a supporting subdomain as it has simple business logic and provides no direct competitive advantage. This domain mainly supports use case: Generate Trail Usage Report.|



## Use Case Analysis


## Requirements Analysis - Bonus


## References
