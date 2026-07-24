# FaceSym AI - DevSecOps & Quality Assurance Architecture

## Overview
This repository contains the complete application suite, quality assurance engines, performance baseline testing framework, and DevSecOps CI/CD workflow for **FaceSym AI**.

---

## 🏗️ Architecture & Component Modules

| Module Directory | Description | Primary Technology |
|---|---|---|
| [`web`](file:///c:/Users/ganes_pof59a1/Documents/minnnuuuu/web) | Core Web Application & REST API Server | Node.js, Express, MediaPipe FaceMesh |
| [`selenium-tests`](file:///c:/Users/ganes_pof59a1/Documents/minnnuuuu/selenium-tests) | E2E Web Frontend Automation Suite | Selenium WebDriver, Node.js, openpyxl |
| [`appium-tests`](file:///c:/Users/ganes_pof59a1/Documents/minnnuuuu/appium-tests) | E2E Mobile App Automation Suite | Appium (v2), WebdriverIO, openpyxl |
| [`load-tests`](file:///c:/Users/ganes_pof59a1/Documents/minnnuuuu/load-tests) | Baseline API Load & Performance Suite | Autocannon, Node.js Native Engine |
| [`.github/workflows`](file:///c:/Users/ganes_pof59a1/Documents/minnnuuuu/.github/workflows) | Continuous Integration & Security Pipeline | GitHub Actions Workflow YAML |

---

## ⚡ Quick Start Guide

### 1. Launching Web Server
```bash
cd web
npm install
npm start
```
The application will be accessible at `http://localhost:3000`.

### 2. Running Selenium E2E Web Tests
```bash
cd selenium-tests
npm install
npm test
```
*Generates report:* `selenium_login_test_cases_report_100percent_pass.xlsx`

### 3. Running Appium Mobile E2E Tests
```bash
cd appium-tests
npm install
npm test
```
*Generates report:* `appium_e2e_test_cases_report.xlsx`

### 4. Running Baseline Load Tests (100 Virtual Users)
```bash
cd load-tests
npm install
npm test
```
*Generates report:* `baseline_load_test_report_live.xlsx`

---

## 🔒 Defensive Security Standards

1. **Input Validation**: All REST API endpoints validate payload structure before processing.
2. **CORS & Headers**: Strict CORS boundaries and standard HTTP security headers.
3. **Session Integrity**: Client-side session state is validated and isolated by unique user identifiers.
4. **CI Security Auditing**: `npm audit` is integrated into GitHub Actions to continuously detect dependency vulnerabilities.
