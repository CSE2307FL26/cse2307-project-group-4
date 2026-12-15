# project26

237 Bank Application

Project Description

The 237 Bank Application is a java command-line banking system.

Our application allows customers to manage bank accounts, make deposits and withdrawals of money, view their account balances, review transaction history, create additional accounts, transfer money, and close their accounts. We also created administrative actions for collecting account fees and interest payments.

Iteration 3 

On this iteration, we focused on expanding the functionality of our banking application in a few different ways. First, we reviewed feedback and improved some of the organization and integreation of our existing features. We then implemented the following user stories

Issue 36 - Savings Goals: Customers can set a savings goal for an account and view their progress toward that goal when checking their account balance.

Issue 37 - Change Customer Password: Customers can change their password by providing their current password and entering a new password.

Issue 39 - Low-Balance Alerts: Customers can set a low-balance threshold for their accounts. The application displays a warning during supported banking operations when an account balance falls below its specified threshold. Customers can also update or disable these alerts.

Issue 40 - Total Account Balance: Customers can view their total balance across all of their open bank accounts instead of viewing each account balance individually.

Issue 44 - View Recent Transactions: Customers can view the five most recent transactions for their active account. Transactions are displayed from newest to oldest. If fewer than five transactions exist, all available transactions are displayed.

Issue 45 - Filter Transactions by Date: Customers can filter their transaction history by entering a start date and an end date. Transactions occurring on both specified dates are included. Invalid dates and date ranges are handled without crashing the application.

Issue 49 - Customer-to-Customer Transfers: Customers can transfer money to another registered customer by providing their username and the amount they wish to transfer.

Issue 47 - Freeze and Unfreeze Accounts: Added functionality to freeze and unfreeze bank accounts. Frozen accounts are restricted from making withdrawals and outgoing transfers.

Additional Improvements

In addition to our user stories, we made improvements to the organization, usability, and validation of our application.

Created a transaction history submenu that allows customers to view their full transaction history, recent transactions, or transactions within a specified date range.

Created an AccountSettings class to manage savings goals and low-balance alert settings.

Improved the separation of account menu functionality from the main application menu.

Improved input validation and error handling for banking operations.

Expanded our JUnit tests to cover newly implemented functionality.






For iteration 2, we implemented the following user stories.

Issue 19 - Customer Login and Account Access: Implemented customer registration and login functionality, allowing customers to access their own bank accounts. 

Issue 20 - Administrator Login: Implemented administrator login functionality
 and restricted fee collection and interest payments to administrator accounts.

 Issue 23 - Active Account Selection: Customers can select which open account they want to use for banking operations instead of just their original account.

 Issue 26 - Account Nicknames: Customers can give their accounts custom nicknames to make them easier to identify.

 Issue 28 - Fees and Interest Transaction History: Added transaction records for successful fee collections and interest payments, including their type, amount, and timestamp.

 Issue 29 - Incoming and outgoing transfer history: Updated transfers so the sending account records an outgoing transfer and the receiving account records an incoming transfer.

 We also implemented customer logout, which allows users to return to the login menu.

 Planned Improvements for Next Iteration

 For our next iteration, we seek to continue improving the applications usability in various potential ways.


Add persistent storage of accounts and histories between sessions.

Improve seperation between customer and admin functionality

Expand login and account/admin account creation. 


In this iteration we still had two PRs under review, as it appears we had overlapping work. We will resolve this after iteration 2, and will better communicate and coordinate our work as we look forward to iteration 3.







For iteration 1, we implemented the following user stories.

Issue 1 - Withdraw Money: Customers can withdraw money from their active account. Withdrawals are validated to prevent taking more than their account balance.

Issue 2 - Check Account Balance: Customers can select an account and view its balance.

Issue 3 - View Transaction History: Customers can view recorded transactions for their active account. Successful deposits and withdrawals are recorded with their type, amount, and timestamp.

Issue 4 - Create Additional Accounts: Customers can create additional bank accounts. Each account begins with a $0 balance and has an indendent balance.

Issue 5 - Close an Account: Customers can close one of their accounts.

Issue 6 - Transer Money: Customers can transfer funds from their active account to another account. A transfer requires sufficient funds and a valid account destination

Issue 7 - Collect Account Fees: Administrators can take fees from the active account. Fees cannot exceed the available balace.

Issue 8 - Add Interest Payments: Administrators can add interest payments to the active account.

For our next iteration we are looking to improve the integration of our current features based on feedback and some of its usability. 

Planned Improvements:

Allow customers to select which account to be main account for specific operations.
Expand transaction history to see fees and interest.
Improve user interface and account management.
Allow customers to choose any account to work on instead of through primary account.

Compiling and Running

From the root directory run:
bash runApp.sh

This will compile the Java source files and launch MainMenu. 

Development

Jon - Issues 7 and 8 (Admin).

Justin - Issues 5 and 6 (Transfer and close account).

Logan - Issues 3 and 4 (Transaction history and create accounts).

Henry - Issues 1 and 2 (Withdrawal and Account balance).

We worked on our issues in seperate branches, then pushed and reviewed code, merged resolving any conflicts, and created our current iteration and script.