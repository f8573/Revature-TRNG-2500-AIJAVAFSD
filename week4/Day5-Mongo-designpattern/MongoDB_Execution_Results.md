# MongoDB Assignment Execution Results

**Environment:** Local Docker MongoDB 9.0.8, run on 2026-12-14. Both supplied lab fixtures were loaded into isolated local databases. The complete command output is saved beside the scripts.

## Online store assignment

- Product and order reads in Sections A–C completed against the eight-product, ten-order fixture.
- The Texas-or-Florida query returned `O1004` (TX), `O1006` (TX), and `O1007` (FL). This corrects the shortened expected list in the answer sheet.
- Section D inserted P120, updated its price to `$24.99`, added the `office` tag, reduced stock to `35`, then deleted it and restored the product count to `8`.
- Three Sports products received `freeShipping: true` (`matchedCount: 3`). A negative price was rejected with validation error code `121`.
- Section E returned three Electronics products; rating order Water Bottle, Mechanical Keyboard, Running Shoes, Wireless Mouse, USB-C Charger, Coffee Maker, Yoga Mat, Blender; cheapest three Water Bottle, USB-C Charger, Yoga Mat; status counts Delivered 4, Shipped 3, Pending 2, Cancelled 1.

Full output: [`scripts/online-store-run.txt`](scripts/online-store-run.txt).

## College student database lab

- Initial collections and fixtures were loaded; invalid year `6` was rejected with validation error `121`.
- CRUD and query sections completed. Temporary student S109, its enrollment, and upserted course CV101 were deleted after the checks. Final counts were 8 students, 6 courses, and 12 enrollments.
- The unique `studentId` index rejected a duplicate with error `11000`; the department/GPA compound index was used by the CSE query (3 keys and 3 documents examined).
- Aggregations completed for department GPA, course marks, student transcript, ECE lab updates, four-credit courses, and grade counts.

Full output: [`scripts/college-lab-run.txt`](scripts/college-lab-run.txt).
