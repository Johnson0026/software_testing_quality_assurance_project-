# Jenkins CI/CD Pipeline Guide (Deliverable 8)

## Pipeline File Location
- Declarative Pipeline: [Jenkinsfile](file:///Users/johnson/Downloads/software%20testing%20and%20QA/jenkins/Jenkinsfile)

## How the Pipeline Works
The Jenkinsfile defines a 4-stage Declarative Pipeline:

1. **Checkout (`checkout scm`)**: Pulls the project source code from Git.
2. **Build & Compile (`mvn clean test-compile`)**: Compiles the Selenium Page Object Model Java classes and validates Maven dependencies inside `selenium-framework/`.
3. **Execute Selenium Tests (`mvn test -Dbrowser=chrome -Dheadless=true`)**: Executes all 6 TestNG scenarios (`testng.xml`) in headless Chrome, generating Log4j2 logs (`logs/test-execution.log`), evidence/failure screenshots (`screenshots/`), Surefire XML reports, and the Extent HTML report (`reports/extent-reports/WordPress_Playground_ExtentReport.html`).
4. **Execute Cypress E2E Test (`npm ci && npx cypress run --browser chrome`)**: Runs the Cypress E2E workflow (`wordpress_playground_e2e.cy.js`) inside `cypress-automation/`.
5. **Post-Execution Actions (`post { always / failure / success }`)**:
   - `junit`: Publishes Surefire TestNG XML test results to Jenkins' Test Result Trend graph.
   - `archiveArtifacts`: Saves Extent Reports, screenshots, logs, and Cypress screenshots as downloadable Jenkins build artifacts.
   - `publishHTML`: Exposes `WordPress_Playground_ExtentReport.html` directly on the Jenkins job sidebar (requires the **HTML Publisher** plugin).

## Environment Status & How to Demonstrate in Viva
- **Local Status:** `jenkins` is not installed on this macOS machine (`which jenkins` returned not found), so the pipeline was **authored and structured** for immediate execution on any Jenkins controller with Maven, JDK 17, Node.js, and Chrome, while all underlying build/test commands (`mvn clean test`, `npx cypress run --browser chrome`) were **executed and verified directly** in the local terminal.
- **How to Demonstrate to Faculty:**
  1. Walk through `jenkins/Jenkinsfile` stage-by-stage, highlighting `tools`, `environment`, `stages`, and `post` blocks.
  2. Explain how `archiveArtifacts` and `publishHTML` attach `WordPress_Playground_ExtentReport.html` and `screenshots/failures/**` on failure.
  3. (Optional live demo if Jenkins is started via Docker/Homebrew): Create a **Pipeline** job in Jenkins → select *Pipeline script from SCM* → set **Script Path** to `jenkins/Jenkinsfile` → click **Build Now**.
