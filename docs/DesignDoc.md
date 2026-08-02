# PROJECT Design Documentation

## Team Information

- Team name: TeamFore
- Team members
  - Sahil Bachu
  - Kevin Botsis
  - Kyle G
  - Levi Haley
  - Orion M

## Executive Summary

This document gives a simple high-level overview of the U-Fund project and the design choices made so far. It consists of class diagrams, UML, sequence diagrams & more.

### Purpose

U-Fund is a web-based application designed to support the operations of a community garden by facilitating the tracking of funding needs and efficient management of cupboard inventory. The primary user groups are helpers, who can view and fulfill the garden's needs, and administrators, who oversee inventory management and control user access within the system.

### Glossary and Acronyms

> _**[Sprint 2 & 4]** Provide a table of terms and acronyms._

| Term | Definition                        |
| ---- | --------------------------------- |
| SPA  | Single Page                       |
| MVP  | Minimum Viable Product            |
| API  | Application Programming Interface |
| DAO  | Data Access Object                |
| JSON | JavaScript Object Notation        |
| UI   | User Interface                    |
| CRUD | Create, Read, Update, Delete      |

## Requirements

This section describes the features of the application.

### Definition of MVP

The MVP for this project is a working web app where a user can log in, view and search the list of needs, and an admin can manage cupboard items. The system should save its data in files and support the main helper and admin flows needed for the demo. The MVP also includes well-documented code, an AI feature for auto-generating descriptions for the admin, another AI feature for image generation and finally 2FA for added security.

### MVP Features

The MVP features for the project were developed across the following foundational epics:

- **Epic: U-Fund Manager**
  - Admins can add new needs to the cupboard.
  - Admins can edit existing needs.
  - Admins can delete needs from the system.

- **Epic: Authentication**
  - Users can log in as either an Admin or a Helper, changing the available features based on role.
  - Users can log out of the system securely.

- **Epic: Helper Actions**
  - Helpers can view the available needs and search for specific items.
  - Helpers can add needs to their checkout basket and remove them if necessary.
  - Helpers can proceed to check out the needs they wish to fund.

- **Epic: File-Based Data Storage**
  - The system persists all user, state, and cupboard data using a file-based storage mechanism to preserve information across application restarts.

### Enhancements

The following enhancements were implemented outside of the core MVP scope to improve system functionality, usability, and security:

- **Epic: Autofil AI**
  - Integrated AI (using Pollinations.ai) to auto-generate descriptions and images for Needs based on their name and category, streamlining the workload for administrators when creating/editing items in the cupboard.

- **Epic: 2FA (Two-Factor Authentication)**
  - Enhanced system security by implementing Two-Factor Authentication via QR code, ensuring user accounts require multi-step verification to log in safely.

## Application Domain

This section describes the application domain.

![Domain Model](DomainModel.png)

> _**[Sprint 2 & 4]** Provide a high-level overview of the domain for this application. You
> can discuss the more important domain entities and their relationship
> to each other._

The main domain objects in this project are `User`, `Need`, and `CheckoutBasket`. A `User` represents a helper or an admin who can log in to the system. A `Need` represents an item the garden needs, including its name, cost, quantity, category, and description. A `CheckoutBasket` belongs to one user and stores the needs and quantities that the user wants to fund. Admin users manage the list of needs in the cupboard, while helper users browse those needs and build a basket from them.

As the project progressed, we made constant modifications to our domain model. This includes the AI enhancements too.

## Architecture and Design

This section describes the application architecture.

### Summary

The following Tiers/Layers diagram shows a high-level view of the webapp's architecture.
**NOTE**: detailed diagrams are required in later sections of this document.

![The Tiers & Layers of the Architecture](architecture-tiers-and-layers.png)

The web application is built using the **Presentation**(frontend), **Application**(backend), **Data** tiered architecture.

The Presentation (frontend) is a client‑side SPA built with Angular, using HTML, CSS, and TypeScript to deliver the user interface and handle all user interactions.

