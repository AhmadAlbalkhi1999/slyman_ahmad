# Automated Testing Pipeline Report

**Student ID:** 202310784

## 1. Which defect did you find first, and which test exposed it? What was the fix?

The first defect I caught was in `OrderService.checkout()`. The input check used `if (quantity < 0)`, which only blocked negative numbers and allowed orders with `quantity = 0` to pass and charge the payment gateway. This was exposed right away by my unit test `shouldRejectOrderWhenQuantityIsZero`, which expected an `IllegalArgumentException` and verified no interactions with `PaymentGateway`.

- **Fix:** Updated the condition in `OrderService.java` from `if (quantity < 0)` to `if (quantity <= 0)`.

I also caught a second defect in `OrderService.applyDiscount()`, where `if (subtotal >= 100)` gave a 10% discount when the subtotal was exactly 100 instead of strictly above 100. That bug was exposed by `shouldNotApplyDiscountWhenSubtotalIsExactly100` and fixed by changing the condition to `if (subtotal > 100)`.

## 2. Which of the three levels gave you feedback fastest? Which was slowest? Give the times you saw.

- **Fastest:** **Unit tests (`unit-tests`)** — **14s**. They run directly on the JVM using JUnit 5 and Mockito without booting Spring Boot or opening a browser.
- **Middle:** **API tests (`api-tests`)** — **25s**. They have to start the Spring Boot server and make real HTTP calls, though they still avoid launching a browser.
- **Slowest:** **UI tests (`ui-tests`)** — **43s**. They take the longest because the job must install Chromium along with its Linux dependencies, start the backend, launch a real browser instance, and interact with the rendered page.

## 3. Why do the UI tests run last, and what would happen to the pipeline time if you reversed the order?

UI tests run last to fail fast and save pipeline time. Unit tests are the quickest and cheapest check for business logic, API tests validate the HTTP endpoints without a browser, and UI tests are the heaviest layer. Running them in this order guarantees that if core logic or an API contract breaks, the pipeline stops early and skips the slow Chromium setup and UI execution—just like in my deliberate API failure run, where `api-tests` failed and `ui-tests` never started.

If the order were reversed (`ui-tests` -> `api-tests` -> `unit-tests`), every broken commit caused by a minor backend or validation bug would first waste around 43 seconds installing Chromium, booting the app, and running browser tests before failing. That would noticeably increase wasted CI runtime and slow down developer feedback.

## 4. What did you have to change in the tests so they could run on the pipeline and not only on your machine?

To make the suite work reliably in GitHub Actions (`ubuntu-latest`) as well as locally on Windows with Eclipse:

- I kept all Playwright URLs relative (`'/api/orders'` and `'/'`) using `baseURL: 'http://localhost:8080'` in `playwright.config.ts` so nothing depended on local paths.
- I avoided fixed delays (`waitForTimeout`) and relied on Playwright auto-waiting assertions (`toBeVisible()` and `toContainText()`) to handle timing differences on CI runners.
- In `.github/workflows/ci.yml`, I started Spring Boot in the background (`nohup mvn spring-boot:run ... &`) and added a `curl` polling loop to wait until port `8080` was ready before starting Playwright.
- I installed Chromium with `npx playwright install --with-deps chromium` so headless Chromium has all required Linux system libraries in CI.

## 5. One test that was flaky or failed for a reason you did not expect. What caused it?

While writing the negative API test cases (empty `customerId` and `quantity = 0`), checking the 400 error body failed unexpectedly when calling `response.json()`. The reason was that `OrderController` returns the exception message as plain text (`ResponseEntity.badRequest().body(e.getMessage())`) rather than a JSON object. Switching those assertions to `await response.text()` matched the actual API response format and resolved the failure.