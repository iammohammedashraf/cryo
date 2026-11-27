# Personal Finance Edition

This document defines the private personal-use direction for this fork. The upstream Cryo application remains the foundation; changes should preserve its offline-first architecture, accessibility, fast interactions, Material 3 components and existing financial correctness.

## Product target

A polished, English-first personal finance planner for one person, used primarily on Android (Samsung Galaxy A55) and developed on Windows 11. The app is installed privately as an APK; Google Play publication is not a goal.

## Non-negotiable principles

- Keep all financial data local and usable offline.
- Manual transaction entry; no bank login, SMS reading, scraping or automatic account access.
- Preserve Cryo's responsive Compose UI, smooth transitions, concise forms and fast transaction capture. Use Cashew as a UX benchmark, not as a reason to replace Cryo's existing design system.
- Keep the upstream license and copyright notices. This fork is AGPL-3.0-or-later; any distribution of modified builds must comply with that license.
- Store monetary values safely in minor units (integer cents/piastres) and never silently convert currencies.
- Default app language: English. Default currency: EGP (Egyptian pound), with the existing currency selector retained.

## User workflow and required modules

### 1. Dashboard
- Current available balances and total net worth.
- This month's income, spending and remaining budget.
- Upcoming bills, debt payments and credit-card instalments.
- Savings progress and a clear safe-to-spend figure.
- A compact three-month outlook with clear positive/negative cash-flow signals.

### 2. Income and transactions
- Monthly salary as the primary recurring income.
- Additional irregular income.
- Manual income, expense, transfer and adjustment entries.
- Fast entry with sensible defaults, editable dates, categories, accounts and notes.

### 3. Debts and receivables
- Separate money the user owes from money owed to the user.
- Track person/creditor, original amount, remaining amount, due dates, partial repayments and status.
- Prevent debt principal and repayments from being double-counted as ordinary income/expenses.

### 4. Credit cards and instalments
- Credit-card account, limit, statement/billing date and payment due date.
- Purchases split into instalments, with each instalment assigned to the correct billing period.
- Remaining instalments, next due amount and future monthly commitments.
- Track card bill payments without counting the payment again as a new expense.

### 5. Savings and commitments
- Named savings goals, target amount, target date and progress.
- Recurring bills and one-off upcoming commitments.
- Reserve upcoming obligations when calculating safe-to-spend.

### 6. Forecast and reporting
- Rolling three-month cash-flow forecast, month by month.
- Forecast opening balance, expected income, ordinary expenses, bills, debt repayments, card instalments and closing balance.
- Clearly distinguish confirmed/scheduled amounts from estimates; never present an estimate as a guaranteed balance.
- Monthly reports and comparisons: income, spending, category breakdown, savings rate, net worth and cash flow.
- Forecast must reconcile: every displayed total must equal the sum of its explanatory lines.

## UX quality bar

- Cashew-level attention to fluidity: responsive navigation, restrained motion, polished spacing and typography, clear hierarchy and smooth charts.
- Keep interactions short; common transaction entry should take only a few taps.
- Use progressive disclosure for advanced debt/card details rather than crowding the dashboard.
- Support light and dark themes and respect Android's reduced-motion setting.

## Delivery sequence

1. Audit current Cryo screens, data model, currency handling, forecast engine and test suite.
2. Establish the English + EGP first-run defaults and verify that existing user-selected settings remain respected.
3. Validate and extend receivables, credit-card instalment schedules and upcoming commitments only where the current implementation is insufficient.
4. Implement and test the rolling three-month forecast and safe-to-spend calculation.
5. Refine dashboard, reports and transaction-entry flows without degrading Cryo's existing motion and accessibility.
6. Build a privately installable APK and provide installation/testing instructions.

## Acceptance checklist

- Fresh installation opens in English and EGP.
- Existing selected language/currency settings are never overwritten by an update.
- All money calculations handle EGP piastres exactly.
- Debt, receivable, card purchases, card repayments and transfers are not double-counted.
- Three forecast months reconcile with their component lines.
- Manual entry and all core screens work offline.
- Backup/restore retains all new fields.
- Existing automated tests pass, with new tests for every changed financial rule.


## Upstream implementation audit

Verified against the Kotlin source on the fork's base revision:

- **Debt tracking:** the existing `Debt` model, `DebtMath`, payment history, reminders and payoff planner represent amounts payable by the app user. The model has no direction field, and its payment path records repayments as expenses. Receivables therefore need a distinct direction-aware ledger treatment; simply reusing the current debt screen would misstate cash flow.
- **Expected income:** recurring bills can be configured as income and are included in forecasts. They represent expected scheduled income, not a person-by-person receivable with an outstanding principal and partial collections.
- **Forecasting:** the engine already projects account balances for up to 12 months using scheduled transactions, recurring items, card bills, debt instalments and a statistical variable-spending model. This is a useful foundation, but it is not yet the requested rolling three-month cash-flow statement: the projection exposes balance bands, not reconciled monthly opening balance, income/expense line items and closing balance for each of the next three months.
- **Current-month reporting:** the month-end summary is an actual-plus-committed current-month view. It should remain distinct from the future monthly forecast.
- **Data safety:** the debt model is persisted by Room and included in JSON backup/restore. Any direction/receivable extension must include a Room migration, backup compatibility, repository operations and tests—not only UI labels.

### Implementation constraints from the audit

1. Keep payable debts and receivables distinguishable in storage and in the UI.
2. For a receivable, the initial principal is an asset, money collected reduces the outstanding receivable and increases the selected account balance, and collection principal is not salary or ordinary income.
3. For a payable debt, preserve the current expense and liability behavior.
4. Include future dated collections/payments in the forecast only once; do not duplicate amounts already represented by scheduled transactions.
5. The three-month report must reconcile each month's opening balance + inflows − outflows = closing balance, while clearly separating confirmed commitments from statistical estimates.
