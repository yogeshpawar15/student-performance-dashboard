# Integration checklist
1. Review package against frontend-dev; do not overwrite backend files or merge without approval.
2. Compare shared contracts and backend source; confirm initial dashboard GET routes and session roles. Other GET view and POST mutation routes/parameters are pending.
3. Bind approved request attributes in JSPs; escape output and distinguish unavailable, empty and error states.
4. Implement approved timetable and correction forms with POST, CSRF, server-side validation, record ownership and error feedback. Current correction IDs are correctionType, subjectName, requestDescription; no submission or approved parameter names.
5. Verify authorization in backend, not sidebar. JSP sidebar role is presentation only.
6. Run Maven build, Tomcat deployment and role/database tests after approved integration. No merge or push performed by this package.


## Timetable update
Admin and teacher timetable JSPs now exist; routes remain pending. Confirm schedule list attributes, class/subject/teacher identifiers, day/time format, edit permissions, conflict handling and POST contracts.
