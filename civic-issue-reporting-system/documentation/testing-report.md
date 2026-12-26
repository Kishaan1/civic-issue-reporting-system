# Testing Report
**No test has been executed yet for this deliverable.** Run `scripts/smoke-test.sh` (or the Postman collection / manual UI steps), then fill in **Actual result** and **Pass/Fail** below. Do not mark a test as passed unless you ran it.

| ID | Test scenario | Input | Expected result | Actual result | Pass/Fail |
|---|---|---|---|---|---|
| TC01 | Citizen registration, valid details | name, new email, password `Passw0rd1` | 201, account created, role CITIZEN | _not run_ | _not run_ |
| TC02 | Registration with existing email | same email again | 409 "account already exists" | _not run_ | _not run_ |
| TC03 | Login with correct credentials | valid email/password | 200, session cookie, redirected by role | _not run_ | _not run_ |
| TC04 | Login with incorrect credentials | wrong password | 401 "Invalid email or password" | _not run_ | _not run_ |
| TC05 | Complaint submission, valid data (+PNG) | all fields + image | 201, status PENDING, reference `CIVIC-YYYY-NNNNN` | _not run_ | _not run_ |
| TC06 | Submission with missing fields | only category | 400 with field errors | _not run_ | _not run_ |
| TC07 | Submission with invalid image | text file renamed `.png` | 400 "not a valid JPG or PNG" | _not run_ | _not run_ |
| TC08 | Unique reference generation | submit 2 complaints | two different references | _not run_ | _not run_ |
| TC09 | Citizen views own complaints | GET /api/complaints/my | only own complaints | _not run_ | _not run_ |
| TC10 | Citizen accesses another's complaint | GET by id and by reference | 403 | _not run_ | _not run_ |
| TC11 | Admin views all complaints | GET /api/admin/complaints | all complaints | _not run_ | _not run_ |
| TC12 | Admin updates status | PATCH IN_PROGRESS + remark | 200, new status | _not run_ | _not run_ |
| TC13 | History entry created | open detail | new row with previous/new status, admin, timestamp | _not run_ | _not run_ |
| TC14 | Citizen sees latest status | track by reference | IN_PROGRESS + admin remark | _not run_ | _not run_ |
| TC15 | Citizen calls admin API | GET /api/admin/summary as citizen | 403 | _not run_ | _not run_ |
| TC16 | Dashboard statistics match DB | compare /api/admin/summary with `SELECT status,COUNT(*) FROM complaints GROUP BY status` | identical numbers | _not run_ | _not run_ |

Environment used: _(OS, JDK, MySQL version, browser – fill in)_  ·  Date: _(fill in)_  ·  Tester: _(fill in)_