The Application (backend) tier exposes RESTful APIs, implements business logic, and uses repositories/DAOs to interact with the underlying Data tier for persistence.

The Data contains the mechanisms responsible for storing, retrieving, and managing the application’s data using low‑level storage systems.

Both the Application and Data tiers are implemented using Java and the Spring Framework, with details of their internal components provided below.

### Overview of User Interface

This section describes the web interface and flow; this is how the user views and interacts with the web application.

![Login Page](login-ui.png)
![Basket Page](basket-ui.png)
![Cupboard Page](cupboard-ui.png)
![Helper Page](helper-ui.png)

Elements:

- Top Navigation Bar: Shows the page title ("Cupboard") and provides a search bar for filtering Needs by name.
- Search Bar: Integrated at the top of the Cupboard page; allows users to enter keywords to search Needs. Includes "Search" and "Clear" buttons for convenience.
- Add New Need Section: Presents a form to input information for a new Need, including name, cost, quantity desired, priority (from a dropdown), category, and description. Descriptions are auto-generated after entering name and category.
- Needs Table: Displays all current Needs in a scrollable table with columns for ID, name, cost, priority, quantities, category, description, image, and action buttons (edit/delete). Each row supports in-place editing.
- Image Controls: Shows a thumbnail image for each Need if available, plus a button to generate one using AI if missing.
- Deleted Needs Table: Provides a separate collapsible/secondary table listing deleted Needs, allowing for restoring or permanently erasing them.
- Error and Status Messages: Displays error messages at the top of the page, optionally providing details if parts of a Need are incorrectly filled in.

All UI elements use Angular's built-in template syntax and styles, with accessible, responsive layouts and custom component styling for a clean user experience.

###

> _Provide a summary of the application's user interface. Describe, from the user's perspective, the flow of the pages/navigation in the web application.
> (Add low-fidelity mockups prior to initiating your **[Sprint 2]** work so you have a good idea of the user interactions.) Eventually replace with representative screenshots of your high-fidelity results as these become available and finally include future recommendations improvement recommendations for your **[Sprint 4]** )_

Upon accessing the application, users are presented with the login page. Depending on their role, authenticated users are directed to different sections of the application to optimize workflow and maintain clear separation of responsibilities.

Helpers, after logging in, are navigated to the Needs page, where they can search for specific needs, view a comprehensive list of available items, and add selected items to their basket. From the Needs page, helpers have the option to proceed to the Basket page to review their chosen items and advance through the checkout process.

Administrators, upon successful login, are directed to the Cupboard page. Here, they have access to management functionalities, including adding new needs, editing existing needs, or removing needs as necessary.

This streamlined navigation ensures a user-friendly experience by clearly distinguishing between helper and administrator functionalities, thus maintaining an organized and intuitive user flow.

Future Recommendations:

Consistency: The Helper / Admin labels look more like buttons than labels. This can be fixed to be consistent with the rest of the labels.

Effeciency: Users can type in the amount of items to add to their basket only in the cupboard but not in the basket. Having them click the '+' or '-' buttons repeatedly is hindering effeciency. This should be fixed.

Satisfaction: Adding a 'history' for each user would satisfy not only the helpers but also the admins.

### Presentation Tier

> ![Presentation UML](presentation-uml.png)

These represent the angular components that we use in our application. There is an individual component for each major page that contains the frontend logic.

### Application Tier

> _**[Sprint 4]** Provide a summary of this tier of your architecture. This
> section will follow the same instructions that are given for the Presentation
> Tier above._

This is broken down into 3 layers - API, Business and Persistence. Any major process that the backend runs goes through all three of these layers.

#### API Layer

The API layer currently consists of controllers, such as `NeedController`, implemented with Spring Boot. These controllers serve as the entry point for client requests, handling HTTP methods (such as GET and POST) for operations like retrieving and creating Needs. Each controller interacts with underlying model and persistence classes to process the request, apply any business logic, and return the appropriate responses to the client.

> ![Replace with your API Layer class diagram 1, etc.](controller-uml.png)

