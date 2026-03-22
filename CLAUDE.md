# CLAUDE.md

This file provides guidance to Claude Code when working with code in this repository.

## Project Overview

**MoneyManagerClaude** is a native Android app built with **Kotlin** and **Jetpack Compose**.

The goal is to build a **Money Manager** application based on a company test task.  
The app should allow the user to:

- track income and expenses
- create and manage transactions
- manage currencies and their exchange rate relative to UZS
- filter summaries and transaction lists
- switch language
- switch dark/light mode

This project should be implemented as a **single-module Android app**, not multi-module.

## Product Requirements

### 1. Home Screen
The main screen must display:

- total **income** from the beginning of the selected period
- total **expense** from the beginning of the selected period
- recent transaction list
- FAB for creating a new transaction
- hamburger button in top-left corner to open drawer
- filter action in top bar

When FAB is clicked:
- ask whether user wants to create **Income** or **Expense**
- navigate to transaction creation screen with the selected type

Home totals must be shown **relative to UZS**, even if original transactions are stored in other currencies.

### 2. Add Transaction Screen
Transaction creation screen must allow:

- transaction name
- transaction date/time
- label/category (examples: food, entertainment, dining, etc.)
- amount
- currency
- add/save button

A transaction must have:
- type: income or expense
- title
- label
- amount
- currency
- timestamp

### 3. Drawer
Drawer must contain:

- Currency management
- Language setting
- Dark/Light mode setting

### 4. Currency Screen
Currency list screen must:

- display all currencies
- allow adding a new currency
- allow editing a currency
- allow deleting a currency

Each currency must be stored relative to **UZS**.

Example:
- 1 USD = 12000 UZS
- 1 RUB = 150 UZS

The screen must have FAB for adding new currency.

### 5. Filtering on Home Screen
Home screen filter must allow:

- from date
- to date
- currency

Filter should affect:
- totals shown on home
- recent transaction list, if required by implementation logic

### 6. Total Details Screen
When user taps total income or total expense on home screen:
- navigate to separate screen
- show detailed list for that selected type only
- show summary for that type
- support filters:
    - from date
    - to date
    - currency
    - label

## Architecture Decisions

Use the following architecture:

- **Single Activity**
- **Jetpack Compose UI**
- **MVVM** preferred
- **MVI-style UI state** is acceptable if useful
- **Dagger Hilt** for dependency injection
- **Room** for local database
- **Navigation Compose** for navigation
- **StateFlow** for state exposure from ViewModels
- **Coroutines + Flow**
- No tests required for now

Keep architecture clean and scalable, but do not over-engineer.

## Layered Structure

Use these packages inside:

`app/src/main/java/com/atabekdev/moneymanagerclaude/`

Suggested structure:

```text
app/
  src/main/java/com/atabekdev/moneymanagerclaude/
    core/
      common/
      ui/
      navigation/
      util/
      mapper/
    data/
      local/
        db/
        dao/
        entity/
      mapper/
      repository/
    domain/
      model/
      repository/
      usecase/
    ui/
      home/
      transaction/
      currency/
      settings/
      totaldetails/
      components/