# AI Prompt File: Banking Management System

Core Java + JDBC + MySQL console application (package `com.banking`).
This file records the AI prompts used in the project, written in a standard prompt template, with how each result was checked.

## AI vs. My Work

- **Options 1–8** (all menu features, including transfer with commit/rollback and transaction history): typed by me
- **Name/email/phone validation, streams summary, logging:** typed by me
- **MySQL setup, debugging, manual testing of every option:** done by me
- **JUnit tests + JaCoCo coverage:** generated with Copilot (Prompts 1 and 4), run and reviewed by me. 26 tests across 7 test classes, all passing
- **Comments:** generated with Copilot (Prompt 2), reviewed by me
- **Code smell / coding standards review:** generated with Copilot (Prompt 3), findings reviewed and selected by me

## Prompt Template

Every prompt below follows this structure:

- **Role:** who the AI should act as
- **Context:** the project, tech stack, and structure
- **Task:** exactly what to do
- **Constraints:** what must not change, and the coding style to follow
- **Output:** the format of the answer

Each entry also lists the **Tool** used and how the result was **verified**.

---

## Prompt 1: Unit Tests and Code Coverage

**Tool:** GitHub Copilot

**Role:** Act as a Java developer writing JUnit 5 tests.

**Context:** I have a Core Java + JDBC + MySQL console Banking Management System (Maven project, package com.banking, Java 17).

**Task:**
1. Update pom.xml: add junit-jupiter 5.11.4 with test scope, and the jacoco-maven-plugin 0.8.12 with prepare-agent and report executions.
2. Create `AccountNumberGeneratorTest`: the generated number is always 10 digits (checked over 100 runs), and two numbers are usually different.
3. Create `CustomerTest`: both constructors store values correctly, `setCustomerId` changes the ID, and `toString` contains the name.

**Constraints:** Do NOT change any existing code in src/main/java. One assertion idea per test, clear test names, a short comment above each test.

**Output:** Complete files, plus how to run the tests and open the JaCoCo report.

**Verified by:** `Run As → Maven test` → all tests passed, BUILD SUCCESS. Opened `target/site/jacoco/index.html` and reviewed coverage per package.

---

## Prompt 2: Adding Comments

**Tool:** GitHub Copilot

**Role:** Act as a Java developer documenting code for beginners.

**Context:** All classes in my Core Java + JDBC Banking Management System (src/main/java and src/test/java).

**Task:**
1. A short comment above each class explaining its purpose.
2. A short comment above each method: what it does, what it takes in, what it returns or throws.
3. Inline comments on important lines: commit/rollback, generated keys, try-with-resources, PreparedStatement placeholders, stream operations, and validation checks.
4. Mention the business rule where a line enforces one.

**Constraints:** Do NOT change any code, logic, or names. Only add comments. Plain English, one line where possible. Don't comment obvious lines.

**Output:** Complete updated files, one at a time.

**Verified by:** Re-ran `Maven test` (BUILD SUCCESS) and ran the app to confirm behavior was unchanged. Reviewed the comments class by class for accuracy.

---

## Prompt 3: Code Smell and Coding Standards Review

**Tool:** GitHub Copilot

**Role:** Act as a senior Java code reviewer.

**Context:** My Core Java + JDBC Banking Management System (package com.banking, all files in src/main/java).

**Task:** Review for code smells and Java coding standards: duplicated code, long methods, magic numbers/strings, unclear names, missing resource closing, swallowed exceptions, unused imports/variables, inconsistent formatting, hardcoded credentials, and naming conventions.

**Constraints:** Only LIST the issues first. Do not change code. No new layers or packages, no Spring. Keep suggestions beginner-friendly.

**Output:** Each issue with file, line/method, the problem, why it matters, and the suggested fix, grouped as High / Medium / Low. Wait for my selection before applying fixes.

**Verified by:** Reviewed each finding class by class and decided which to apply.

**Applied:**
- Moved database credentials out of DBConnection into `src/main/resources/db.properties`, read with `java.util.Properties`
- Removed duplicate imports in BankingOperations
- Account model is now used: abstract Account with SavingsAccount and CurrentAccount, loaded through `findAccount`

**Not applied, with reason:**
- Deposit/withdraw in one database transaction: planned next; transfer already uses commit/rollback
- Constants for transaction types: kept as strings for readability in a small project
- Row locking / concurrency control: single-user console application
- SecureRandom / UUID references: acceptable for a training project
- Splitting `main()`, menu constants: style changes that add complexity without changing behavior

---

## Prompt 4: More Unit Tests (Account Rules, Models, Exceptions)

**Tool:** GitHub Copilot

**Role:** Act as a Java developer writing JUnit 5 tests.

**Context:** Core Java + JDBC Banking Management System (Maven, package com.banking, Java 17). JUnit 5 and JaCoCo already set up. AccountNumberGeneratorTest and CustomerTest already exist.

**Task:**
1. Create `SavingsAccountTest`: minimum balance is 100, account type is "Savings", and a `@ParameterizedTest` with `@CsvSource` covers `canWithdraw` boundary cases.
2. Create `CurrentAccountTest`: minimum balance is 0, account type is "Current", withdrawing the full balance is allowed, and withdrawing below zero is blocked.
3. Create `AccountPolymorphismTest`: an `Account` variable holding a `SavingsAccount` versus a `CurrentAccount` gives different minimum balances and withdrawal results.
4. Create `TransactionTest`: the constructor stores all values, and `toString` contains the transaction type, amount, and reference.
5. Create `CustomExceptionTest`: both exceptions store their message and are checked exceptions.

**Constraints:** Do not change `src/main/java`. No database tests and no Mockito. One idea per test, `@DisplayName` on each test, and a short comment above each test.

**Output:** Complete test files, the total number of tests, and how to run them with Maven and open the JaCoCo report.

**Verified by:** Ran all tests in STS (26/26 passing) and with `Maven test` (BUILD SUCCESS). JaCoCo coverage rose from 5% to 13% overall; `com.banking.model` went from 24% to 63% with 100% branch coverage, and `com.banking.exception` went from 0% to 100%.