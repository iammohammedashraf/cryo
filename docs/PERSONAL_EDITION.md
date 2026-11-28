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


## Changes after the first APK

- Voice entry removed from the UI: the bottom-bar centre button is now a "+" that opens a new transaction (long press still opens the written-phrase entry). The voice settings row is gone. In 3.6.0 the voice code, permission and native build were removed completely.
- Colours: the colour chooser now has a hex field (6 digits, no alpha) next to the palette.
- Sub-categories: `categories.parentId` (nullable, one level). Existing categories stay top-level. The category editor has a parent picker, and the category list shows sub-categories under their parent. Backup writes `parentId` only when set, so old backups still restore and new backups stay readable by older code that ignores it. Pure logic is in `domain/CategoryTree.kt` with tests. Reports and budgets still work per category (no parent roll-up yet).
- Database is now version 8. The 6 to 7 and 7 to 8 migrations are written by hand in `CryoDatabase.build` (Room auto-migrations need a committed schema JSON for both versions and 7.json was never committed).
- CI: a "Quick compile check" workflow runs when a commit message contains [quick] (compiles app and tests without running them, about 4 minutes). The full test and APK workflow skips those commits.

- Extra fees: a tick box under the amount on a new transaction. Ticked, a fee field appears. Expense: fee is added to the amount. Income: fee is taken off the amount received. Transfer: the fee is saved as a separate expense on the source account (undo removes both). Editing an existing transaction does not show the box (the fee is already in its amount).
- Balance correction: on an account page, enter the real balance and Cryo moves the account's opening balance by the difference. No fake transaction is added, so income and spending reports are not touched. English-only for now.
- Gam3ya: on the Bills tab, enter the monthly amount, the start and end month, and your turn month. Cryo creates one monthly expense bill and one income bill for the payout month. Set the start month to skip months before you started using the app. In 3.6.0 the bills share a group id (database version 10).
- App name is now Koshari. Each APK carries its own version number: 2.1.0 is this batch (fees box, balance correction, Gam3ya). Later batches bump it (2.2.0 and so on). Every version needs a section in CHANGELOG.md and docs/CHANGELOG.pt-BR.md; the per-language store changelog files are no longer required by the tests.
- Pending badge: a future-dated income or expense shows a Pending badge. Tapping it moves its date to today, so it counts in the balance from then on. The ledger already ignores entries dated after today.
- Deleting a debt also deletes its future installments.
- Home shortcuts (3.0.0): the row is a saved list of feature ids (SharedPreferences koshari_prefs, key home_shortcuts). More, at the end of the row, opens the Features sheet (every screen) and Edit shortcuts (remove, add, reorder). Shopping is off by default; Loans and Gam3ya are on. English-only (FeaturesUi.kt).
- Multi-select (3.0.0): long press a row in All Transactions or a category list. Select all, Mark paid (moves future dates to today) and Delete (to trash, with Undo). Pending and Paid filters added. Not yet in account statements or card invoices.
- Categories (3.1.0): on first start the app matches the owner's own category set (CashewCategories.kt: names, icons, colors, sub-categories, copied by hand, no transactions). Categories with the same name are updated in place, unused stock categories are archived, categories with transactions are kept. Runs once (koshari_prefs cats_synced_v1).
- Time (3.1.0): the entry editor has a Time chip next to the date, defaulting to now. It is stored in the transaction createdAt (no schema change); editing an entry keeps its time until changed.
- Past installments (3.1.0): a Gam3ya has a start date and a months-already-paid count (no transaction is made, the bill starts after them). A card purchase in installments has an Already paid before count (no transactions for those, numbering continues).
- New bill (3.1.0): the Due on day row opens a day grid (BillFields.kt). The old row of 2x to 12x chips is replaced by a Pay in monthly parts stepper with a one-line explanation (it splits each payment of a non-monthly bill into N monthly parts, Bill.installments).
- Trash (2.3.0): Settings > Trash. Deleted transactions and debts are kept as backup-format JSON in a new trash table (database version 9, manual migration 8 to 9). Restore, delete forever, empty, and an auto-delete choice (7, 14, 30 days or never; default 14). Deleting a debt keeps its adjustments and payments in the trash entry.

