# CAR-HMS Deliverable 2

## Cover Page

**Team:** SEG3102 Fall 2026 — Group 04

**Project:** Cairn Hiking Event Management System (CAR-HMS)

**Course:** SEG 3102, Fall 2026

**Deliverable:** 2 — Domain

**Date:** November 8, 2026

| Name               | GitHub username | Student number |
| ------------------ | --------------- | -------------: |
| Savini Welihinda   | savini847       |      300351565 |
| Emily Jette        | emilyjette      |      300355657 |
| Lining (Nicole) Ao | ncol488         |      300354172 |
| Keno Obuwoma       | oobuw041        |      300345036 |
| Tristan Lauter     | tristan017      |      300428312 |

## Executive Summary:

This document presents the domain design of the Cairn Hiking Event Management System (CAR-HMS), a web-based application that lets the Cairn Hiking Club manage hiking events and share information about them with its members and the general public. It is intended for the club’s stakeholders, the project managers, and the developers and testers who will build and maintain the system. It includes detailed sub-domain class diagrams defining Aggregate Roots, Entities, and Value Objects, as well as Level 1 and Level 2 use case realization sequence diagrams illustrating how facades, factories, repositories, domain entities, and event emitters collaborate to satisfy system requirements.


## Team and Roles:

| Person | Team member | Subdomain model (UML class)                                                                                                                        | Use-case realizations             | Code and tests                                                                                                                                                                                                                 | Document                                                                                        |
| ------ | ----------- | -------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ----------------------------------------------------------------------------------------------- |
| 1      | Keno        | Hike (Core): Hike entity, lifecycle, capacity, status, and associations with Trail and Organizer.                                                  | Create Hike; Close Hike.          | Hike entity/aggregate, `HikeFactory`, `HikeRepository`, `HikeFacade`, applicable Hike domain events, `CreateHikeImpl`, `CloseHikeImpl`, Cucumber features and step definitions, and test stubs.                                | Hike assumptions and design decisions; executive summary.                                       |
| 2      | Savini      | Hike (Core): Sign-up entity and status, associations with Hiker and Hike, waitlist behavior and ordering.                                          | Sign Up for Hike; Cancel Sign-up. | Sign-up entity and domain logic, `SignUpFactory`, `SignUpRepository`, coordinated `HikeFacade` operations, applicable sign-up domain events, use-case implementations, Cucumber features and step definitions, and test stubs. | Sign-up and waitlist assumptions and design decisions; cover page and styling.                  |
| 3      | Emily       | Hiker (Supporting): Hiker entity/aggregate, profile, membership status, waiver acceptance, guardian information, and leader certification.         | Register Hiker; Update Hiker.     | Hiker aggregate, leader-certification concept as determined by the design, `HikerFactory`, `HikerRepository`, `HikerFacade`, domain events, use-case implementations, Cucumber features and step definitions, and test stubs.  | Hiker assumptions and design decisions.                                                         |
| 4      | Tristan     | Trail (Supporting): Trail concept and trail information. Notification (Generic): notification-related concepts.                                    | Cancel Hike; Send Hike Reminder.  | Trail model and interfaces, notification logic, `EmailService` interface, use-case implementations, coordinated Hike/Sign-up facade interactions, Cucumber features and step definitions, and test stubs.                      | Trail and notification assumptions and design decisions; generative AI declaration; references. |
| 5      | Nicole      | Authentication (Generic): user account and authentication roles. Reporting (Supporting): trail-usage query criteria and statistical metric models. | Browse Hikes.                     | `BrowseHikesImpl`, Cucumber step definitions for `Browse_hikes.feature`, shared test-suite coordination and CI workflow.                                                                                                       | Account/report assumptions and design decisions; CI bonus setup and run evidence.               |

## Assumptions:
- The only membership statuses are Active and Inactive 
- Skill level can be a beginner, an intermediate, or an expert. 
- Organizer levels are participant (every hiker by default) and organizer 
- Trail information is treated as externally sourced reference data from the NCC. CAR-HMS does not create or modify NCC trails.
- Each trail is identified by a TrailId, and trail properties such as difficulty and open season are modeled as value objects.
- The Trail subdomain exposes trail information through a TrailFacade, while trail data is accessed through a TrailRepository interface.
- Notifications are treated as a generic capability, and email delivery is abstracted behind an EmailService interface.
- Notification messages are created and sent when required and are not stored permanently for Deliverable 2.
- Cancelling a hike also cancels all confirmed and waitlisted sign-ups associated with that hike before cancellation emails are sent.
- Hike reminders are sent only to hikers with confirmed sign-ups.
- If the weather forecast cannot be obtained, the reminder is still sent without a weather warning; if rain or snow is forecast, the reminder includes a weather warning.

- The only membership statuses are Active and Inactive
- Skill level can be a beginner, an intermediate, or an expert.
- Organizer levels are participant (every hiker by default) and organizer

### Authentication

- A user account can exist without a linked hiker profile. `hikerId` is optional, and the account refers to the Hiker aggregate by ID only.
- An account has exactly one status (`ACTIVE`, `SUSPENDED`, or `INACTIVE`) and at least one role (`HIKER`, `HIKING_ORGANIZER`, or `ADMINISTRATOR`).
- Email is assumed unique across accounts and is the account lookup identifier. A password is stored as a hash, never as plaintext.
- `UserRole` is the authorization source of truth. `OrganizerLevel` describes a hiker's profile and does not itself grant account permissions.
- Authentication operations in this scope are account lookup and authorization checks. Since no account lifecycle state changes are modeled here, no domain events are required. The account factory and repository are domain interfaces; their in-memory implementations are test-only stubs.

### Reporting

- A trail usage report is calculated on request and is not persisted. `TrailUsageQuery` and `TrailUsageReport` are immutable value objects, not entities or aggregate roots; therefore no report repository is needed.
- One query produces one report. Both objects refer to a Trail by `trailId` only.
- A hike is included when its scheduled date is within the requested date range, inclusive. `totalParticipants` counts confirmed sign-ups across included hikes, rather than distinct hikers.
- Query start date must not follow end date; report period start must not follow period end; the report must correspond to the query's trail and date range; counts must be non-negative; and cancelled hikes cannot exceed total hikes.
- This deliverable defines the Reporting domain model and facade contract, not the complete statistics calculation. Computing report totals requires reading hike and sign-up data owned by other subdomains.
- No factory is needed for these value objects because construction is direct and their validation is local to the value objects. No reporting domain event is needed for this read-only operation.

