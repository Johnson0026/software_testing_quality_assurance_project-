# WordPress Playground – CMS Testing Automation
**Course:** Software Testing and Quality Assurance (STQA)  
**Project Title:** WordPress Playground – CMS Testing Automation  
**Application Under Test (AUT):** `https://playground.wordpress.net/`  

---

## 1. Project Abstract
This project presents an end-to-end Software Testing and Quality Assurance (STQA) automation solution for **WordPress Playground**, a browser-based Content Management System (CMS) sandbox running WordPress 7.1.5 and PHP 8.3 inside WebAssembly (WASM). From an administrator's perspective, we designed and executed a multi-layered testing suite comprising: (1) a Java-based **Selenium WebDriver** framework built on the **Page Object Model (POM)** with **TestNG**, explicit waits, **Log4j2** logging, automatic failure/evidence screenshots, and **Extent Reports**; (2) a cross-framework **Cypress** JavaScript End-to-End (E2E) test; (3) three **Apache JMeter** performance test plans (Normal Load, Stress, and Spike) executed against an isolated local WordPress Playground HTTP instance (`@wp-playground/cli`); (4) a factual **Defect Report** and **Requirement Traceability Matrix (RTM)**; and (5) a declarative **Jenkins** CI/CD pipeline (`Jenkinsfile`). All automated functional and performance suites achieved 100% pass rates on their final runs.

---

## 2. Problem Statement
Modern web-based Content Management Systems rely on complex dynamic DOM structures, nested iframes (such as the Gutenberg block editor), and asynchronous state updates. Manual regression testing of every CMS administration workflow—launching, dashboard navigation, post publishing, editing, taxonomy management, and site configuration—is slow, repetitive, and error-prone. Furthermore, WordPress Playground executes PHP and SQLite client-side in WebAssembly across cross-origin nested iframes (`remote.html` → `wpsandbox.wordpress.net` → `editor-canvas`), creating unique automation and performance-testing challenges that require a structured, maintainable, and CI-ready test automation architecture.

---

## 3. Project Objectives
1. Inspect and document the real architectural capabilities and sandbox constraints of WordPress Playground.
2. Build a modular, maintainable **Selenium WebDriver + TestNG** automation framework using the **Page Object Model (POM)** and automate **6 critical admin scenarios**.
3. Implement **1 complementary Cypress E2E scenario** in JavaScript to validate cross-framework E2E capability.
4. Design and execute **3 JMeter performance scenarios** (Normal Load, Stress, and Spike) against an isolated local WordPress Playground server without overloading the public sandbox.
5. Integrate **Extent Reports**, **automatic failure/evidence screenshots**, and **Log4j2 logging** for complete execution observability.
6. Produce an evidence-backed **Defect Report**, a **Requirement Traceability Matrix (RTM)**, and a **Jenkinsfile** CI/CD pipeline.

---

## 4. Scope of Testing
- **In Scope:**
  - Playground WASM boot synchronization and outer tools dock verification.
  - Auto-authenticated `wp-admin` Dashboard navigation and sidebar menu validation.
  - Post creation, publishing, and editing inside the Gutenberg Block Editor (`editor-canvas` iframe).
  - Post Category creation and table verification (`Posts -> Categories`).
  - General Settings verification (`Site Title`, `Tagline`, and sandbox-locked URL fields).
  - Dashboard Quick Draft E2E workflow in Cypress.
  - HTTP performance, throughput, latency, and error-rate testing via JMeter against an isolated local `@wp-playground/cli` server (`http://127.0.0.1:9400`).
- **Out of Scope / Restricted by Sandbox:**
  - Classic `Appearance -> Menus` (absent in the Twenty Twenty-Five block theme).
  - Modifying `WordPress Address (URL)` and `Site Address (URL)` (disabled by Playground).
  - High-volume load testing against the public `https://playground.wordpress.net/` CDN.

---

