# Backend data requirements
All names below are logical concepts, not physical schema or approved JSP attributes. Exact attribute names, types, DAO/service methods and tables/columns: Awaiting Developer 1's decision.
| JSP | Role | Data required |
|---|---|---|
| admin/dashboard.jsp | ADMIN | student/teacher counts, attendance, reports, activities |
| teacher/dashboard.jsp | TEACHER | assigned classes, students, attendance, assessments, timetable, performance, activities |
| student/dashboard.jsp | STUDENT | attendance, exams, results, performance, timetable |
| student/timetable.jsp | STUDENT | day, time, subject, teacher, classroom |
| student/attendance.jsp | STUDENT | attended/total/missed classes, percentage, subject breakdown, history, QR status |
| student/reports.jsp | STUDENT | attendance percentage, average score, subject results, academic progress |
| student/correction-requests.jsp | STUDENT | correction categories, owned target record IDs, subject, explanation, history/status |
Timetable management requires class/teacher/subject/slot associations and conflict checks. Correction review requires authorized reviewer, target record and audit history. No schema changes supplied.


## Timetable update
Proposed timetable entry UI fields: class, subject, teacher, day, start/end time. These are local DOM fields only, not approved HTTP parameters or database columns. Teacher schedule needs assigned class and classroom.