### SignUp and Waitlist
- A hiker must have an active membership to sign up for a hike.
- A hiker's skill level must be equal to or no more than one level below the hike's difficulty.
- A hiker can have only one active signup per hike. Cancelled signups do not prevent the hiker from signing up again.
- When a hike reaches its capacity, additional eligible hikers are placed on a waitlist instead of being confirmed.
- The waitlist follows a first-in-first-out order based on signup time.
- A confirmed signup can only be cancelled while its corresponding hike is open or full. A signup cannot be cancelled after the hike is closed. 
- Cancelling a waitlisted signup removes the hiker from the waitlist but does not affect the hike capacity.
- If a confirmed signup is cancelled, the earliest waitlist hiker is promoted to confirmed, if one exists. If a confirmed signup is cancelled and there are no waitlisted hikers, the newly available spot remains open. 

### Identifier type note

- `UserId`, `HikerId`, and `TrailId` are domain-specific names represented by `UUID` aliases in the current implementation. This communicates intent but does not provide compile-time protection against mixing identifiers.

## Design Decisions
- Data passes into use cases as DTOs in the application layer so domain entities are never exposed.
- Domain events are used instead of calling a notification service directly. Where a use case says "the system emails the hiker", the domain emits an event through an EventEmitter interface and the email is a reaction to it. 
- Enumeration-based value objects are used to represent concepts with a fixed set of possible values, such as HikeStatus, SkillLevel, SignUpStatus. This ensures that only predefined, valid values can be assigned to these attributes.
- SignUp is modeled as a separate entity with its own ID, signup time, hiker ID, hike Id, and status.
- Waitlisted signups are retrieved in chronoogical order using signup time so that the earliest signup can be promoted when a confirmed signup is cancelled.
- Hike status changes are delegated to HikeFacade instead of allowing signup operations to modify hike information directly

## CI Bonus Evidence