## 5. Application Overview
**WordPress Playground** (`https://playground.wordpress.net/`) is an in-browser WordPress sandbox powered by WebAssembly (PHP 8.3) and SQLite. Key observed characteristics:
- **3-Level Nested Iframe Architecture:**
  1. Top-level shell (`https://playground.wordpress.net/`) with bottom tools dock (`nav[aria-label="Playground tools"]`).
  2. Wrapper iframe (`iframe.playground-viewport` → `remote.html`).
  3. Scoped WordPress site iframe (`iframe#wp` → `https://wpsandbox.wordpress.net/scope:<id>/...`).
  4. Inside Gutenberg (`post-new.php` / `post.php`), a 3rd nested iframe (`iframe[name="editor-canvas"]`) hosts the editable title and block content.
- **Auto-Login:** Sessions automatically authenticate as `admin` (`Howdy, admin`), requiring no manual login form submission.
- **Ephemeral State:** Each fresh browser session boots a clean, isolated sandbox scope.

---

## 6. Software and Hardware Requirements
### Hardware Requirements (Test Machine Used)
- **Processor:** Apple Silicon (ARM64)
- **RAM:** 8 GB+ recommended (tested with ~8.6 GB available)
- **Disk Space:** 5 GB+ free space for Maven dependencies, Cypress binary, JMeter, and logs/reports

### Software Requirements
- **OS:** macOS 15.6.1 (compatible with Windows/Linux)
- **JDK:** Java 17+ (`OpenJDK 17.0.13` / `27.0.1.1`)
- **Build Tool:** Apache Maven `3.10.1`
- **Browser:** Google Chrome `159.0.8154.59`
- **Node.js & npm:** Node `v22.18.0`, npm `10.9.3`
- **Performance Tool:** Apache JMeter `5.6.3`
- **CI/CD (Configured):** Jenkins Declarative Pipeline

---

## 7. Testing Tools and Technologies
| Tool / Library | Version | Purpose in Project |
| :--- | :--- | :--- |
| **Selenium WebDriver** | `4.27.0` | Cross-browser UI automation and nested iframe handling |
| **TestNG** | `7.10.2` | Test organization, `@BeforeMethod`/`@AfterMethod`, assertions, `ITestListener` |
| **Apache Maven** | `3.10.1` | Dependency management (`pom.xml`) and build/test lifecycle (`mvn test`) |
| **Extent Reports** | `5.1.2` | Rich interactive HTML test execution reporting with embedded screenshots |
| **Apache Log4j 2** | `2.24.1` | Structured console and rolling file logging (`logs/test-execution.log`) |
| **Cypress** | `14.5.4` | Fast JavaScript E2E testing with automatic retries and time-travel debugging |
| **Apache JMeter** | `5.6.3` | Non-functional load, stress, and spike performance testing + HTML dashboards |
| **`@wp-playground/cli`** | `3.1.68` | Isolated local WordPress HTTP server (`127.0.0.1:9400`) for safe JMeter testing |
| **Jenkins** | Declarative | CI/CD pipeline (`jenkins/Jenkinsfile`) for automated execution & artifact archiving |

---

## 8. Test Strategy
1. **Page Object Model (POM) Separation:** All locators and UI interactions live in `com.stqa.wordpress.pages.*`, keeping test classes (`com.stqa.wordpress.tests.*`) clean and readable.
2. **Pure Explicit Wait Policy:** Implicit wait is set to `0` (`Duration.ZERO`); all synchronization uses `WebDriverWait` (`WaitUtils.java`) to wait for WASM boot, iframe availability, visibility, and clickability.
3. **Session Isolation:** Each `@Test` method launches a fresh WebDriver session (`@BeforeMethod` / `@AfterMethod`), guaranteeing an independent Playground scope with zero cross-test pollution.
4. **Observability:** `TestListener.java` hooks into TestNG events to record Log4j2 logs, capture failure screenshots on `onTestFailure`, and generate `WordPress_Playground_ExtentReport.html`.
5. **Responsible Performance Testing:** Heavy JMeter traffic targets a controlled local `@wp-playground/cli` server rather than the shared public sandbox.

---

## 9. Functional Test Cases (Selenium POM)

