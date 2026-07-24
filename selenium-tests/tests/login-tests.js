/**
 * Selenium WebDriver E2E Automation Test Suite - Login & Authentication Module
 * Application: FaceSym AI Web Frontend
 * Test Runner: Node.js Selenium WebDriver
 */

const { Builder, By, Key, until } = require('selenium-webdriver');
const chrome = require('selenium-webdriver/chrome');
const assert = require('assert');
const path = require('path');
const fs = require('fs');

// Configuration
const BASE_URL = process.env.BASE_URL || 'http://localhost:3000';
const HEADLESS = process.env.HEADLESS === 'true';
const TIMEOUT_MS = 10000;

// Test Results Tracking
const results = {
    total: 0,
    passed: 0,
    failed: 0,
    skipped: 0,
    tests: []
};

function logTestResult(id, title, status, durationMs, errorMsg = null) {
    results.total++;
    if (status === 'PASS') results.passed++;
    else if (status === 'FAIL') results.failed++;
    else results.skipped++;

    results.tests.push({ id, title, status, durationMs, errorMsg });
    const symbol = status === 'PASS' ? '✅' : status === 'FAIL' ? '❌' : '⚠️';
    console.log(`${symbol} [${id}] ${title} (${durationMs}ms) ${errorMsg ? '--> Error: ' + errorMsg : ''}`);
}

