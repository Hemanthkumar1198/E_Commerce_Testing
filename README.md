# QKart Automation

Selenium + TestNG automation suite for the **QKart** e-commerce application.

- **Application URL:** https://crio-qkart-frontend-qa.vercel.app/
- **Domain:** E-Commerce

## Tech / Versions

| Tool             | Version |
|------------------|---------|
| Selenium         | 4.12.0  |
| TestNG           | 7.9.0   |
| WebDriverManager | 5.6.0   |
| Java             | 11+     |
| Maven            | 3.6+    |

## Project structure

```
qkart-automation/
├── pom.xml                         # Maven build + dependencies
├── testng.xml                      # Suite file (parallel browser testing)
├── src/
│   ├── main/
│   │   ├── java/com/qkart/
│   │   │   ├── base/BaseTest.java      # Driver setup, ThreadLocal, waits
│   │   │   └── utils/ConfigReader.java # Reads config.properties
│   │   └── resources/config.properties # URL + test data
│   └── test/java/com/qkart/tests/
│       ├── Class1_UIElementsTest.java      # UI elements present & clickable
│       ├── Class2_ImagesLinksTest.java     # Count images & links
│       ├── Class3_PageValidationTest.java  # Placeholder, title, https
│       ├── Class4_LoginTest.java           # Login flow + Logout check
│       └── Class5_BugAutomationTest.java   # End-to-end + duplicate-item bug
```

## Test scenarios

- **Class 1** – All necessary UI elements (Login, Register buttons, Search box) are present and clickable.
- **Class 2** – Total number of images and total number of links on the home page.
- **Class 3** – Search placeholder = `Search for items/categories`, page title = `QKart`, URL contains `https`.
- **Class 4** – Login with `admin123 / admin123` (implicit wait) and verify the Logout link.
- **Class 5** – Register → Login → add Yonex racquet → validate success toast → add again → validate "item already in cart" bug message → add Roadster shoes with size → validate cart → checkout → verify page → add/verify/delete address.

## How to run

Run the full suite (Chrome + Firefox in parallel):

```bash
mvn clean test
```

Run a specific suite file:

```bash
mvn clean test -DsuiteXmlFile=testng.xml
```

Run a single browser only: comment out the `QKart_Firefox` (or `QKart_Chrome`)
`<test>` block in `testng.xml`.

## Configuration

Edit `src/main/resources/config.properties` to change the URL, default browser,
timeouts, or login/register test data — no code changes needed.

## Parallel browser testing

`testng.xml` uses `parallel="tests" thread-count="2"`. Each `<test>` passes a
different `browser` parameter (`chrome`, `firefox`) into `BaseTest`, and the
driver is stored in a `ThreadLocal<WebDriver>` so parallel threads never share
a session.

## Notes

The DOM locators target the current QKart QA build. If the front end changes,
adjust the selectors in the test classes accordingly.
