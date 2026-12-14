# Delivery summary

The Integrated Development Candidate was the baseline. Compared it with Software Integration Candidate and Current Software, including Java, JSP, JS, CSS, Maven and SQL files. Kept the role-aware login, shared management forms, responsive theme, teacher history, student profile and serialized scheduling logic. Incorporated conflict response handling and weekday normalization from the alternate implementation. The consolidated application preserves one Maven project and one WAR. No remote Git changes.

## What changed

- Both timetable editors support selection, save and cancel. The administration POST /admin/update/timetable accepts id, teacherAssignmentId, dayOfWeek, startTime, endTime, room, effectiveFrom, effectiveTo and csrfToken. Teacher edits check source and target ownership. An InnoDB transaction and a connection-scoped MySQL lock coordinate creation and editing. Adjacent sessions are allowed. The edited row is excluded. Overlap checks include class, teacher and nonblank room.
- The administrator can search records, manage student and teacher status, maintain master data, update enrollment roll number and status, and edit unused mappings. Linked mappings are protected. Existing birth dates now populate the editor. Term edits guard recorded academic dates.
- Teachers can filter classes, record attendance for the active roster, mark everyone present, correct attendance in Attendance history, edit their drafts and save marks and remarks. Publishing requires marks for active enrollments. Published data changes through correction review.
- Students can see their latest enrollment on the profile, upcoming lectures, personal attendance and published results. All roles have filtered results and attendance reports, charts, printing and CSV export. Choose event date in Group by for a trend. The teacher report is limited to assigned class subjects.
- Pending requests prevent a duplicate for the same enrollment, type and record. Reviewers can filter request history. Academic approvals update the request and linked record in one transaction. For a profile request the administrator opens the linked student editor, verifies and saves the requested change and then records the decision. Teachers cannot review profile requests.
- Current-password verification, account checks on protected requests, session rotation at login, POST CSRF validation, JSON error handling and input validation supplement the existing BCrypt login. Password changes end the current session.

## Calculations

Attendance is 100 times present plus late divided by scheduled student sessions in the academic term. Absent, excused and missing entries remain in the denominator. Results use the arithmetic mean of each graded published assessment percentage. For example 20/25 and 30/50 yield 70%. A zero counts. Missing marks do not. Reports display raw min, mean and max separately. Review thresholds start at 75% attendance and 40% results and can be changed locally. No official passing threshold is stored.