| Test Case ID | Test Class | Objective | Preconditions | Test Steps Summary | Expected Result | Actual Result | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **TC_WP_01** | `TC01_PlaygroundLaunchTest` | Verify Playground launches and boots WASM sandbox | Internet access, Chrome | Open `playground.wordpress.net`, wait for dock URL enabled, check `iframe#wp` src, admin bar, and title. | Dock visible, `wpsandbox.wordpress.net/scope:*` active, `Howdy, admin` shown. | All assertions passed; evidence saved (`TC_WP_01_Playground_Launch_*.png`). | **PASS** |
| **TC_WP_02** | `TC02_AdminNavigationTest` | Verify navigation to `wp-admin` Dashboard | Playground booted | Click `#wp-admin-bar-site-name > a`, verify dock URL `/wp-admin/`, heading `Dashboard`, and `#adminmenu`. | Dashboard loads with Posts, Media, Pages, Appearance, Settings menus. | Dashboard heading & all 5 core menus verified (`TC_WP_02_Admin_Dashboard_*.png`). | **PASS** |
| **TC_WP_03** | `TC03_CreatePostTest` | Create and publish a new post in Gutenberg | Booted into `?url=/wp-admin/` | Open Posts → Add Post, dismiss Welcome modal, enter title & body in `editor-canvas`, publish, verify in All Posts. | `"is now live."` shown and post listed in `/wp-admin/edit.php`. | Post published & listed in `#the-list` (`TC_WP_03_*.png`). | **PASS** |
| **TC_WP_04** | `TC04_EditPostTest` | Edit existing post `Hello world!` and verify update | Booted into `?url=/wp-admin/` | Open All Posts, click `Hello world!`, update title & body, click Update, verify snackbar and All Posts table. | `"Post updated."` snackbar shown and updated title persisted. | Updated title `Hello world! Updated via STQA` verified (`TC_WP_04_*.png`). | **PASS** |
| **TC_WP_05** | `TC05_ManageCategoriesTest` | Create and verify a new post category | Booted into `?url=/wp-admin/` | Open Posts → Categories, verify `Uncategorized`, submit `STQA Automation` (`stqa-automation`), verify table row. | New category appears in `#the-list` with slug `stqa-automation`. | Category created and verified (`TC_WP_05_*.png`). | **PASS** |
| **TC_WP_06** | `TC06_GeneralSettingsTest` | Verify General Settings and sandbox URL locks | Booted into `?url=/wp-admin/` | Open Settings → General, verify `#siteurl`/`#home` disabled, update Site Title & Tagline, click Save Changes. | `"Settings saved."` displayed, new title persists in form & admin bar. | Sandbox locks & updated title `STQA CMS Demo Site` verified (`TC_WP_06_*.png`). | **PASS** |

---

## 10. Selenium POM Architecture
- **`com.stqa.wordpress.config`**:
  - `ConfigReader`: Reads `config.properties` and supports `-Dheadless=false` / `-Dbrowser=...` overrides.
  - `DriverManager`: `ThreadLocal<WebDriver>` factory configuring Chrome/Firefox with zero implicit wait.
- **`com.stqa.wordpress.utils`**:
  - `WaitUtils`: Centralized `WebDriverWait` helpers (`waitForVisible`, `waitForClickable`, `waitForFrameAndSwitch`, `waitForDocumentReady`).
  - `ScreenshotUtils`: Saves timestamped `.png` files to `screenshots/evidence/` and `screenshots/failures/`.
  - `ExtentReportManager`: Configures `ExtentSparkReporter` at `reports/extent-reports/WordPress_Playground_ExtentReport.html`.
- **`com.stqa.wordpress.pages`**:
  - `BasePage` → `PlaygroundShellPage`, `DashboardPage`, `PostsPage`, `PostEditorPage`, `CategoriesPage`, `GeneralSettingsPage`.
- **`com.stqa.wordpress.listeners` & `tests`**:
  - `TestListener` (`ITestListener`) + `BaseTest` + `TC01`–`TC06`.

---