For Sprint 2, the API layer includes:

- `NeedController` - handles requests for viewing, searching, creating, updating, and deleting needs.
- `UserController` - handles user login, logout, user creation, and user lookup.
- `CheckoutBasketController` - handles basket creation, basket updates, add/remove item actions, and checkout requests.

For Sprint 3, the API layer includes:

- `NeedController` - handles requests for viewing, searching, creating, updating, and deleting needs.
- `UserController` - handles user login, logout, user creation, and user lookup.
- `CheckoutBasketController` - handles basket creation, basket updates, add/remove item actions, and checkout requests.
- `NeedImageController` - handles requests for generating need images.

#### Business Layer

The Business layer includes a `NeedService` class, which is designed to encapsulate need-related business logic and validations. While its functionality is limited in the current implementation, future sprints will expand its responsibilities—for example, integrating support for authentication and enforcing additional business rules. This approach ensures a clear separation of concerns and provides a solid foundation for adding more sophisticated logic as the application evolves.

> ![Business UML](business-uml.png)
> ![Business Layer](business-layer.png)

For Sprint 2, the Business layer includes:

- `NeedService` - validates needs and supports need-related business rules.
- `UserService` - validates users and supports user creation and update rules.
- `AuthService` - handles authentication, session keys, and admin checks.
- `CheckoutBasketService` - supports basket validation, basket owner lookup, and basket item operations.

For Sprint 3, the Business layer includes:

- `NeedService` - validates needs and supports need-related business rules.
- `UserService` - validates users and supports user creation and update rules.
- `AuthService` - handles authentication, session keys, and admin checks.
- `CheckoutBasketService` - supports basket validation, basket owner lookup, and basket item operations.
- `NeedImageService` - generates need image and supports need-related business rules.
- `NeedTextService` - generates need text fields and supports need-related business rules.

#### Persistence Layer

The Persistence layer acts as the intermediary between the business logic and the underlying data storage, ensuring data is accurately saved and retrieved. It currently includes classes such as `NeedDAO` and `NeedFileDAO`, which provide interfaces and file-based implementations for persisting Need objects. These classes communicate upward with the API layer and downward with the Data tier (JSON files), supporting reliable and consistent data storage for core application entities. As the architecture evolves, this layer can be extended to support additional types of storage or enhanced data management features.

> ![Persistence Layer](persistence-layer.png)
> ![Persistence UML](persistence-uml.png)

For Sprint 2, the Persistence layer includes:

- `NeedDAO` and `NeedFileDAO` - define and implement file-based storage for needs.
- `UserDAO` and `UserFileDAO` - define and implement file-based storage for users.
- `CheckoutBasketDAO` and `CheckoutBasketFileDAO` - define and implement file-based storage for checkout baskets.
- `Snowflake` - generates unique IDs for stored objects.

For Sprint 3, the Persistence layer includes:

- `NeedDAO` and `NeedFileDAO` - define and implement file-based storage for needs.
- `UserDAO` and `UserFileDAO` - define and implement file-based storage for users.
- `CheckoutBasketDAO` and `CheckoutBasketFileDAO` - define and implement file-based storage for checkout baskets.
- `Snowflake` - generates unique IDs for stored objects.
- `NeedImageDAO` and `NeedImageFileDAO` - define and implement file-based storage for need images.
- `SecretsDAO` and `SecretsFileDAO` - define and implement file-based storage for TOTP keys.

### Data Tier

> _**[Sprint 1, 4]** Provide a summary of this tier of your architecture. This
> section will follow the same instructions that are given for the Presentation
> Tier above._

The Data tier includes the JSON files used by the backend to save application data between runs. For Sprint 2, this includes `need_data.json` for cupboard needs, `user_data.json` for users, and `checkout_basket_data.json` for user baskets.

## Sequence Diagram for Adding a Need

> ![AddSequenceDiagram](sequence_diagram_add.png)

## Sequence Diagram for Updating a Need

> ![UpdateSequenceDiagram](sequence_diagram_update.png)

