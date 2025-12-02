# Deskription
This is an example of multi-modal testing framework to solve issue of sharing common framework core for multiple UI
teams. Test ware is the notion.com. It already contains api documentation and UI implementation. The DB utils may be  
added somewhere in future as a mocking service(due to closed DB infrastructure in notion.com).
1. ./test-core is the shareable core structure that may be reused by any module
2. ./db-verification, ./ui-web, ./api-client are the modules they responsible for db, ui and api testing
respectively. Any reusable code can be added here and reused further for specific testing level.
3. ./e2e-verifier is the example of a multipurpose module of a team that will test everything or just one thing(ex. api)
same time reusing already written code in the part 2.
## how to run test:</br>
```gradle :e2e-tests:test --tests org.brit.e2e.NotionFlowTest.print_database_info```