## 11. Cypress Test Scenario (Deliverable 2)
- **Spec File:** `cypress-automation/cypress/e2e/wordpress_playground_e2e.cy.js` (`TC_CY_01`)
- **Workflow Automated:** Boots `/?url=/wp-admin/`, verifies Dashboard & `admin` session inside nested `iframe#wp`, creates a **Quick Draft** post via `#quick-press`, verifies it under `.drafts`, navigates via the outer dock URL bar to `/wp-admin/edit.php`, and asserts the draft appears in `#the-list`.
- **Technical Adaptation:** `cypress.config.js` configures `chromeWebSecurity: false`, `modifyObstructiveCode: false`, and Chromium flags `--disable-site-isolation-trials` and `--disable-web-security` to allow `cy.getWpBody()` to traverse `iframe.playground-viewport` → `iframe#wp`.
- **Why Cypress Alongside Selenium?**
  - Selenium excels at enterprise Java/TestNG ecosystems, multi-browser grid execution, and native cross-origin `switchTo().frame()`.
  - Cypress runs directly inside the browser event loop with automatic retryability, fast developer feedback, and built-in DOM snapshotting—making it ideal for modern JS-heavy E2E checks.

---

## 12. JMeter Test Scenarios (Deliverable 3)
All 3 plans were executed against an isolated local WordPress Playground HTTP server (`http://127.0.0.1:9400` running PHP 8.3 with 6 workers via `@wp-playground/cli`), hitting 3 endpoints per iteration with HTTP `200` and body content `ResponseAssertion`s:
1. `GET /` (WordPress Homepage — asserts `WordPress`)
2. `GET /index.php?rest_route=/wp/v2/posts` (REST API Posts JSON — asserts `rendered`)
3. `GET /wp-login.php` (Login Page — asserts `wp-submit`)

| Scenario | Plan File | Virtual Users | Ramp-Up | Duration | Think Time |
| :--- | :--- | :---: | :---: | :---: | :---: |
| **Normal Load** | `01_normal_load_test.jmx` | 10 | 10 s | 30 s | 300–600 ms random |
| **Stress Test** | `02_stress_test.jmx` | 50 | 15 s | 45 s | 100 ms constant |
| **Spike Test** | `03_spike_test.jmx` | 60 | 2 s | 30 s | None (0 ms) |

> [!IMPORTANT]
> **Simulated vs. Production Measurements:** These metrics reflect a single-machine local WASM/Node server (`6` workers) and demonstrate relative saturation behavior. Production WordPress servers behind PHP-FPM, NGINX, and MySQL/Redis caching will exhibit different absolute throughput ceilings.

---

## 13. Test Execution Results