- The GitHub Actions workflow is manually triggered from the Actions tab with `workflow_dispatch`; it does not run on each push.
- The workflow runs `./gradlew test`. The Cucumber suite selects the `contracts` directory, so the task runs the team's contracts along with unit tests.
- First test-execution run: [GitHub Actions run #6](https://github.com/SEG3102-Fall2026/seg3102-f26-group-04/actions/runs/42440380798) was set up after implementation work had already begun, so it does not show every contract failing from the start of the process. By this run, the four Browse Hikes scenarios were implemented and passed; the overall run failed because other contracts still had undefined steps.
- Successful test-execution run: [GitHub Actions run 42552763783](https://github.com/SEG3102-Fall2026/seg3102-f26-group-04/actions/runs/42552763783) completed successfully, with the `./gradlew test` workflow passing.

## Domain model:

#### Hike:

[![](https://mermaid.ink/img/pako:eNp1U01v2zAM_SsCz04Q24ntCUWAIcmwAl47INtl8IWzNEebLRm0vLUN0t9e-TMZsOlC8pHvkaLsM-RGSOCQl9g0e4UFYZVp5k6PsI_ql2TnAbm7w6IgWaCVjIyx2-2AMyU4O7nCezECVtlScna0pHQxYkI2OanaKqOnDJvKCVXJBzNrNBbJ7l2vL6pyWqnJsZzCSbIlHPT2ozf3QlEqLdm_eYYK1OpFEr-6c9_atVW5qlHbxtFVY9lrtwVX8TqW_EF3P5eQ4j8FOdaYK_vM2b22A3bJ-uHGgtv1Hi3atjnPGbfn31i2kpnvP2V-3XJ3Hj8fHm7CD1_T9CbcpY_Hw_4WeP-wO6Rph_01xTRH_7oZ-Bkws1hsR_c6FO9ewdmOdZ0ePChICeA_sGykB5WkCrsY-ktkYE_S7Rq4c0mK9mmRm9JQBpm-OK7b7DdjKuCWWscm0xanWauthXur8UOcUZJaSNqZVlvgYdhrAD_DE_DYXwbxJny3DqIk9jfx2oNn4P4qWUZBEEZBnMRhtI6TiwcvfdfVMg5Wmyj0_TBKHC3YeCCFsoY-jb9CZy5vqqby4w?type=png)](https://mermaid.live/edit#pako:eNqFk81u2zAMx19F4CkD3Cy2E9sVtlySBulhCDaklyIXVaIdIbaVyjLQNsgT7RF265NNlj-2Luvmg0CR_P1FyuIJuBIIFCp8rLHkuJQs06zYlcR-jBulyeYbYRXZ6IyV8gV1GzoybSSXR1YacrdoEl6_1xUSzip8_fHpQX-cLzQyg2t5wEtku2qRlHEmemCrmcxXznNJrNXfkEZdv4u8R_RAi9j-ruZz2wUlfCh5tLfLbZmqD22S7bFJWq-oQCZyWeLmQD4Tvkd-WHaeUR_ySGVsHUurtZUFvpXYrigxTadOQFau65tcZvIhx5GL3Ir_KgiZppLXuXm2Ihkap7IcnL3OH9UrSyqddScPv_RrzXKZShQj1bsuSvB-O7JTVUczdMJK0Sk31q87ajPf3iD5xz2jpRur3YEHmZYCaMryCj0oUBes2cPJJYHZY4E7oNbUKOqnK65ypXewK8-Wta_gXqkCqNG1pbWqs_2gVR-FraF774NX2wJQL1RdGqDBtdMAeoInoLE_DuJZeD0NoiT2Z_HUg2eg_iQZR0EQRkGcxGE0jZOzBy_u1Mk4DiazKPT9MEosFkQeoJB2pr60Q-dm7_wTuyoouA)

#### Hiker:

[![](https://mermaid.ink/img/pako:eNp1VNGOojAU_RXSZzWggto3dCa7JK4ax8wmE1665QrNQEtKcXXM_Pu2sKIDDA-k95x7T2_PpVwRFREgjEJOU1IUT4zEkmQhj5gEqpjg1mEZcks_FW_9ZO8grWvIQ2VAFlnYSgwWRA3GT0wRU7vS2pp_UZLxuFb51FkPcjspjiyFuyAn2WNJDeaJ4LApsz966zaXiAz8KJKg1dpcRBRsj0smVaK5taAkfdLQjYYMZAycXlaCK0LVpm_vdtLO9NLJKt5Zmq7hBKmhmuB22Napf4E5SpGw_EUbVRb34_urQ_D6fIuCzS3uEflN2AmkTynkinD64CGpMDCjWQqRAuFtxrjw6MiBZY0rcUlkxAhvudHTwRpIBHIFUrEjo9XE703QBv5ucqwoSmh30th-zpm8dNmeNrYyJpx9gKwsv9aUeXb-_hCsgp2_OdzB7f6HvwnenveNln7X6_rbFsOhFSInRM3Hia28XvWndaaJrawF9Rd2Joitvy2oW2iPRqa2z3tspV30W4Wvtuli8QVAAxRLFiGsZAkDpG9BRkyIKoNDpBJ9M0KE9VJCVJ6HVKRChvpH8qlLc8LfhMhu1VKUcYLwkaSFjsrcXMz_v5omBbhpXZRcIezYlQTCV3RG2HNHC28y9xauu5g4M28yQBedM7dHjrPwZrbrjsdjbzr9HKCPalN75NrObDaej-3FVFdp6h8PBJd1?type=png)

#### SignUp:
![](./images/signupdomainmodel.png)

#### Trail:
```mermaid
classDiagram

class Trail {
    +TrailId id
    +String name
    +String type
    +String surface
    +TrailDifficulty difficulty
    +OpenSeason openSeason
    +String sector
    +String area
    +Boolean parkingAvailable
    +StartingPoint startingPoint
    +Boolean hikingPermitted
    +isOpenOn(date) Boolean
    +permitsHiking() Boolean
}

class TrailId {
    +String value
}

class TrailDifficulty {
    +DifficultyLevel level
}

class DifficultyLevel {
    EASY
    MODERATE
    DIFFICULT
    MOST_DIFFICULT
}

class OpenSeason {
    +Season season
    +includes(date) Boolean
}

class Season {
    YEAR_ROUND
    SUMMER
    WINTER
}

class StartingPoint {
    +String description
    +Double latitude
    +Double longitude
}

class TrailRepository {
    +findById(id) Trail
    +findAll() List
}

class TrailFacade {
    +findTrail(id) Trail
    +isHikingPermitted(id) Boolean
    +isOpenOn(id, date) Boolean
}

Trail *-- TrailId
Trail *-- TrailDifficulty
Trail *-- OpenSeason
Trail *-- StartingPoint

TrailDifficulty --> DifficultyLevel
OpenSeason --> Season

TrailFacade --> TrailRepository
TrailRepository --> Trail
```

#### Notification:

```mermaid
classDiagram

class Notification {
    +String recipient
    +String subject
    +String body
    +NotificationType type
}

class NotificationType {
    HIKE_CANCELLED
    HIKE_REMINDER
}

class EmailService {
    +send(notification)
}

class WeatherForecast {
    +Boolean rainExpected
    +Boolean snowExpected
}

class WeatherService {
    +getForecast(location, date) WeatherForecast
}

EmailService --> Notification
Notification --> NotificationType
WeatherService --> WeatherForecast
```
#### Authentication:

![](https://mermaid.ink/svg/pako:eNqNU21vmzAQ_ivWfdpLggIJpLGqSKhBDZpKJ0j3ofO0eNgl3gBHxnTtovz3GUgXskXb_MV3z91zz-nO3kEqGQcMaU6raiFopmhBSmROi6Cl-MYV2nVQcy4vg1IL_YyGQ-RnmeIZ1RzFUur5_Jj1tuWFDAnWgXtS9sveVVz5aSrrUp8v_rfaDblXusUSrUSZIV5Qkf8Jb43md6nYklabM01uuvtsp4cuE011XZ32-kjzmiP55StPTxr0r1bhh-DoJ3fJ-yBaBIsjFEb9pDPDiWXO_09tGb4L4hM3jK4_38bXfhTe9yP-4iaMwmQV-6vb-Dfhbs0ERpZlE0CWNT86_V3hl1mhV4IhxR9ed_x-DoGGJc376KzTCWJUtcY_eJb15iDdTsLoUkNZr9cfU6E5Rs4nGECmBAOsVc0HUHBldm9caKdGQG94wQlgYyrO6qdhKnOpCJByb6hbWt5LWbywlayzDeAHmlfGq7fMPLzDb_iFKl4yrq6aXgGPZ20NwDt4AjydWmPb9S7siTt17Zk7HsAzYMf1rNHEsyeOO72wHXc_gB-t5shynbEzMyFvYpuQZ_I5E1qqm8NvbK79Tx3-D3w?bgColor=white)

#### Reporting:

![](https://mermaid.ink/svg/pako:eNqtU8FunDAQ_RVrTm3KIlhgAStaqWoiNVIrtUl7qbi4eEKcGhsNpsp2tf9eQ9gm2Wxyqi8e-817nnm2t1BbicCh1qLvz5RoSLSVYX5MO-wbCaW_96LBrwPShm3vwXGcnv4WekBmf95i7dbrB-TdxLqQzN3Pj5BPthb6TDhkvRPkxugoikY-YLvKHK_pEjtL7j8W1SEpK6_G0l7Bz81j9oVx2CAxZ53QH9Uv7F8Cv3hZVatOGHcsxx9So9YoJ5EPdjDu5f6fNn1unHIb9r5pCJuxULL2ePdKHmge3nAFcQVssVjP0TO3OevIyqHe9_lc4MTTwvCJgGfNvr9RkhFevz0kz-qvsvdcCKAhJYE7GjCAFqkV4xImUypwN9hiBdyHhHK4W9RWW6qgMjtP9f7_sLbds8kOzQ3wa6F7vxo66f2bf8K_FP8ckaYbAR6v8kkD-BbugGdlGCVJUizTOMvzOC3SADbAl8s8LPLS75ZpkmRlUuwC-DMdG4WrVZRGRRYty5VPiLMAUCpn6fP8Gcdp9xfcvByg?bgColor=white)

## Use case realizations:

## Browse hikes:

#### Level 1:

![](https://mermaid.ink/svg/pako:eNp9k99v0zAQx_8V6546Ke2y5kcXC_UBJsQkEEiFF1YeXOfWWIvjcHZgper_jt00Lds6_JTz3ed7P-LbgjQlAgeLPztsJN4osSahlw3zR0hniH2zSL3dCnJKqlY0jr0l89viB_WAt7qtX_qD572QosTzPhqcvTskGc_nT1U5Wx1tO_IF0uaiD38a58FTOs4sCpLV5xabHpSkHJISEXOmFIPEiRifSWw8zaqAM9tpLUihfbOiy_nIGnJYstWGlcLhQeyVqp6rBjaQ1vlp3Hj8q9LHEZjWsbuQkm5LpixrCS027kfvfbVrGtpeo1s8qLr-QuZe1Tg6SF2c-H_Cz_VsA_0Rf2EdMY16hWQr1S6ccJ39TxEvZNAxLZys0C6Oisw0DIWs9jPtxbAph9afaXrR8B74Pvg0f4hgTaoE7qjDCDSSFsGEbVBZgqvQTxO4_yQsu8exNLWhJSybnUf9y_tujB5oMt26An4vauutrg0_8_D4j7fkS0R6Z7rGAU_TvQbwLTwCz2aTYpbF06sknyZxmhcRbIAXyWSWJtM0TrI8TbPkahfBn33SeHI9Swt_sjwr8iLOriPAUvn9-tQv4H4Pd38BDjoxqw?bgColor=white)

#### Level 2:

![](https://mermaid.ink/svg/pako:eNp9UztvwjAQ_ivRTSAFlJAEiAeGgqoytJVadalYrPgIVomdXhyJFPHf65BSHgE82efvcffJ3kKiBQKDAr9LVAnOJE-JZwvl2JVzMjKROVfGeZJf-MgTLvD63RvmupBGU9W-f5ep-sjvIWoFuidPp-wGcuyoN5mct8CcpVTiNUfVSUgaJMldx2jBq-6Re4T3_gQaNeas7L442Ky1zh3kyWpfbmot-8sJmZPoUpmpVktJGYpOzZ2L7lX6bf4Nt5O0mJOimckiX_PqhWfY0ZRyJX-QWm50zr9M66Gai3vsdlx0mhfdGq1lpmybDRiVABdSkgKYoRJdyJAyXh9hW0MWYFZo0cDsllCUm16i15oWsFA7S7XP41Pr7MAmXaYrYEu-LuypzAU3hwf9D7GeSNM6XGB-tJcAtoUNsGjUj0eRN_CD4SDwwmHsQgUsDvqjMBiEXhANwzAK_J0LP3tPrz8ehbFdwTgKPd8fhi6gqId8bv7U_mvtfgGL5R_x?bgColor=white)

## Create hike:

#### Level 1:

[![](https://mermaid.ink/img/pako:eNqFk81u2zAMx19F4CkD3Cy2E9sTtlySBelhCFaklyEXVaIdIbaVyTLQNsgT7RF265NVlj-2Lmvrg0CR_P1JytIJuBIIFCr8WWPJcSlZplmxK4n9GDdKk80NYRXZ6IyV8hF1GzoybSSXR1YacrtoEp5-1RUSzip8-v35Tn-cLzQyg2t5wEtku2qRlHEmemCrmcxXznNJrNX_kEZdv4q8RvRAi9j5ruZzOwUlfGh5tLfLdZmqD22SnbFJWq-oQCZyWeLmQL4Qvkd-WHaeUR_ySGVsH0urtZUFvpTYrigxzaROQFZu6q-5zORdjiMXuRbvKgiZppLXuXmwIhkap7IcnL3OP90rSyqddZWHX_q9ZrlMJYqR6l0XLXh_lexU1dEMk7BSdMqN9eeM2syXJ0jeOGe0dGO1O_Ag01IATVleoQcF6oI1ezi5JDB7LHAH1JoaRX1_xVWu9A525dmy9hb8UKoAanRtaa3qbD9o1Udhe-ju-5Bi66NeqLo0QAPfSQA9wT3Q2B8H8Sz8NA2iJPZn8dSDB6D-JBlHQRBGQZzEYTSNk7MHj67oZBwHk1kU-n4YJRYLIg9QSPukvrVvzj298zOMVChl?type=png)](https://mermaid.live/edit#pako:eNqFk01u2zAQha9CcOUCimtJtqQSrTd2DWdRGA2cTeENQ45kwpLoUhSQxPCJeoTucrKMqJ82dZNoQZDD9z3OUJwTFVoCZbSCnzWUApaKZ4YXu5Lgx4XVhmxuCK_IxmS8VI9g2q0jN1YJdeSlJbeLRvD0q66ACF7B0-_Pd-bjfGGAW1irA1wi21WLpFxw2QNbw1W-cpFLYq3_hzTu5lXkNaIHWgTru5rPsQpGxJDyaI_DdZnqD60Ia2xE6xWTwGWuStgcyBci9iAOyy4y6rc8UlnMY4leW1XAS4vtihHbVOoMVOWq_pqrTN3lMHI71_JdB6nSVIk6tw9okoF1Lssh2Pv8k71GUpusO3n4pd9rnqtUgRzpPnSRgvfXkZ2rPtqhEl7KzrmZ_bmjVvnyBskb9wxIN7N2RT2aGSUpS3legUcLMAVv1vTkRNTuoYAdZTg1IOv7K6FzbXZ0V56RxVfwQ-tiwI2us_2wqo8Sk-gePGXW1I0EEwCz0HVpKfMj50HZid5TFvvjIJ6Fn6ZBlMT-LJ569AE1k2QcBUEYBXESh9E0Ts4efXSnTsZxMJlFoe-HUYJYgHYgFfbUt7bpXO-dnwG3Wii0)

#### Level 2:

[![](https://mermaid.ink/img/pako:eNp9krFOwzAQhl_FuglEGhqniYMFXYqqdmCpxIKymPjaWjRxcBzUUvWJeAS2Phl2UlVCVNxg2b7vv_t19h4KLRE4NPjeYlXgoxIrI8q8Ii5qYawqVC0qS54nRDTk-NU2SArR4PH7_tXcjicGhcWZesO_ktnUS7hPTkUh5EXkF2O12V2AFmdmgbVuVI_1oPM1GI9vXCVOirOZq7Vb5tVSX_eUD2fHkb4lJy5NHk78f-yCk0Z8dMilSpxgqaxv2M9BejCcyxPrOQcOnMmuZahkn4AAVkZJ4EuxaTCAEk0p_Bn2HsjBrrHEHLjbGpTtdlDojTY55NXBad1UXrQugVvTOrXR7Wp9rtXW0jk5veP51mAl0Ux0W1ngNOlqAN_DFjiLQsqS-G5E04xFCRsFsAMeDbMwpTROKctYnI5Ydgjgs-s6DBkdJmkcRXGaORlNA0DpX-Wp_0zdnzr8AEeruh4?type=png)](https://mermaid.live/edit#pako:eNqFk81u2zAMx19F4CkD3Cy2E9sTtlySBelhCFaklyEXVaIdIbaVyTLQNsgT7RF265NVlj-2Lmvrg0CR_P1JytIJuBIIFCr8WWPJcSlZplmxK4n9GDdKk80NYRXZ6IyV8hF1GzoybSSXR1YacrtoEp5-1RUSzip8-v35Tn-cLzQyg2t5wEtku2qRlHEmemCrmcxXznNJrNX_kEZdv4q8RvRAi9j5ruZzOwUlfGh5tLfLdZmqD22SnbFJWq-oQCZyWeLmQL4Qvkd-WHaeUR_ySGVsH0urtZUFvpTYrigxzaROQFZu6q-5zORdjiMXuRbvKgiZppLXuXmwIhkap7IcnL3OP90rSyqddZWHX_q9ZrlMJYqR6l0XLXh_lexU1dEMk7BSdMqN9eeM2syXJ0jeOGe0dGO1O_Ag01IATVleoQcF6oI1ezi5JDB7LHAH1JoaRX1_xVWu9A525dmy9hb8UKoAanRtaa3qbD9o1Udhe-ju-5Bi66NeqLo0QAPfSQA9wT3Q2B8H8Sz8NA2iJPZn8dSDB6D-JBlHQRBGQZzEYTSNk7MHj67oZBwHk1kU-n4YJRYLIg9QSPukvrVvzj298zOMVChl)

## Close hike:

#### Level 1:

[![](https://mermaid.ink/img/pako:eNplkb1uwyAURl_FulMrOW6MHXBRlcVVlA4du1ReCNzEVmNIMUhpIz9RH6FbnqzYlrOU4QrQOd_l5wLSKAQOHX561BKfG3Gwoq10FMZUT8K6RjYnoV30Vkaii64_vsNIig6vv087-7Auj6bDbfOB_43tZjL2Qgo18wO6GTcqPSkheLFeB5pHcg67q0N5UfcQw8E2CvheHDuMoUXbimENl0GuwNXYYgU8TC0qf15IczS2gkr3wQ3HeDemBe6sD7Y1_lDfsvxJCTff-oagVmhL47UDni7HCOAXOANnaULYKnvMCS1YumJ5DF8DUySUkIwSVrCM5qzoY_gemy4TRpYrmqVpRougERoDqsYZ-zq9_PgB_R9X8H4K?type=png)](https://mermaid.live/edit#pako:eNplkL9uwyAQh1_FuqmVHNfGf3BRlcVVlA4du1ReCFwcqzG4GKS0kZ-oj9AtT1Ziy1nKcAL0-76DO4PQEoHBgJ8OlcDnljeGd7UK_Jprz41tRdtzZYO3KuBDcPlxAwaCD3j5fdqZh3V11ANu2w_8T2w3M7Hngsslf41upotazYgXr9Zrn2aBWGR3B19e5D2E0JhWAtvz44AhdGg6fj3D-QrXYA_YYQ3Mbw1Kd1oJfdSmhlqNnvXPeNe6A2aN87TRrjncXK6X3C6_vkVQSTSVdsoCyycDsDOcgNEkIjRPHzNSlDTJaRbCF7AkLqOCkLQgtKRpkdFyDOF76hlHlMR5kSZJWpQeI16HsrXavM6Dn-Y__gHh2X3d)

#### Level 2:

[![](https://mermaid.ink/img/pako:eNptkkFOwzAQRa9izQpEKE3SJsGCbgoIFmyQ2KBsTDxtLRI72E4FVD0RR2DHyRgnpQJBVk7--_O_nNlAZSQCB4fPHeoKL5RYWtGUmtHTCutVpVqhPbufM-HY53vnkFXC4efH2aM9mc1r4_BaPeFfx_VVcPAgXolKyP-Quz1yh61xyhv7-g8WqJV64kPQAFCh49nsiGI4q75bHBCFN_JwQKgBIZTCg5uds4XS8jdiWt9rytERNTOWLbq6jpjQkkkUslYa2YryW-EcysH1c_gu_eDwr0S5Tqz7Ur9UEkNrbJQPpfs7lJdr1D6go3051Ls8KlJ5tRYeyV1qiGBplQS-ELXDCBq0jQjvsAl8CX6FDZbA6WhRdi_HlamNLaHUW_LSnT4Y0wD3tiO3Nd1ytZ_VtZJidmuw_2qpCtq56bQHHk_6GcA38AI8j0dJPk1PJ0lW5PE0J_GVmHExypIkzZK8yNNskhfbCN761PEoT8bTLI3jNCvIlmQRoAy__nbYxX4lt182Zc_W?type=png)](https://mermaid.live/edit#pako:eNplkb1uwyAURl_FulMrOW6MHXBRlcVVlA4du1ReCNzEVmNIMUhpIz9RH6FbnqzYlrOU4QrQOd_l5wLSKAQOHX561BKfG3Gwoq10FMZUT8K6RjYnoV30Vkaii64_vsNIig6vv087-7Auj6bDbfOB_43tZjL2Qgo18wO6GTcqPSkheLFeB5pHcg67q0N5UfcQw8E2CvheHDuMoUXbimENl0GuwNXYYgU8TC0qf15IczS2gkr3wQ3HeDemBe6sD7Y1_lDfsvxJCTff-oagVmhL47UDni7HCOAXOANnaULYKnvMCS1YumJ5DF8DUySUkIwSVrCM5qzoY_gemy4TRpYrmqVpRougERoDqsYZ-zq9_PgB_R9X8H4K)

## Sign Up For Hike:

#### Level 1:
![](./images/signupforhikeL1.png)

#### Level 2:
![](./images/signupforhikeL2.png)

## Cancel Sign Up:

#### Level 1:
![](./images/cancelsignupL1.png)

#### Level 2:
![](./images/cancelsignupL2.png)

## Register hiker:

#### Level 1:

[![](https://mermaid.ink/img/pako:eNqtVltv2jAU_iuWn6gUEIS7pVZCtNIqrVXVbUza2IOJT8FqYjPboWVV__vsOBcKoRdteQDn-HznO8fn4jzhSDLABGv4nYKI4JzTpaLJXCD70NRIkSYLUHORSyIjFZpxzd0_1Wjjl6SQebU1VYZHfE2FQbew5NooargUN3QJDkX2hbWwqRRGyTgGdYCptg6R0zhdOEDk_gn6xO-5WDrhoeqNkomcUp05xcWGG2_dSQi6FHyTs7EaD6_hwdr2zolinfHVeXUF7hz1iq-dflK9kZ2tQ9h3yjee4sGvCPrM6YLH3Gz9XpGaPAHNs7P9wyVIp4uEm115YydaG12AVs7tS3EnA880iSJYG2ABWqZUMU7FNU3gxHPtM3jSKikEqUwDVHYa_0ZWUlb2LZ9LKEEbGnNGDZSpyqhKptyC07WQMtsEcT1zyEauUO40X1regR-GyAvOmVd9zU-uLxLK48nG_tBFDI3yBFrgNk5eZYIX2GNMRT0SFCmwZ1Jx5NYLhRqGon6P2a5KtLSujS3Tc7sKkF2aVKNTNJl-vZxd5HQVpoYw2an5t8LRYCpbjQr5dljyvhxcsUE_q0Pn-ptgoDojdHqKjErhl1erc8S3WRk3zWsVeWBtybrHw2qcesjb1ilBbCeN98vWCKIsjc1_csUKRRrHH_ZIsHdlZG8KNbyNj6Rk3_xOeyZU3U_0LTAAAfVd-m6zvgEpY34UFZX-esdFUtxxlcCRs6gdsmpH8iW1qdH6yLS08FlxbzKu1zHdTj2hn2EnOMBLxRkmWVpxAnbHveInZ3GOzQoSmGNilwpY-tiMZGzvXjwXzxZqL44fUiYFWsl0ucLkjtpaC3C6dvMyv-ZLqQLXDlOZCoNJtzdoZ1YwecKPmDQ7w3Zr3A87nbA37I764agf4C0m414rHHf73V44CofDzih8DvCfjLjdGo56g0G32xuOw7DdH1gAMBfwlf_cyL46nv8CTsntOw?type=png)](https://mermaid.live/edit#pako:eNqtVm1P2zAQ_iuWPxUprQhpA7UEUlWQhjQQYlsnbd0HNz5ai8TubKfQIf777DgvpU150ZYPrXO-554734vzhBPJABOs4XcOIoFzTueKZlOB7ENzI0WezUBNRSlJjFRowjV3_1SjlV-SSubVllQZnvAlFQbdwpxro6jhUtzQOTgU2Ra2wsZSGCXTFNQOptnaRY7TfOYAifsn6BO_52LuhLuqN0pmckx14RQXK268dSch6FLwVcnGWjy8hgdr2zsnqnXB1-bVFbhz1Au-dPpZ80Y2tnZh3ylfeYoHvyLoM6cznnKz9ntVasoEdM_Otg-XIJ3PMm425Z2NaG10AVo4ty_FnQw80yhJYGmABWieU8U4Fdc0gwPPtc3gSZukEKQKDVDFafwbWU3Z2Ld8LqEErWjKGTVQp6qgqplKC07XQupsE8T1xCE7pUK9031peQO-GyKvOCde9TU_ub7IKE9HK_tDZyl06hPogds4eJUJXmD3MVX1SFCiwJ5Jw1FarxRaGKr63We7KdHauja2TM_tKkB2aXKNTtFo_PVyclHSNZgWwmyj5t8KR4NpbHUa5Nthyft6cKUG_WwOnetvgoEKT9DpKTIqh19erc0R32Z13LSsVeSBrSXrHg9rceqhbFunBKmdNN4vWyOIsjw1_8kVKxR5mn7YI8HelZGtKdTxNj6Skm3zG-2ZUXU_0rfAAAS0d-m7zfoGpIz5UVRV-usdl0hxx1UGe86idciqDcmX3KZG6z3T0sIn1b3JuF6mdD32hH6GHeAAzxVnmBRpxRnYHfeKn5zFKTYLyGCKiV0qYPljN5GpvXvxVDxbqL04fkiZVWgl8_kCkztqay3A-dLNy_Kar6UKXDuMZS4MJlF_EBZWMHnCj5h0o3DYi6LoZBDFJ3EYHcUBXlu1QS88jodxfDToD6NhP34O8J-CN-wdxv3BcHAcHvfD-PDocBBgYC7eK_-1UXx0PP8FZyjtBg)

#### Level 2:

[![](https://mermaid.ink/img/pako:eNq9Vm1P2zAQ_iuWJaYipVVbmr5YGhIrTCCNCcFg0tZ9cOOjtUicznaADvHfd85L65LABzQtH1rHvjs_9_jucZ5olAqgjBr4nYGK4FjyhebJTBF8eGZTlSVz0OV7ZFNNbqSR7p-balisrri2MpIrriy5PnPL7BIW0ljNrUzVBV9A3XBqdVwznabK6jSOoSHymbqfImTn46AzfJe29BJNG3DL43SR73Eq70CXE3XL71zeQ57WQz5iXySfy1jadbFS9ziHxJkn4CgyS7li55th3Trf3dkreMjHBZ6ZKkz39kivPehggqvMGsKVIFfZPJHGYG6FScV8-_AQGWbEQAyRLZgD3drfnJK85xbQpJjAw2g7l9KdESHNKuZrn_LPqU5cgFc2ckCsb99y5N_wOCBLl8QxkhqUvB1FEawsiIAsMq6F5OorT2B_iwWDumNnRJfIcx7eG3GTrovpkRl2CEaTIodLLpbclNWhkTOiF_NWfxAGpD8Y4U_YLaO5J69Jh7KsNUakyUNVED3bze6l7XalKtT2Nl-rM89AQN25AURZr4zAI5JlPq1PEi7j1oakDrj3Jkg7lZ7HLHvBg3TLY9OMaccblPCoHXbIibLYGGSqoeD3A5liw_J5WpRHjemuY3rifkIfamy3p92R5loJ0L1xa5_8PHm0oFzpkwP-a-uxQ03Rl4xEDgW0eFkmxw7-R6LSh8aCqfHkt3f1lGLgMfXQYOXR9TIIIK-Ei6zK8N-k4OayOP6_mWzPfgc6at0Gt0EJzgyiO5p-O7s5CQhOaLvNoqk80X8766TUg5i80NEXEHPXBkiFrFagajoSeHGbEJ3uHlQh2B6qSrgbMe2IeXMHcyEKqasCvbdrTYZ1YszbffuWoCVc3x2ZSxAACYjWewUtStWt1BjhbVV7UUUFnOpu0d6tcuXn5efkSftrt9m0wFLcTvu1ENdnNKALLQVlToYDmgAau1f65Ixn1C6RixllONQgssd2lMb4bUNn6hld8Qr_kaZJ5a3TbLGkLJfPgGYrvGaqb6fNrAYnZ9M0U5ay3jiPQdkTfaRsGHYmw4PxcBKGk4PeaHgQ0LWz6XZ6vclw1A3Dfr8_HAyeA_on37XbCbu90ag_7ncnA_TCpb8kfw9j?type=png)](https://mermaid.live/edit#pako:eNp1lGuL4jAUhv9KCAxUqK5WW7UfBgZlWWEGlhX3w-KX2Bxr2Dbp5rJzkfnvk0u9jY6gaXqec943p6fucSEo4Bwr-GeAFzBnpJSkXnNkP8RowU29AdnuCy0kWimQiKiwRj_YX7t8Qw-0ZrwTuIZIzQrWEK7RauHYfNVQosHDvxk8X3MzLavP5ExwLUVVHfTP-aDrEvzVmgfk7g79Ai0Z_AfE-FaEu95q9_7eusmRggoK7bOinftd0Na39eogZyVHJdxkvE9H-aDH5kSTqA0HW91TGZ_tiPP0g5VPQafvQ8pVpkw1FXn9LmQdHcHO2UGXZlMzjYxv2K2D-njoZxSotsTVYc2p6Zdk--ArjZaacEokRT-l2LIK0OpM91ZnQp2WjhqQSnBSLexDaR1ApQAlpBdmJ28LoidwE6d2rHGa2qivJRToEx3gSPnlQmJzlHigFD0CobZLM7DDtGUF0UzwryUIpRdkVNjdHDRhlYqRkCXh7A3kox246iDK6aFxV-OgTFGAUreGoRB8y2R93tbLgVA78bwM-U_2S0qIOjjGpWQU51oaiHENsiZui_euwhrrHdSwxrm9lEDNS7cQlZBrvObvNtW-SX-EqA_ZUphyh_MtsV2LcTsH4Q_heFfa07k303CN88HI18D5Hr_gPEt702w4yaZpOh0Oxtkwxq-WmfR7g8E0G_fTNEmSbDR6j_GbV-330v5gPE4mSX86slk29AEZCna8)

## Update hiker:

#### Level 1:

[![](https://mermaid.ink/img/pako:eNqFkkuP2yAUhf8KYuWRHNdO6sd4MVI1UdVKXVSKZlN5Q-DaRjWQ8ug8ovz3gnGmmTbSeGFj7nfPAQ5HTBUD3GIDvxxICltOBk1EJ5F_iLNKOrEH3cllhlql0YMBjYiJ3-QL_-k_H9AnJri8idyBaMspPxBp0e7ZWBCBj6P_iajggXYenc2C_OruLna1yMAE1M5EMob3V7a4RcKjc7FFA9gtWMInkyzEXFhdiM0CW2LJGwUPBFPvNarHz0qL5JW7ub4mtxfcPhwYsWASCY8LupzWZNF3rXo-AeKyV8jNYCxeW3isLy0XcoGFyQBakwxFNyQgBGNGfkDGEusMSi4TuCZvwO5mNEjH0RvxfeZDZIiCj6bnlFiupA9W6YFI_hKyfs-BMHZ_2Z0ErbCJ9K_KN_gN09lXsvNh_RsBVbLnWuwcpWB8kDjFg-YMt1Y7SLEALUj4xcfQ32E7goAOt36ogbmnFVWT0h3u5Mm3-nv2Qylx7tbKDSNue-L3neJ47MvVf53VfnGg75WTFrdFUc4iuD3iJ9xummxdV-XHvGiqel2XvvjsobrObqu8LosiXzdlUzenFL_MtnlW5cVmU1Wbsizrpiya0x_3nyQo?type=png)](https://mermaid.live/edit#pako:eNqFkkuP2yAUhf8KYuWRnNSPOHFYjFRNVLVSF5Wi2VTeEHxtoxpIeXQeUf57wTjTTBupXtjX8N1zgMMJM9UCJtjATweSwY7TXlPRSOQf6qySThxAN3IeYVZp9GhAI2riN_nMf_jPB_SxFVzeRe5IteWMH6m0aP9iLIjAx-pfIip4gEzVxSzIL-7vYxdBBkZgdiKSIby_tLNbJDw6TRLUg92BpXw0yUxME4srsUlgRy19p-CBYOq9BvX0SWmRvHF3t9fkDoLbx2NLLZhEwtOMzqc1WvRNq46PgLjsFHITGCdvLTzOzy1XcoGF0QAq6BJFNyQgBGMGfkTGUusMSq4TuCVvwO4nNEjH6p34YelDbBEDH03HGbVcSR-s0j2V_DVk_T8H2rYP191J0AqbSP-ofIVfMF58ZXs5rL8jYEp2XIu9YwyMDxKnuNe8xcRqBykWoAUNv_gU-htsBxDQYOJLDa17XjA1Kt3gRp59q79n35USl26tXD9g0lG_7xTHY5-v_tuo9osD_aCctJjU5aSByQk_Y7LIq2q5yuq6qrLttsqKzSrFL5jk62JZV3VeFnW-KjdZVZ9T_Dr55stiu6nLrFqXq7rO1pv1-TcatyRb)

#### Level 2:

[![](https://mermaid.ink/img/pako:eNp1lGuL4jAUhv9KCAxUqK5WW7UfBgZlWWEGlhX3w-KX2Bxr2Dbp5rJzkfnvk0u9jY6gaXqec943p6fucSEo4Bwr-GeAFzBnpJSkXnNkP8RowU29AdnuCy0kWimQiKiwRj_YX7t8Qw-0ZrwTuIZIzQrWEK7RauHYfNVQosHDvxk8X3MzLavP5ExwLUVVHfTP-aDrEvzVmgfk7g79Ai0Z_AfE-FaEu95q9_7eusmRggoK7bOinftd0Na39eogZyVHJdxkvE9H-aDH5kSTqA0HW91TGZ_tiPP0g5VPQafvQ8pVpkw1FXn9LmQdHcHO2UGXZlMzjYxv2K2D-njoZxSotsTVYc2p6Zdk--ArjZaacEokRT-l2LIK0OpM91ZnQp2WjhqQSnBSLexDaR1ApQAlpBdmJ28LoidwE6d2rHGa2qivJRToEx3gSPnlQmJzlHigFD0CobZLM7DDtGUF0UzwryUIpRdkVNjdHDRhlYqRkCXh7A3kox246iDK6aFxV-OgTFGAUreGoRB8y2R93tbLgVA78bwM-U_2S0qIOjjGpWQU51oaiHENsiZui_euwhrrHdSwxrm9lEDNS7cQlZBrvObvNtW-SX-EqA_ZUphyh_MtsV2LcTsH4Q_heFfa07k303CN88HI18D5Hr_gPEt702w4yaZpOh0Oxtkwxq-WmfR7g8E0G_fTNEmSbDR6j_GbV-330v5gPE4mSX86slk29AEZCna8?type=png)](https://mermaid.live/edit#pako:eNp1VNGOojAU_RXSZzWggto3dCa7JK4ax8wmE1665QrNQEtKcXXM_Pu2sKIDDA-k95x7T2_PpVwRFREgjEJOU1IUT4zEkmQhj5gEqpjg1mEZcks_FW_9ZO8grWvIQ2VAFlnYSgwWRA3GT0wRU7vS2pp_UZLxuFb51FkPcjspjiyFuyAn2WNJDeaJ4LApsz966zaXiAz8KJKg1dpcRBRsj0smVaK5taAkfdLQjYYMZAycXlaCK0LVpm_vdtLO9NLJKt5Zmq7hBKmhmuB22Napf4E5SpGw_EUbVRb34_urQ_D6fIuCzS3uEflN2AmkTynkinD64CGpMDCjWQqRAuFtxrjw6MiBZY0rcUlkxAhvudHTwRpIBHIFUrEjo9XE703QBv5ucqwoSmh30th-zpm8dNmeNrYyJpx9gKwsv9aUeXb-_hCsgp2_OdzB7f6HvwnenveNln7X6_rbFsOhFSInRM3Hia28XvWndaaJrawF9Rd2Joitvy2oW2iPRqa2z3tspV30W4Wvtuli8QVAAxRLFiGsZAkDpG9BRkyIKoNDpBJ9M0KE9VJCVJ6HVKRChvpH8qlLc8LfhMhu1VKUcYLwkaSFjsrcXMz_v5omBbhpXZRcIezYlQTCV3RG2HNHC28y9xauu5g4M28yQBedM7dHjrPwZrbrjsdjbzr9HKCPalN75NrObDaej-3FVFdp6h8PBJd1)

## Cancel Hike
#### Level 1:
```mermaid
sequenceDiagram
    actor User as Organizer / Administrator
    participant UC as CancelHikeImpl
    participant HF as HikeFacade
    participant SF as SignUpFacade
    participant ES as EmailService

    User->>UC: cancelHike(hikeId, userId, reason)

    UC->>HF: cancelHike(hikeId, userId, reason)
    HF-->>UC: cancelled hike

    UC->>SF: cancelSignUpsForHike(hikeId)
    SF-->>UC: affected hikers

    loop each affected hiker
        UC->>ES: sendCancellationEmail(hiker, hike, reason)
    end

    UC-->>User: cancellation successful
```
#### Level 2:
```mermaid
sequenceDiagram
    actor User as Organizer / Administrator
    participant UC as CancelHikeImpl
    participant HF as HikeFacade
    participant HR as HikeRepository
    participant H as Hike
    participant EE as DomainEventEmitter
    participant SF as SignUpFacade
    participant SR as SignUpRepository
    participant S as SignUp
    participant ES as EmailService

    User->>UC: cancelHike(hikeId, userId, reason)

    UC->>HF: cancelHike(hikeId, userId, reason)

    HF->>HR: findById(hikeId)
    HR-->>HF: hike

    HF->>H: cancel(reason)
    H-->>HF: HikeCancelled event

    HF->>HR: save(hike)
    HF->>EE: emit(HikeCancelled)

    HF-->>UC: cancelled hike

    UC->>SF: cancelSignUpsForHike(hikeId)

    SF->>SR: findByHikeId(hikeId)
    SR-->>SF: signUps

    loop each confirmed or waitlisted sign-up
        SF->>S: cancel()
        S-->>SF: SignUpCancelled event
        SF->>SR: save(signUp)
        SF->>EE: emit(SignUpCancelled)
    end

    SF-->>UC: affected hikers

    loop each affected hiker
        UC->>ES: sendCancellationEmail(hiker, hike, reason)
    end

    UC-->>User: cancellation successful
```
## Send Hike Reminder
#### Level 1:
```mermaid
sequenceDiagram
    actor Scheduler as System Scheduler
    participant UC as SendHikeReminderImpl
    participant HF as HikeFacade
    participant SF as SignUpFacade
    participant WS as WeatherService
    participant ES as EmailService

    Scheduler->>UC: sendReminder(hikeId)

    UC->>HF: getHike(hikeId)
    HF-->>UC: hike

    UC->>SF: getConfirmedHikers(hikeId)
    SF-->>UC: confirmed hikers

    UC->>WS: getForecast(startingPoint, hikeDate)
    WS-->>UC: forecast or unavailable

    loop each confirmed hiker
        UC->>ES: sendReminder(hiker, hike, forecast)
    end
```
#### Level 2:
```mermaid
sequenceDiagram
    actor Scheduler as System Scheduler
    participant UC as SendHikeReminderImpl
    participant HF as HikeFacade
    participant HR as HikeRepository
    participant SF as SignUpFacade
    participant SR as SignUpRepository
    participant HikerR as HikerRepository
    participant WS as WeatherService
    participant ES as EmailService

    Scheduler->>UC: sendReminder(hikeId)

    UC->>HF: findHike(hikeId)

    HF->>HR: findById(hikeId)
    HR-->>HF: hike
    HF-->>UC: hike

    UC->>SF: findConfirmedSignUps(hikeId)

    SF->>SR: findByHikeId(hikeId)
    SR-->>SF: signUps
    SF-->>UC: confirmed signUps

    UC->>WS: getForecast(hike.startingPoint, hike.date)

    alt forecast available
        WS-->>UC: forecast
    else forecast unavailable
        WS-->>UC: no forecast
    end

    loop each confirmed sign-up
        UC->>HikerR: findById(signUp.hikerId)
        HikerR-->>UC: hiker

        UC->>ES: sendReminder(hiker.email, hike, forecast)
    end
```

## Generative AI declaration:

Generative AI tools were used to sanity-check consistency across the project, assist with syntax checking and compilation troubleshooting, and clarify the process for setting up the CI workflow. The team reviewed and validated the resulting work.

## References

- Mermaid. _Mermaid: Diagramming and charting tool_. https://mermaid.js.org/
- Mermaid Live Editor. https://mermaid.live/
- Mermaid Ink. _Render Mermaid diagrams as images_. https://mermaid.ink/
