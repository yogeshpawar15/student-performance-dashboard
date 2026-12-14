# Verification results

Final run on Linux with the packaged WAR, isolated local MySQL and temporary generated credentials. See verification/runtime.txt for HTTP paths and observed response codes. Expected error responses count as passes. A check count is not a count of distinct features.

| Area | Result | Evidence |
|---|---|---|
| JDK 25.0.5, Maven 3.9.9, release 21 | PASS | Maven clean package, WAR integrity and dependencies in BUILD_VERIFICATION.txt |
| Unit tests | PASS | 4 tests, no failures or skips. Numeric bounds, invalid dates, contacts and BCrypt |
| JavaScript | PASS | 14 scripts passed node --check |
| MySQL 8.0.46 | PASS | Schema, minimum account privileges, demo imports, migration creation and repeat execution |
| Tomcat 10.1.49 | PASS | WAR deployed. Jasper compiled 16 page units including 3 shared JSP fragments through static includes |
| HTTP | PASS | 151 requests with expected status codes and selected response assertions |
| Chromium 156 | PASS | 33 role navigation visits plus mobile sidebar logout for each role |
| Windows deployment | NOT EXECUTED | Setup instructions supplied |
| Exhaustive security, accessibility, scale, failure recovery and multi-browser testing | NOT EXECUTED | See REMAINING_LIMITATIONS.md |

HTTP coverage included role login, rejected credentials and role, account deactivation, password change, missing session, invalid CSRF, cross-role access, foreign term and enrollment, teacher ownership, duplicate identifiers and enrollment, all administrator resources, attendance, invalid dates and marks, zero and updated marks, retained remarks, draft visibility, publication, timetable self-edit, adjacency, conflict, invalid references and concurrent creation. The concurrent pair produced one creation and one conflict. Tests verified academic correction values, repeated decisions, duplicate pending requests and restricted profile review.

Browser checks included date of birth prefill, literal markup displayed as text, timetable saves for both roles, teacher roster and attendance submission, draft creation and edit, marks save and publish, student request submission and mobile logout. Tests failed on uncaught browser errors or HTTP error responses during those visits. This is functional coverage rather than a pixel-level layout review.

## Repeating the tests

Run mvn clean package for unit tests. The optional verification/smoke.py and browser.py scripts write records. Use only an isolated disposable fresh demo installation at localhost:8080 with the standard context. Set PASS in a temporary test process to a randomly generated password used for all three disposable test hashes. This shared test password is for the automated fixture only. Run smoke.py once, then browser.py on the resulting data. Python 3 and Playwright with Chromium are required for browser.py. CHROME can point to a local Chromium executable. Use fresh disposable data for each repeat.

Early Maven attempts failed on network resolution, certificate trust and a runtime-only Java installation. The successful build used a full JDK 25 and a local Maven dependency cache populated from Maven Central. Earlier browser installation attempts were replaced by a local Debian Chromium headless shell. Maven and Tomcat emitted JDK native-access warnings. No release build or final runtime check failed.