### A. Selenium POM Suite (`mvn clean test`)
- **Total Tests:** 6 | **Passed:** 6 | **Failed:** 0 | **Skipped:** 0 | **Elapsed:** `01:58 min`
- **Extent Report:** [WordPress_Playground_ExtentReport.html](file:///Users/johnson/Downloads/software%20testing%20and%20QA/reports/extent-reports/WordPress_Playground_ExtentReport.html)

### B. Cypress E2E Suite (`npx cypress run --browser chrome`)
- **Total Specs:** 1 (`TC_CY_01`) | **Passing:** 1 | **Failing:** 0 | **Duration:** `1 min 6 sec` (`66570 ms`)
- **Screenshot:** [TC_CY_01_Quick_Draft_Verified.png](file:///Users/johnson/Downloads/software%20testing%20and%20QA/cypress-automation/cypress/screenshots/wordpress_playground_e2e.cy.js/TC_CY_01_Quick_Draft_Verified.png)

### C. JMeter Performance Results (`bash run-jmeter-tests.sh`)
| Scenario | Samples | Elapsed | Throughput | Avg Latency | Min | Max | Error % |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Normal Load** | 196 | 31 s | `6.3 /s` | `863 ms` | `465 ms` | `1560 ms` | `0.00%` |
| **Stress Test** | 392 | 48 s | `8.1 /s` | `5027 ms` | `526 ms` | `23431 ms` | `0.00%` |
| **Spike Test** | 264 | 31 s | `8.5 /s` | `6780 ms` | `612 ms` | `20362 ms` | `0.00%` |

**Performance Observations:**
- Under **Normal Load** (10 users), the server remained responsive (`863 ms` average, `1560 ms` max, `0%` errors).
- Under **Stress** (50 users), throughput plateaued near `8.1 req/s` while average response time degraded **5.8x** (`5027 ms`, max `23.4 s`) due to worker-pool saturation across the 6 PHP-WASM workers.
- Under **Spike** (60 users in 2 s), average response time jumped **7.9x** (`6780 ms`) immediately as requests queued behind the 6 workers, yet the server recovered with `0.00%` HTTP/assertion errors.

---

## 14. Screenshots and Evidence
- **Selenium Evidence Screenshots (`screenshots/evidence/`):**
  - `TC_WP_01_Playground_Launch_20261207_224453.png`
  - `TC_WP_02_Admin_Dashboard_20261207_224509.png`
  - `TC_WP_03_Post_Published_20261207_224527.png`
  - `TC_WP_03_All_Posts_Verified_20261207_224528.png`
  - `TC_WP_04_Edit_Post_Verified_20261207_224552.png`
  - `TC_WP_05_Categories_Verified_20261207_224617.png`
  - `TC_WP_06_General_Settings_Verified_20261207_224634.png`
- **Failure Screenshot Verification:** During initial `TC04_EditPostTest` execution (before handling `wptexturize`), `TestListener.onTestFailure` automatically captured `testEditExistingPost_FAIL_20261207_224315.png` in `screenshots/failures/` and attached it to the Extent Report.
- **Logs:** [test-execution.log](file:///Users/johnson/Downloads/software%20testing%20and%20QA/logs/test-execution.log)

---

## 15. Defect Report
See [DEFECT_REPORT.md](file:///Users/johnson/Downloads/software%20testing%20and%20QA/defect-reports/DEFECT_REPORT.md) for full details on `DEF-001` (Dashboard CORS errors), `DEF-002` (`AbortError` & `ResizeObserver` console errors), `DEF-003` (`wptexturize` hyphen-to-en-dash conversion), and documented sandbox limitations `LIM-01` through `LIM-05`.

---

## 16. Requirement Traceability Matrix
See [REQUIREMENT_TRACEABILITY_MATRIX.md](file:///Users/johnson/Downloads/software%20testing%20and%20QA/rtm/REQUIREMENT_TRACEABILITY_MATRIX.md) mapping `REQ-01` through `REQ-11` across Selenium, Cypress, JMeter, and Jenkins.

---

## 17. Jenkins Pipeline Explanation
See [Jenkinsfile](file:///Users/johnson/Downloads/software%20testing%20and%20QA/jenkins/Jenkinsfile) and [JENKINS_PIPELINE_GUIDE.md](file:///Users/johnson/Downloads/software%20testing%20and%20QA/jenkins/JENKINS_PIPELINE_GUIDE.md). The pipeline defines `Checkout`, `Build & Compile`, `Execute Selenium Tests`, and `Execute Cypress E2E Test` stages, followed by `post` actions publishing Surefire JUnit XML reports, Extent HTML reports, screenshots, and logs.

---

## 18. Testing Limitations
1. Client-side WebAssembly boot time (~10–15 seconds per fresh session) increases total UI suite duration.
2. Ephemeral browser storage resets between independent WebDriver sessions.
3. Classic `Appearance -> Menus` is absent in the Twenty Twenty-Five block theme.
4. Cross-origin iframe isolation requires explicit frame switching in Selenium and Chromium launch flags in Cypress.
5. Local Jenkins server is not installed on the test machine, so the `Jenkinsfile` is verified by structure/syntax and local stage commands rather than a live Jenkins controller build.

---

## 19. Conclusion
All eight mandatory STQA deliverables were implemented, executed, and verified. The Selenium POM suite passed 6/6 tests, the Cypress E2E scenario passed 1/1, and all three JMeter performance plans produced real latency/throughput/error metrics with generated HTML dashboards—demonstrating both functional correctness and performance saturation characteristics of WordPress Playground.

---

## 20. Future Enhancements
1. Add parallel TestNG execution (`parallel="classes" thread-count="3"`) to reduce total Selenium suite runtime.
2. Add Data-Driven Testing (`@DataProvider` + CSV/JSON) for testing multiple post formats and categories.
3. Containerize the Jenkins controller + Selenium Grid (Docker) for one-command local CI execution.
4. Expand Cypress coverage to test Gutenberg block insertion (headings, images, lists) and Site Editor workflows.