The above mentioned sequence diagrams represent our success and fail cases. It shows the flow of our application at every level all the way from the user clicking on 'Add Need' to the backend json storage and every other underlying function in the backend.

## OO Design Principles

Our design leverages several core Object-Oriented and Usability principles to maintain a clean, extensible, and user-friendly architecture across all tiers. Based on **Sprint 3 feedback**, which recommended that we provide more emphasis on human-computer interaction (HCI) and demonstrate principles spanning both our Angular frontend and Spring Boot backend, we have focused our Sprint 4 design improvements on the following four principles:

**1. Error Prevention & Recovery (Usability Principle)**
We designed the application to actively prevent user errors and assist users in recovering gracefully when errors occur across all tiers.

- **Frontend (Presentation Tier):** Angular reactive forms prevent invalid states (e.g., negative cost, empty need names) by disabling the submit button and showing inline red validation text. When encountering backend connection failures, global interceptors catch the error and display user-friendly toast notifications rather than breaking the application.
- **Backend (Application Tier):** Our REST controllers return predictable HTTP status codes (`400 Bad Request`, `404 Not Found`, `409 Conflict`) with clear JSON error messages. The `NeedService` explicitly validates data before allowing the `NeedFileDAO` to persist it.

**2. Learnability (Usability Principle)**
We ensured the system is easy to learn for first-time helpers and administrators.

- **Frontend:** The UI uses consistent navigation bars, standardized table layouts, and common iconography (like a trash can for delete or shopping cart for baskets). Clear prompts guide the admin when auto-generating AI descriptions.
- **Backend:** API endpoints strictly follow RESTful conventions (e.g., `GET /needs`, `POST /needs`, `DELETE /needs/{id}`). This predictable structure reduces the learning curve for any future developers interfacing with our API.

**3. Single Responsibility Principle (OO Principle)**
We ensured that each class and component has only one reason to change, keeping changes isolated.

- **Backend:** The `CheckoutBasketService` is strictly responsible for business rules related to a user's basket, while the `CheckoutBasketFileDAO` is solely responsible for reading and writing basket data to the file system.
- **Frontend:** UI components (like `NeedComponent`) are only responsible for rendering HTML and handling button clicks. All data fetching logic is delegated to Angular Services (like `NeedService.ts`), separating the view from the data access.

**4. Dependency Inversion Principle (OO Principle)**
Our architecture depends on abstractions rather than concrete implementations across the entire stack, enabling flexible and scalable designs.

- **Backend:** In the Business Layer, classes like `NeedService` do not interact directly with `NeedFileDAO` (the class that actually reads/writes files). Instead, it relies on the `NeedDAO` interface. The Spring Framework injects the concrete implementation at runtime.
- **Frontend:** Angular components declare their dependencies on interfaces in their constructors (e.g., `constructor(private needService: NeedService)`). Angular's Dependency Injector provides the singleton instance, making our components completely decoupled and allowing us to easily swap in a mock service for unit testing.

### Sprint 3 Feedback & Improvements

In our previous submission, feedback indicated that our architectural documentation lacked visibility into how the frontend handled errors and how layers communicated. We improved this by implementing comprehensive frontend error state handling (fulfilling the Error Prevention principle), adding the two usability principles above, and integrating our AI autofill enhancements directly into the component workflows with user-friendly loading indicators.

## Static Code Analysis/Future Design Improvements

> ![SonarQubeOverview](sonarqube_overview.png)

The SonarQube report shows that while the uFund application is fully functional, it has built up a fair amount of technical debt that will make it harder to maintain over time. The backend is currently slowed down by inefficient logging and overly complex code structures, while the frontend is flagged with "Blocker" issues because it’s using an outdated Angular module pattern. Essentially, the app works well now, but we need to clean up these architectural gaps to make sure the code stays easy to work on and compatible with future updates.

> ![SonarQubeIssueRandom](sonarqube_issue_random.png)

The security issues flagged was regarding the random number generation which is not really an issue.

