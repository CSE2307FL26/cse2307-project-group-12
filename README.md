# project26

## Team Members:

* Harry Phillips
* Josh Todes
* Bhuman Sharma
* Owen Block

## User stories

1. A new bank customer should be able to register with the bank by creating a unique username and password.
2. An existing bank customer should be able to log in using their username and password.
3. A logged-in bank customer should be able to log out of their account.
4. A bank customer should be able to own multiple bank accounts under a single customer profile.
5. A bank customer should be able to view all bank accounts associated with their customer profile.
6. A bank customer should be able to switch between their bank accounts without logging out.
7. A bank customer should only be able to access and manage accounts associated with their customer profile.
8. A bank administrator should be able to view all registered customers and their associated bank accounts.
   
## What user stories were completed this iteration?

The following user stories were completed during Iteration 2:

1. A new bank customer should be able to register with the bank by creating a unique username and password.
2. An existing bank customer should be able to log in using their username and password.
3. A logged-in bank customer should be able to log out of their account.
4. A bank customer should be able to own multiple bank accounts under a single customer profile.
5. A bank customer should be able to view all bank accounts associated with their customer profile.
6. A bank customer should be able to switch between their bank accounts without logging out.
7. A bank customer should only be able to access and manage accounts associated with their customer profile.
8. A bank administrator should be able to view all registered customers and their associated bank accounts.

## What user stories do you intend to complete next iteration?
We want to extend functionality for our bank from one client and one administrator to being able to handle multiple clients. The user stories we thought would help us achieve this are:

1. A bank customer should be able to change their password while logged into their customer profile.
2. A bank customer should be able to change their username, provided the new username is not already taken.
3. A bank customer should be able to assign a custom nickname to any bank account they own.
4. A bank customer should be able to view their total balance across all accounts associated with their customer profile.
5. A bank customer should be able to filter their transaction history by transaction type (deposits, withdrawals, transfers, etc.).
6. A bank customer should be able to view a specified number of their most recent transactions.
7. A bank administrator should be able to freeze a customer's bank account to temporarily prevent deposits, withdrawals, and transfers.
8. A bank administrator should be able to unfreeze a previously frozen bank account to restore normal banking functionality.

## Is there anything that you implemented but doesn't currently work?
All tests pass and we ran into no errors or unexpected behavior when interacting with the current state of the bank.

## What commands are needed to compile and run your code from the command line?
We would run 'bash runApp.sh' from the command line to compile and run our code. We included the Java compilation and execution commands within the runApp.sh file, so all we need to do is run it as a Bash script.



## Requirements
Java 22 or newer is needed to run the app because we use isTerminal() to check whether password input can be hidden.