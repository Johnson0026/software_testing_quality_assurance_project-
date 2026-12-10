# WordPress Playground – CMS Testing Automation (STQA Project)

A complete Software Testing and Quality Assurance (STQA) automation suite targeting **WordPress Playground** (`https://playground.wordpress.net/`), covering UI functional automation (Selenium WebDriver + Java + TestNG + POM), cross-framework E2E testing (Cypress), performance/load testing (Apache JMeter), HTML reporting (Extent Reports), failure screenshot capture & Log4j2 logging, Defect Reporting, Requirement Traceability Matrix (RTM), and CI/CD pipeline configuration (Jenkins).

---

## Project Structure

```text
software testing and QA/
├── selenium-framework/               # Deliverable 1, 4, 5: Maven + Selenium POM + TestNG + Extent + Log4j2
│   ├── pom.xml
│   ├── testng.xml
│   └── src/
│       ├── main/java/com/stqa/wordpress/
│       │   ├── config/               # ConfigReader.java, DriverManager.java
│       │   ├── pages/                # BasePage, PlaygroundShellPage, DashboardPage, PostsPage, PostEditorPage, CategoriesPage, GeneralSettingsPage
│       │   └── utils/                # WaitUtils, ScreenshotUtils, ExtentReportManager
│       ├── main/resources/           # config.properties, log4j2.xml
│       └── test/java/com/stqa/wordpress/
│           ├── base/BaseTest.java
│           ├── listeners/TestListener.java
│           └── tests/                # TC01..TC06 TestNG classes
├── cypress-automation/               # Deliverable 2: Cypress JavaScript E2E Suite
│   ├── package.json
│   ├── cypress.config.js
│   └── cypress/
│       ├── e2e/wordpress_playground_e2e.cy.js
│       ├── screenshots/
│       └── support/                  # commands.js, e2e.js
├── jmeter-tests/                     # Deliverable 3: JMeter Load, Stress, and Spike Plans
│   ├── plans/                        # 01_normal_load_test.jmx, 02_stress_test.jmx, 03_spike_test.jmx
│   ├── results/                      # .jtl result files & HTML dashboards
│   └── run-jmeter-tests.sh
├── reports/extent-reports/           # Deliverable 4: Extent HTML Report
├── screenshots/                      # Deliverable 5: Evidence & Failure Screenshots
├── logs/                             # Deliverable 5: Log4j2 Execution Logs
├── defect-reports/                   # Deliverable 6: DEFECT_REPORT.md
├── rtm/                              # Deliverable 7: REQUIREMENT_TRACEABILITY_MATRIX.md
├── jenkins/                          # Deliverable 8: Jenkinsfile & Pipeline Guide
└── docs/                             # STQA_PROJECT_DOCUMENTATION.md & STQA_VIVA_PREPARATION.md
```

---

## Technologies Used
- **Java 17+ & Apache Maven 3.10.1**
- **Selenium WebDriver 4.27.0** (with Selenium Manager) & **TestNG 7.10.2**
- **Extent Reports 5.1.2** & **Apache Log4j 2.24.1**
- **Cypress 14.5.4** (JavaScript / Node.js v22.18.0)
- **Apache JMeter 5.6.3** & **`@wp-playground/cli`** (isolated local HTTP target)
- **Jenkins Declarative Pipeline**

---

## Prerequisites
1. **JDK 17+** (`java -version`) and **Apache Maven** (`mvn -version`)
2. **Google Chrome** installed
3. **Node.js 22+** and **npm** (`node -v`, `npm -v`)
4. **Apache JMeter 5.6+** (`jmeter --version`, e.g. `brew install jmeter`)
5. *(Optional for live CI execution)* **Jenkins** with Maven, NodeJS, JUnit, and HTML Publisher plugins

---

## Installation & Execution Commands

### 1. Run Selenium POM Suite (6 Test Cases)
```bash
cd "selenium-framework"
mvn clean test
```
- Run with visible browser (non-headless) for live viva demonstration:
```bash
mvn test -Dheadless=false
```
- View generated Extent Report:
```bash
open "../reports/extent-reports/WordPress_Playground_ExtentReport.html"
```
- View execution logs and screenshots:
  - Logs: `logs/test-execution.log`
  - Evidence screenshots: `screenshots/evidence/`
  - Failure screenshots: `screenshots/failures/`

### 2. Run Cypress E2E Test
```bash
cd "cypress-automation"
npm install
npx cypress run
```
- Interactive Test Runner (for live viva demo):
```bash
npx cypress open
```

### 3. Run JMeter Load, Stress, and Spike Scenarios
Run the single-command runner (it automatically starts an isolated local `@wp-playground/cli` server on `http://127.0.0.1:9400` if one is not already running, waits for HTTP 200 readiness, runs all 3 scenarios, and cleans up):
```bash
cd "jmeter-tests"
bash run-jmeter-tests.sh
```
- View generated JMeter HTML Dashboards:
  - Normal Load: `jmeter-tests/results/html-reports/normal_load/index.html`
  - Stress Test: `jmeter-tests/results/html-reports/stress_test/index.html`
  - Spike Test: `jmeter-tests/results/html-reports/spike_test/index.html`

### 4. Jenkins CI/CD Pipeline
- Pipeline definition: [jenkins/Jenkinsfile](file:///Users/johnson/Downloads/software%20testing%20and%20QA/jenkins/Jenkinsfile)
- Configure a Jenkins Pipeline job pointing **Script Path** to `jenkins/Jenkinsfile`. See [jenkins/JENKINS_PIPELINE_GUIDE.md](file:///Users/johnson/Downloads/software%20testing%20and%20QA/jenkins/JENKINS_PIPELINE_GUIDE.md) for setup and demo instructions.