What Needs Improvement?
Switch to Standalone Angular Components We should move away from the old NgModule setup to standalone components. This clears all current "Blocker" flags and aligns the UI with modern Angular standards, making the frontend faster and cleaner. However, this project required this angular version to be used.

Fix Logging and Resource Use Refactoring our DAO classes to use smarter logging (parameterized strings) will stop the app from wasting CPU and memory on logs that aren't even being displayed.

Simplify Complex Code with Design Patterns Using the Builder Pattern for models like Need.java will fix issues with massive constructors. This makes the code much easier to read and less prone to bugs when adding new features.

Clean Up Error Handling and Naming We need to stop using generic "catch-all" exceptions and stick to a consistent naming style. This makes the code more predictable and helps us find the root cause of bugs much faster.

> _**[Sprint 4]** Discuss **future** refactoring and other design improvements your team would explore if the team had additional time._

## Testing

### Acceptance Testing

#### User Stories & Acceptance Testing Results

---

During the current sprint, we executed our acceptance testing plan against the completed user stories.

- **Passed:** 16 user stories have passed all their acceptance criteria tests, including core functionality like user login, adding needs to the cupboard, and adding items to the checkout basket.

- **Failing:** 2 user stories had some acceptance criteria tests failing. One was because there's no overflow message and one is because of non matching search. We have fixed this.

Our backend is thoroughly validated with a comprehensive suite of unit tests, as demonstrated by our achievement of over 90% code coverage. These tests target all critical business logic, controller endpoints, and data access operations, ensuring robust verification of core functionality and edge cases. Maintaining this level of test coverage not only increases our confidence in code correctness and stability, but also makes future enhancements and refactoring safer and more manageable for the development team.

![JaCoCo Code Coverage](code-coverage.png)

## Ongoing Rationale

> 2026-02-11: Sprint 1 - Decided UFund Type (Community Garden)
> **Justification:** We chose a Community Garden because it provides a clear separation of user roles (garden admins vs. community helpers) and allows for easily understandable physical items to fund.

> **Justification:** We chose a Community Garden because it provides a clear separation of user roles (garden admins vs. community helpers) and allows for easily understandable physical items to fund.

> 2026-02-15: Sprint 1 - Finished and recorded Sprint 1 demo
> **Justification:** Ensuring we had a working backend integrated with a basic frontend early allowed us to meet the MVP requirements and identify connection issues quickly.

> **Justification:** Ensuring we had a working backend integrated with a basic frontend early allowed us to meet the MVP requirements and identify connection issues quickly.

> 2026-02-17: Sprint 1 - Submitted Sprint 1 deliverables
> **Justification:** Finalized documentation and code to ensure all grading criteria were met on time.

> **Justification:** Finalized documentation and code to ensure all grading criteria were met on time.

> 2026-02-25: Sprint 1 - Wrote unit tests for existing classes
> **Justification:** Adding tests early established a baseline of code quality and helps prevent bugs as we add more complex features.

> **Justification:** Adding tests early established a baseline of code quality and helps prevent bugs as we add more complex features.

> 2026-03-05: Sprint 2 - Focused on backend implementation for Sprint 2
> **Justification:** We prioritized the backend for the checkout basket and user authentication so the frontend developers would have stable APIs to connect to later in the sprint.
> **Justification:** We prioritized the backend for the checkout basket and user authentication so the frontend developers would have stable APIs to connect to later in the sprint.

> 2026-03-31: Sprint 3 - Decided on AI image and text auto generation enhancements using pollinations.ai  
> **Justification:** Integrating pollinations.ai enables automation of image and text content, which streamlines user experience and reduces manual content creation effort.

> 2026-03-31: Sprint 3 - Two-Factor Authentication using QR code  
> **Justification:** Implemented QR-code-based setup for 2FA to improve both the security and user-friendliness of the authentication process.

> 2026-04-15: Sprint 4 - Final Presentation
> **Justification:** Decided what we want our design doc to look like as well as how we want to present this to Mr. Tropist and his consultants.
