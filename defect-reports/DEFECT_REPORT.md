# Defect Report & Sandbox Limitations
**Project:** WordPress Playground – CMS Testing Automation  
**Application Under Test (AUT):** `https://playground.wordpress.net/` (WordPress 7.1.5, PHP 8.3, Twenty Twenty-Five 1.5)  
**Test Environment:** macOS 15.6.1 (ARM64), Google Chrome 159 (Headless), Selenium 4.27.0, Cypress 14.5.4, Apache JMeter 5.6.3  

---

## Part A: Observed Defects

> [!NOTE]
> In accordance with strict QA reporting standards, only genuine defects directly observed during browser inspection and test execution are logged below. No artificial defects were fabricated.

### DEF-001: Dashboard "WordPress Events and News" Widget Blocked by CORS Policy
| Field | Details |
| :--- | :--- |
| **Defect ID** | `DEF-001` |
| **Defect Title** | Dashboard RSS news widget fails due to CORS policy errors in browser console |
| **Module Affected** | `wp-admin` Dashboard (`WordPress Events and News` widget) |
| **Steps to Reproduce** | 1. Open `https://playground.wordpress.net/?url=/wp-admin/`.<br>2. Wait for WordPress Playground WASM boot to complete.<br>3. Open browser Developer Tools -> Console. |
| **Expected Result** | Dashboard news feeds (`wordpress.org/news/feed/` and `planet.wordpress.org/feed/`) should load cleanly without console network errors, or be gracefully disabled in the WASM sandbox. |
| **Actual Result** | Browser console logs CORS errors: `Access to fetch at 'https://wordpress.org/news/feed/'` and `'https://planet.wordpress.org/feed/'` from origin `'https://playground.wordpress.net/'` blocked by CORS policy. |
| **Severity** | Minor |
| **Priority** | Low |
| **Status** | Open (Observed in Live Sandbox) |
| **Evidence** | Observed in browser console during `wp-admin` inspection (`https://playground.wordpress.net/?url=/wp-admin/`). |

---

### DEF-002: Uncaught Promise `AbortError` and `ResizeObserver` Console Errors on Admin Navigation
| Field | Details |
| :--- | :--- |
| **Defect ID** | `DEF-002` |
| **Defect Title** | Console logs `AbortError: Transition was skipped` and `ResizeObserver loop` errors during admin & editor navigation |
| **Module Affected** | Playground Shell (`remote.html`) & Gutenberg Block Editor (`post-new.php`) |
| **Steps to Reproduce** | 1. Boot `https://playground.wordpress.net/`.<br>2. Navigate to `/wp-admin/` and then open `/wp-admin/post-new.php`.<br>3. Inspect browser Console logs. |
| **Expected Result** | Admin page transitions and Gutenberg editor initialization should complete without uncaught promise rejections or observer loop errors. |
| **Actual Result** | Console logs `"Uncaught (in promise) AbortError: Transition was skipped"` during `wp-admin` navigation and `"ResizeObserver loop completed with undelivered notifications."` on `post-new.php`. |
| **Severity** | Trivial |
| **Priority** | Low |
| **Status** | Open (Observed in Live Sandbox) |
| **Evidence** | Observed in browser console during `wp-admin` and `post-new.php` inspection. |

---

### DEF-003: Automatic `wptexturize` Hyphen-to-En-Dash Conversion Alters Saved Post Title String
| Field | Details |
| :--- | :--- |
| **Defect ID** | `DEF-003` |
| **Defect Title** | Post titles containing `" - "` are rendered with en-dash (`" – "`), breaking exact-string verification |
| **Module Affected** | Posts -> Gutenberg Editor & All Posts Table (`/wp-admin/edit.php`) |
| **Steps to Reproduce** | 1. Open `Hello world!` in `/wp-admin/edit.php`.<br>2. Update title to `Hello world! - Updated via STQA` (ASCII hyphen `-`).<br>3. Save and return to `/wp-admin/edit.php`. |
| **Expected Result** | Either the exact ASCII string is preserved or formatting rules are documented; exact-match title assertions expect `Hello world! - Updated via STQA`. |
| **Actual Result** | WordPress `wptexturize` converts `" - "` to `" – "` (Unicode U+2013 en-dash), displaying `Hello world! – Updated via STQA` in the Posts table. |
| **Severity** | Minor (Core WordPress Behavior / Automation Gotcha) |
| **Priority** | Low |
| **Status** | Closed / Resolved in Test Script (`TC04_EditPostTest` updated to avoid ambiguous hyphenation; documented as expected CMS typography behavior) |
| **Evidence** | Initial `TC04_EditPostTest` failure log (`logs/test-execution.log`) and failure screenshot captured prior to test normalization. |

---

## Part B: WordPress Playground Sandbox Limitations (Not Application Defects)

The following behaviors are **intentional architectural constraints** of WordPress Playground rather than software defects, and directly shaped our test design:

1. **LIM-01 — Absence of Classic `Appearance -> Menus`:** WordPress 7.1.5 activates the **Twenty Twenty-Five (1.5)** block theme, which replaces classic `Appearance -> Menus` with `Appearance -> Editor` (Site Editor). Accordingly, `TC_WP_05` verifies taxonomy/navigation structure via `Posts -> Categories`.
2. **LIM-02 — Locked Site URL Fields (`#siteurl`, `#home`):** Under `Settings -> General`, `WordPress Address (URL)` and `Site Address (URL)` are intentionally disabled and bound to `https://wpsandbox.wordpress.net/scope:<id>`. `TC_WP_06` explicitly asserts this constraint.
3. **LIM-03 — Ephemeral Client-Side State:** WordPress Playground runs PHP 8.3 + SQLite inside WebAssembly in the browser. Reloading or opening a new browser session creates a fresh `scope:<id>` instance, so each automated test boots a clean isolated sandbox.
4. **LIM-04 — Cross-Origin Nested Iframes:** WordPress runs inside `iframe.playground-viewport` (`remote.html`) → `iframe#wp` (`wpsandbox.wordpress.net`) → `iframe[name="editor-canvas"]` (Gutenberg). Selenium handles this via `switchTo().frame(...)`, while Cypress requires `chromeWebSecurity: false` and `--disable-site-isolation-trials`.
5. **LIM-05 — Client-Side Execution vs. Server Load Testing:** Because PHP executes in the browser's WASM runtime on `playground.wordpress.net`, high-volume HTTP load tests cannot target `wpsandbox.wordpress.net` directly; JMeter scenarios were executed against a controlled local `@wp-playground/cli` server (`http://127.0.0.1:9400`).
