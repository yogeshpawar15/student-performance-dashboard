
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

<%@ include file="../common/header.jsp" %>
<%@ include file="../common/sidebar.jsp" %>

<div class="main-content">

    <header class="topbar">

        <button class="menu-toggle"
                id="menuToggle"
                type="button"
                aria-controls="sidebar"
                aria-expanded="false">
            Menu
        </button>

        <h2>Marks Entry</h2>

        <div class="topbar-actions">

            <button id="themeToggle" type="button">
                Toggle Theme
            </button>

            <form action="${pageContext.request.contextPath}/logout"
                  method="post">

                <input type="hidden"
                       name="csrfToken"
                       value="${sessionScope.csrfToken}">

                <button type="submit">Logout</button>

            </form>

        </div>

    </header>

    <main class="content teacher-content"
          id="marksPage"
          data-api="${pageContext.request.contextPath}/teacher/api/">

        <h1>Student Marks Entry</h1>

        <p>Select an assessment and enter student marks.</p>

        <!-- Assessment Selection -->

        <section class="dashboard-panel management-panel">

            <h2>Select Assessment</h2>

            <div class="management-grid">

                <div>

                    <label for="classSubject">
                        Class / Subject / Term *
                    </label>

                    <select id="classSubject"
                            name="classSubjectId"
                            required>

                        <option value="">
                            Select assigned subject
                        </option>

                    </select>

                </div>

                <div>

                    <label for="assessmentId">
                        Assessment *
                    </label>

                    <select id="assessmentId"
                            name="assessmentId"
                            disabled>

                        <option value="">
                            Select assessment
                        </option>

                    </select>

                </div>

                <div>

                    <label for="maximumMarks">
                        Maximum Marks
                    </label>

                    <input type="text"
                           id="maximumMarks"
                           placeholder="Not selected"
                           readonly>

                </div>

            </div>

            <button type="button"
                    class="form-submit-btn"
                    id="loadStudents"
                    disabled>
                Load Students
            </button>

            <p id="selectionStatus"
               role="status"
               aria-live="polite">
                Loading data...
            </p>

        </section>

        <!-- Student Marks Entry -->

        <section class="dashboard-panel management-panel">

            <h2>Student Marks</h2>

            <form id="marksForm">

                <input type="hidden"
                       name="csrfToken"
                       value="${sessionScope.csrfToken}">

                <div style="overflow-x:auto">

                    <table class="timetable-table">

                        <thead>

                            <tr>
                                <th>Roll Number</th>
                                <th>Student Name</th>
                                <th>Maximum Marks</th>
                                <th>Marks Obtained</th>
                                <th>Remarks</th>
                                <th>Status</th>
                            </tr>

                        </thead>

                        <tbody id="studentMarksRows">

                            <tr>
                                <td colspan="6">
                                    Select an assessment to load students.
                                </td>
                            </tr>

                        </tbody>

                    </table>

                </div>

                <button type="submit"
                        class="form-submit-btn"
                        id="saveMarks"
                        disabled>
                    Save Marks
                </button>
                <button type="button" class="form-submit-btn" id="publishAssessment" disabled>Publish Assessment</button>

                <p id="marksStatus"
                   role="status"
                   aria-live="polite">
                    No assessment selected.
                </p>

            </form>

        </section>

<script defer src="${pageContext.request.contextPath}/assets/js/teacher-assessment-integration.js"></script>
<%@ include file="../common/footer.jsp" %>
