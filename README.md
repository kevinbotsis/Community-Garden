# U-Fund: **Community Garden**

> [!NOTE]
> Modify this document to expand any and all sections that are applicable for a better understanding from your users/testers/collaborators (remove this comment and other instructions areas for your FINAL release)

An online U-Fund system built in Java **21** and **\_ _replace with other platform requirements_ \_**

## Team

- Sahil Bachu
- Kevin Botsis
- Kyle G
- Levi Haley
- Orion M

## Documentation

[Docs Index](docs/index.md)

## Prerequisites

- **Java 21** (ensure `JAVA_HOME` is set correctly)
- **Maven** (for the backend API)
- **Node.js** (v18+ recommended, for the Angular frontend)
- **npm** (comes with Node.js)
- **Angular CLI** (install globally with `npm install -g @angular/cli` if not using npx)

## How to run it

1. Clone the repository and go to the root directory.
2. **Backend (API):** From the `ufund-api/` directory, run:
   ```
   mvn clean compile exec:java
   ```
   The API will be available at `http://localhost:8080/`.
3. **Frontend (UI):** In a separate terminal, go to `ufund-ui/angular-ufund-ui/` and run:
   ```
   npm install
   ng serve
   ```
   The Angular app will be available at `http://localhost:4200/`.
4. Open `http://localhost:4200/` in your browser to use the application.

## Known bugs and disclaimers

- **Overflow:** The overflow field on the `Need` model is not displayed or editable in the cupboard UI. The backend supports it, but the frontend does not yet expose it.
- **Session Key Logout:** When the server is restarted, the session key on the client from the previous session remains as-is. You will not be able to make modifications, and will also not get any errors. This is being worked on.

## How to test it

The Maven build script provides hooks for run unit tests and generate code coverage reports in HTML.

> **Important:** You must open your terminal and navigate to the `ufund-api` directory before running any of the following Maven test commands.
>
> ```bash
> cd ufund-api
> ```

To run tests on all layers together do this:

1. Execute `mvn clean test jacoco:report`
2. Open in your browser the file at `PROJECT_API_HOME/target/site/jacoco/index.html`

To run tests on a single layer do this:

1. Execute `mvn clean test-compile surefire:test@layer jacoco:report@layer` where `layer` is one of `api`, `business`, `persistence`
2. Open in your browser the file at `PROJECT_API_HOME/target/site/jacoco/{api, business, persistence}/index.html`

To run tests on all the layers in isolation do this:

1. Execute `mvn exec:exec@tests-and-coverage`
2. To view the API layer tests open in your browser the file at `PROJECT_API_HOME/target/site/jacoco/api/index.html`
3. To view the Business layer tests open in your browser the file at `PROJECT_API_HOME/target/site/jacoco/business/index.html`
4. To view the Persistence layer tests open in your browser the file at `PROJECT_API_HOME/target/site/jacoco/persistence/index.html`

\*(Consider using `mvn clean verify` to attest you have reached the target threshold for coverage)

## How to generate the Design documentation PDF

1. Access the `PROJECT_DOCS_HOME/` directory
2. Execute `mvn exec:exec@docs`
3. The generated PDF will be in `PROJECT_DOCS_HOME/` directory

## How to setup/run/test program

1. Tester, first obtain the Acceptance Test plan
2. IP address of target machine running the app
3. Execute **\_\_\_\_**
4. ...
5. ...

## License

MIT License

See LICENSE for details.