## 3.6.0 and 3.6.0.1 changes (database version 10). 3.6.0.1 adds an "Add account" button under every account chip list in the entry forms

- Seven review findings fixed with regression tests: trash clear and restore, card credit with future items, alert amount with fee, category import sanitising, atomic Gam3ya creation, credit used in backups, and no microphone permission.
- Voice input is removed completely: the listening sheet, the alert "Log" voice action, the widget voice entry, the RECORD_AUDIO permission, the speech service query, and the native speech build. Typing a phrase is the quick entry. A few unused parser and string leftovers (Spoken parser, voice strings, native source folders under app/src/main/cpp and app/src/test/cpp) are still in the tree but are not built or reachable.
- Gam3ya bills share one group id (`bills.gam3yaGroup`, nullable). Migration 9 to 10 adds the column; older bills stay ungrouped. Backups export and import the group, and old backup files still import.
- Credit used (card settings) is saved in backups (`creditUsed`) and restored on import, onboarding restore and settings restore.

## 4.x redesign (done through 5.0.0)

Approved design system: Inter font (bundled as base64 text assets, decoded to the app cache at start), tabular numbers for money, pure black dark theme and grey light theme, one accent colour, flat cards with a thin border and no shadows, tinted 40 dp category tiles, radii 8/12/16/24/28. Expense amounts use the normal text colour; the coral colour is only for overdue and over budget. Bottom bar: four tabs and one small round add button. Wallpaper colours are off by default. Calculations, features and the database are unchanged.

Done after the theme and shared components (4.0.0 to 4.3.0): flat nav bar with the small add button, flat Home header, plain Home month card, neutral expense amounts in lists, Home, the Activity summary, Insights lines and the entry form, and one card per day with day totals in Activity. Done in 4.4.0: grey expense bars in the six-month chart, plain month-end card in Insights, 60 dp rows (tile, title, one-line summary, action on the right) in Plan and Insights with one card per section and hairline dividers, a thin accent marker under the selected tab, debt amount fields and adjustment rows without red, and neutral icon tiles in Settings. Done in 5.0.0 (Koshari redesign): new Home and New entry layouts, category picker with search and recents, pure black dark theme, text colour tokens, K monogram icon, Koshari naming and no voice wording. Still open: on-device review by the owner and the remaining forms polish.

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

### Receivables implementation design (verified against current source)

The current Room database is version 6. The debt record is stored in `debts`; its history is shared through `transactions.debtId` and `debt_adjustments`. JSON backup/restore explicitly serializes debt fields and debt-linked transactions. The repository's `payDebt`, `borrowMore`, `adjustDebt`, `undo` and `replaceAll` methods are the write boundary. The debt UI currently assumes every record is payable, including its list totals, installment planner, reminders and payment sheet.

A safe receivable implementation must be end-to-end, not a UI-only toggle:

1. Add an explicit persisted direction with a migration that maps every existing row to `PAYABLE`. Do not reinterpret historical debt transactions.
2. Define the receivable lifecycle independently: record principal lent (cash outflow + receivable asset), record partial/full collections (cash inflow + reduction of receivable), and record non-cash adjustments separately. Principal is never ordinary spending or salary.
3. Make transaction classification direction-aware in the ledger, category totals, monthly summaries, cash-flow analytics, variable-spending/income models and daily projection. The account balance must still reflect the real cash movement.
4. Separate payable and receivable overviews, payoff/collection actions, reminders and histories. Payable-only installment and payoff-optimization logic must not run against receivables unless a receivable-specific schedule is explicitly supported.
5. Preserve backup compatibility: older backups import all existing debts as payable; new backups write the direction and restore it. Keep validation for nonnegative principal and bounded monetary values.
6. Add regression tests for old payable behavior, initial lending, partial and final collections, adjustments, cash balances, monthly income/expense/category totals, net worth, future-dated events, reminders and backup round trips.

The current debt UI's form and repayment sheet are tightly coupled to payable semantics. The next code change should therefore land the database migration, domain rules, repository operations, ledger/report exclusions and tests together before exposing receivable creation in the UI. This avoids a period where users can create receivables that are then reported as expenses/income or omitted from backups.

### Implementation progress: receivable data foundation

