# project26

## Team Members:

* Harry Phillips
* Josh Todes
* Bhuman Sharma
* Owen Block
   
## What user stories were completed this iteration?

The following user stories were completed during Iteration 3:

1. A bank customer should be able to change their password while logged into their customer profile.
2. A bank customer should be able to view the total number of bank accounts they own.
3. A bank customer should be able to assign a custom nickname to any bank account they own.
4. A bank customer should be able to view their combined balance across all their bank accounts.
5. A bank customer should be able to view the number of transactions associated with a specific account.
6. A bank customer should be able to view their most recent transaction for a specific account.
7. A bank administrator should be able to freeze a customer's bank account to temporarily prevent transactions.
8. A bank administrator should be able to unfreeze a previously frozen bank account to restore normal banking functionality.

## Is there anything that you implemented but doesn't currently work?
All tests pass and we ran into no errors or unexpected behavior when interacting with the current state of the bank.

## What commands are needed to compile and run your code from the command line?
We would run 'bash runApp.sh' from the command line to compile and run our code. We included the Java compilation and execution commands within the runApp.sh file, so all we need to do is run it as a Bash script.

## Requirements
Java 22 or newer is needed to run the app because we use isTerminal() to check whether password input can be hidden.
