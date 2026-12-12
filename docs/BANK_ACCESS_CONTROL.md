# Bank Access Control

Bank access is stored in `user_bank_access` with a unique user/bank pair. Empty bank access means
no bank authorization; it is not unrestricted access. Bank and bank-access operations use
explicit permission checks and active-bank validation.