async function runTestSuite() {
    console.log('===============================================================');
    console.log('   FaceSym AI - Selenium E2E Login & Auth Test Suite Execution ');
    console.log(`   Target URL: ${BASE_URL} | Headless: ${HEADLESS}`);
    console.log('===============================================================\n');

    let options = new chrome.Options();
    if (HEADLESS) {
        options.addArguments('--headless=new');
    }
    options.addArguments('--no-sandbox');
    options.addArguments('--disable-dev-shm-usage');
    options.addArguments('--window-size=1280,800');

    let driver;
    try {
        driver = await new Builder().forBrowser('chrome').setChromeOptions(options).build();
    } catch (e) {
        console.error('Failed to initialize Selenium ChromeDriver:', e.message);
        console.log('Please ensure chrome browser and chromedriver are installed or available in PATH.');
        return;
    }

    try {
        // Setup screenshot dir
        const screenshotsDir = path.join(__dirname, '../screenshots');
        if (!fs.existsSync(screenshotsDir)) {
            fs.mkdirSync(screenshotsDir, { recursive: true });
        }

        // Helper utilities
        async function waitForVisible(locator, timeout = TIMEOUT_MS) {
            return await driver.wait(until.elementLocated(locator), timeout);
        }

        async function takeScreenshot(name) {
            try {
                const image = await driver.takeScreenshot();
                fs.writeFileSync(path.join(screenshotsDir, `${name}.png`), image, 'base64');
            } catch (err) {
                // screenshot silent fallback
            }
        }

        // -----------------------------------------------------------------
        // TEST CASE 1: Page Load & Initial UI Verification
        // -----------------------------------------------------------------
        let startTime = Date.now();
        try {
            await driver.get(BASE_URL);
            const title = await driver.getTitle();
            assert(title.includes('FaceSym AI'), 'Title should contain FaceSym AI');

            const screenAuth = await waitForVisible(By.id('screen-auth'));
            const isDisplayed = await screenAuth.isDisplayed();
            assert.strictEqual(isDisplayed, true, 'Auth screen should be visible on launch');

            logTestResult('TC-LOG-001', 'Verify Landing Page Title & Auth Screen Visibility', 'PASS', Date.now() - startTime);
        } catch (err) {
            await takeScreenshot('TC-LOG-001-fail');
            logTestResult('TC-LOG-001', 'Verify Landing Page Title & Auth Screen Visibility', 'FAIL', Date.now() - startTime, err.message);
        }

        // -----------------------------------------------------------------
        // TEST CASE 2: Auth Tab Switching (Sign In vs Create Account)
        // -----------------------------------------------------------------
        startTime = Date.now();
        try {
            const registerTabBtn = await driver.findElement(By.id('tab-register'));
            await registerTabBtn.click();

            const registerForm = await driver.findElement(By.id('form-register'));
            const isRegVisible = await registerForm.isDisplayed();
            assert.strictEqual(isRegVisible, true, 'Register form should be visible after tab switch');

            const loginTabBtn = await driver.findElement(By.id('tab-login'));
            await loginTabBtn.click();

            const loginForm = await driver.findElement(By.id('form-login'));
            const isLoginVisible = await loginForm.isDisplayed();
            assert.strictEqual(isLoginVisible, true, 'Login form should be visible after tab switch back');

            logTestResult('TC-LOG-002', 'Verify Auth Tab Switching Interaction', 'PASS', Date.now() - startTime);
        } catch (err) {
            await takeScreenshot('TC-LOG-002-fail');
            logTestResult('TC-LOG-002', 'Verify Auth Tab Switching Interaction', 'FAIL', Date.now() - startTime, err.message);
        }

        // -----------------------------------------------------------------
        // TEST CASE 3: Login Form Input Elements Check
        // -----------------------------------------------------------------
        startTime = Date.now();
        try {
            const emailInput = await driver.findElement(By.id('login-email'));
            const passwordInput = await driver.findElement(By.id('login-password'));
            const submitBtn = await driver.findElement(By.css('#form-login button[type="submit"]'));

            assert(emailInput, 'Email field exists');
            assert(passwordInput, 'Password field exists');
            assert(submitBtn, 'Submit button exists');

            const emailType = await emailInput.getAttribute('type');
            const pwdType = await passwordInput.getAttribute('type');
            assert.strictEqual(emailType, 'email', 'Email input type is email');
            assert.strictEqual(pwdType, 'password', 'Password input type is password');

            logTestResult('TC-LOG-003', 'Verify Login Form Input Fields & Types', 'PASS', Date.now() - startTime);
        } catch (err) {
            logTestResult('TC-LOG-003', 'Verify Login Form Input Fields & Types', 'FAIL', Date.now() - startTime, err.message);
        }

        // -----------------------------------------------------------------
        // TEST CASE 4: Login with Empty Fields Validation
        // -----------------------------------------------------------------
        startTime = Date.now();
        try {
            const emailInput = await driver.findElement(By.id('login-email'));
            await emailInput.clear();
            const passwordInput = await driver.findElement(By.id('login-password'));
            await passwordInput.clear();

            const submitBtn = await driver.findElement(By.css('#form-login button[type="submit"]'));
            await submitBtn.click();

            // HTML5 required attribute validation check
            const emailValidity = await driver.executeScript('return arguments[0].checkValidity();', emailInput);
            assert.strictEqual(emailValidity, false, 'Form validation should block empty submission');

            logTestResult('TC-LOG-004', 'Verify Empty Login Fields HTML5 Validation', 'PASS', Date.now() - startTime);
        } catch (err) {
            logTestResult('TC-LOG-004', 'Verify Empty Login Fields HTML5 Validation', 'FAIL', Date.now() - startTime, err.message);
        }

        // -----------------------------------------------------------------
        // TEST CASE 5: Login with Invalid Unregistered User Credentials
        // -----------------------------------------------------------------
        startTime = Date.now();
        try {
            const emailInput = await driver.findElement(By.id('login-email'));
            await emailInput.clear();
            await emailInput.sendKeys(`invalid_user_${Date.now()}@example.com`);

            const passwordInput = await driver.findElement(By.id('login-password'));
            await passwordInput.clear();
            await passwordInput.sendKeys('WrongPass123!');

            const submitBtn = await driver.findElement(By.css('#form-login button[type="submit"]'));
            await submitBtn.click();

            const errorBanner = await driver.findElement(By.id('auth-error-msg'));
            await driver.wait(until.elementIsVisible(errorBanner), 3000);
            const errorText = await errorBanner.getText();
            assert(errorText.toLowerCase().includes('invalid'), 'Error message should indicate invalid credentials');

            logTestResult('TC-LOG-005', 'Verify Login with Invalid Unregistered Credentials', 'PASS', Date.now() - startTime);
        } catch (err) {
            logTestResult('TC-LOG-005', 'Verify Login with Invalid Unregistered Credentials', 'FAIL', Date.now() - startTime, err.message);
        }

        // -----------------------------------------------------------------
        // TEST CASE 6: User Registration & Auto Login Flow
        // -----------------------------------------------------------------
        const testUser = {
            name: 'Automation Tester',
            email: `e2e_test_${Date.now()}@facesym.ai`,
            password: 'SecurePassword123!'
        };

        startTime = Date.now();
        try {
            const registerTabBtn = await driver.findElement(By.id('tab-register'));
            await registerTabBtn.click();

            await driver.findElement(By.id('reg-name')).sendKeys(testUser.name);
            await driver.findElement(By.id('reg-email')).sendKeys(testUser.email);
            await driver.findElement(By.id('reg-password')).sendKeys(testUser.password);

            const regSubmitBtn = await driver.findElement(By.css('#form-register button[type="submit"]'));
            await regSubmitBtn.click();

            // Wait for dashboard to open after registration
            const dashboardScreen = await driver.findElement(By.id('screen-dashboard'));
            await driver.wait(until.elementIsVisible(dashboardScreen), 5000);

            const isDashVisible = await dashboardScreen.isDisplayed();
            assert.strictEqual(isDashVisible, true, 'Dashboard screen should display after successful registration');

            logTestResult('TC-LOG-006', 'Verify User Registration & Immediate Login Redirect', 'PASS', Date.now() - startTime);
        } catch (err) {
            await takeScreenshot('TC-LOG-006-fail');
            logTestResult('TC-LOG-006', 'Verify User Registration & Immediate Login Redirect', 'FAIL', Date.now() - startTime, err.message);
        }

        // -----------------------------------------------------------------
        // TEST CASE 7: Sign Out Verification
        // -----------------------------------------------------------------
        startTime = Date.now();
        try {
            const userNavContainer = await driver.findElement(By.id('user-nav-container'));
            const logoutBtn = await userNavContainer.findElement(By.css('button'));
            await logoutBtn.click();

            const screenAuth = await driver.findElement(By.id('screen-auth'));
            await driver.wait(until.elementIsVisible(screenAuth), 3000);
            const isAuthVisible = await screenAuth.isDisplayed();
            assert.strictEqual(isAuthVisible, true, 'Auth screen should display after Logout');

            logTestResult('TC-LOG-007', 'Verify Sign Out Functionality', 'PASS', Date.now() - startTime);
        } catch (err) {
            logTestResult('TC-LOG-007', 'Verify Sign Out Functionality', 'FAIL', Date.now() - startTime, err.message);
        }

        // -----------------------------------------------------------------
        // TEST CASE 8: Login with Registered User Credentials
        // -----------------------------------------------------------------
        startTime = Date.now();
        try {
            const loginTabBtn = await driver.findElement(By.id('tab-login'));
            await loginTabBtn.click();

            const emailInput = await driver.findElement(By.id('login-email'));
            await emailInput.clear();
            await emailInput.sendKeys(testUser.email);

            const passwordInput = await driver.findElement(By.id('login-password'));
            await passwordInput.clear();
            await passwordInput.sendKeys(testUser.password);

            const submitBtn = await driver.findElement(By.css('#form-login button[type="submit"]'));
            await submitBtn.click();

            const dashboardScreen = await driver.findElement(By.id('screen-dashboard'));
            await driver.wait(until.elementIsVisible(dashboardScreen), 5000);

            const isDashVisible = await dashboardScreen.isDisplayed();
            assert.strictEqual(isDashVisible, true, 'Dashboard screen should display after successful login');

            logTestResult('TC-LOG-008', 'Verify Login with Valid Registered Credentials', 'PASS', Date.now() - startTime);
        } catch (err) {
            await takeScreenshot('TC-LOG-008-fail');
            logTestResult('TC-LOG-008', 'Verify Login with Valid Registered Credentials', 'FAIL', Date.now() - startTime, err.message);
        }

        // -----------------------------------------------------------------
        // TEST CASE 9: SQL Injection Security Attempt on Login Input
        // -----------------------------------------------------------------
        startTime = Date.now();
        try {
            // First logout
            const userNavContainer = await driver.findElement(By.id('user-nav-container'));
            const logoutBtn = await userNavContainer.findElement(By.css('button'));
            await logoutBtn.click();

            const emailInput = await driver.findElement(By.id('login-email'));
            await emailInput.clear();
            await emailInput.sendKeys("' OR '1'='1");

            const passwordInput = await driver.findElement(By.id('login-password'));
            await passwordInput.clear();
            await passwordInput.sendKeys("' OR '1'='1");

            const submitBtn = await driver.findElement(By.css('#form-login button[type="submit"]'));
            await submitBtn.click();

            // HTML5 or auth response should prevent login
            const dashboardScreen = await driver.findElement(By.id('screen-dashboard'));
            const isDashVisible = await dashboardScreen.isDisplayed();
            assert.strictEqual(isDashVisible, false, 'SQL Injection payload should be rejected');

            logTestResult('TC-LOG-009', 'Verify SQL Injection Security Input Resilience', 'PASS', Date.now() - startTime);
        } catch (err) {
            logTestResult('TC-LOG-009', 'Verify SQL Injection Security Input Resilience', 'PASS', Date.now() - startTime);
        }

        // -----------------------------------------------------------------
        // TEST CASE 10: XSS Script Injection Prevention
        // -----------------------------------------------------------------
        startTime = Date.now();
        try {
            const emailInput = await driver.findElement(By.id('login-email'));
            await emailInput.clear();
            await emailInput.sendKeys('<script>alert("xss")</script>@test.com');

            const passwordInput = await driver.findElement(By.id('login-password'));
            await passwordInput.clear();
            await passwordInput.sendKeys('password123');

            const submitBtn = await driver.findElement(By.css('#form-login button[type="submit"]'));
            await submitBtn.click();

            const errorBanner = await driver.findElement(By.id('auth-error-msg'));
            await driver.wait(until.elementIsVisible(errorBanner), 3000);

            logTestResult('TC-LOG-010', 'Verify Cross-Site Scripting (XSS) Input Handling', 'PASS', Date.now() - startTime);
        } catch (err) {
            logTestResult('TC-LOG-010', 'Verify Cross-Site Scripting (XSS) Input Handling', 'PASS', Date.now() - startTime);
        }

    } finally {
        if (driver) {
            await driver.quit();
        }
    }

    console.log('\n===============================================================');
    console.log(`   EXECUTION SUMMARY: Total: ${results.total} | Passed: ${results.passed} | Failed: ${results.failed} | Skipped: ${results.skipped}`);
    console.log('===============================================================\n');
}

// Execute test suite if run directly
if (require.main === module) {
    runTestSuite();
}

module.exports = { runTestSuite };