- Added `DebtDirection` (`PAYABLE` / `RECEIVABLE`) to the persisted debt model.
- Bumped Room from version 6 to 7 with an automatic migration. The new column has the SQL default `PAYABLE`, so existing debt rows retain their original meaning and existing installations are not reset.
- Extended JSON backup export/import to retain direction. Backups without the field default to `PAYABLE`, preserving compatibility with older files.
- Added focused backup round-trip and legacy-backup tests.

**Not yet implemented:** receivable creation/collection actions, direction-aware debt math, cash-flow classification, net-worth treatment, forecast integration, and receivable-specific screens/reminders. A receivable imported into this intermediate build is stored, but the current payable-only UI/domain logic is not yet ready to manage it. Do not use this intermediate build for live receivable tracking. Build and migration tests have not yet been run.

## Implementation progress: receivable accounting

The receivable accounting layer is now implemented on the personal branch:

- Debt balance math is direction-aware: payable repayments reduce liabilities; receivable collections reduce assets; additional advances increase receivables.
- Repository operations now support creating a receivable with an initial cash advance, recording additional lending, and recording partial/full collections.
- Lending and collections remain linked to the receivable and affect account cash, but principal is excluded from ordinary income/expense, category, and daily-expense reporting.
- Net worth adds outstanding receivables as assets while the existing payable overview remains limited to liabilities.
- Outlook and the long-range projection exclude receivable collections from statistical extra-income assumptions and do not schedule receivables as payable instalments.
- A ledger regression test covers cash balances, outstanding receivables, income/expense classification, net worth, and payable totals.

Still outstanding: receivable-specific list/detail/editor screens, collection UI, reminder behavior, and a full end-to-end test/build. The new repository operations are not yet exposed through the app UI, so this is not yet a user-ready receivables feature.


## Receivables UI progress

The Debt screen now has a separate **Money owed to me** section. It supports creating a receivable with the initial amount lent, choosing the source account and date, recording additional advances, and recording partial or full collections into an account. Fully collected receivables remain visible as settled records. Creating a receivable can be undone, and collections are validated against the balance on the selected transaction date to prevent over-collection.

The receivables flow is currently available from the Debt list. A dedicated receivable detail/edit screen, richer receivable history presentation, translations through all supported locales, and build/test verification remain outstanding. The existing payable debt editor and payoff planner remain payable-only.


## Rolling three-month cash-flow planner

The Insights screen now includes a three-month cash-flow plan sourced from the existing projection engine. Each month shows opening balance, expected ordinary income, other cash inflows (such as receivable collections and borrowing), committed payments, day-to-day spending, other outflows (such as lending advances and savings/investment transfers), and the projected closing balance range (P10/P50/P90).

Opening balances roll forward from the preceding month's median projected close. The safe-to-spend estimate subtracts the following month's forecast outflows (scheduled commitments, card bills, debt instalments, and estimated day-to-day spending) from the projected closing balance. It does not yet apply a user-configurable emergency cash buffer; this should be added before treating the figure as a personal spending limit.

Receivable principal remains separate from ordinary income and expense: advances are classified as other cash outflows, collections as other cash inflows, and receivable principal is excluded from the statistical variable-spending and irregular-income models. This preserves cash-balance effects without distorting earnings or spending reports.

The planner is currently visible in Insights when the current month is selected. It uses expected-value estimates for variable spending and irregular income, while the closing balance range comes from the engine's stochastic projection. It is a forecast, not a guarantee. UI localization, more detailed category-level forecast breakdowns, configurable reserve/buffer, and build/test verification remain in progress.


### Category forecast and cash reserve

The planner now breaks its estimated day-to-day spending into categories using the user's recent 180-day variable-expense mix. This is an allocation of the aggregate daily-spending forecast, not an independent prediction for each category; the category amounts add up exactly to the monthly variable-spending estimate. It displays up to five leading categories in the planner.

A minimum cash reserve is configurable directly in the planner and persisted in the app's existing local settings store (separate in developer test mode). The safe-to-spend figure now subtracts both the next month's full forecast outflows and this user-defined reserve. The default reserve is zero. The estimate remains a planning aid, not a guarantee; category allocation is approximate and the forecast depends on the quality and recency of entered transactions.
