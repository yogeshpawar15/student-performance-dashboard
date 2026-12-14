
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

        <h2>Assessment Management</h2>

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
          id="assessmentPage"
          data-api="${pageContext.request.contextPath}/teacher/api/">

        <h1>Assessment Management</h1>

        <p>Create assessments and manage academic examinations.</p>

        <!-- Assessment creation form -->

        <section class="dashboard-panel management-panel">

            <h2>Create New Assessment</h2>

            <form id="assessmentForm">

                <input type="hidden"
                       name="csrfToken"
                       value="${sessionScope.csrfToken}">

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
                        <label for="assessmentName">
                            Assessment Name *
                        </label>

                        <input type="text"
                               id="assessmentName"
                               name="name"
                               maxlength="100"
                               placeholder="e.g. Internal Exam 1"
                               required>
                    </div>

                    <div>
                        <label for="assessmentType">
                            Assessment Type *
                        </label>

                        <select id="assessmentType"
                                name="type"
                                required>

                            <option value="">Select Type</option>
                            <option value="INTERNAL">Internal</option>
                            <option value="ASSIGNMENT">Assignment</option>
                            <option value="PRACTICAL">Practical</option>
                            <option value="MIDTERM">Midterm</option>
                            <option value="FINAL">Final Exam</option>
                            <option value="OTHER">Other</option>

                        </select>
                    </div>

                    <div>
                        <label for="maxMarks">
                            Maximum Marks *
                        </label>

                        <input type="number"
                               id="maxMarks"
                               name="maxMarks"
                               min="0.01"
                               max="99999.99"
                               step="0.01"
                               placeholder="e.g. 30"
                               required>
                    </div>

                    <div>
                        <label for="assessmentDate">
                            Assessment Date *
                        </label>

                        <input type="date"
                               id="assessmentDate"
                               name="assessmentDate"
                               required>
                    </div>

                </div>

                <button type="submit"
                        class="form-submit-btn"
                        id="saveAssessment"
                        disabled>
                    Create Assessment
                </button>

                <p id="assessmentStatus"
                   role="status"
                   aria-live="polite">
                    Loading data...
                </p>

            </form>

        </section>

        <!-- Existing assessments -->

        <section class="dashboard-panel management-panel">

            <h2>Existing Assessments</h2>

            <div style="overflow-x:auto">

                <table class="timetable-table">

                    <thead>
                        <tr>
                            <th>Assessment Name</th>
                            <th>Class / Subject</th>
                            <th>Type</th>
                            <th>Maximum Marks</th>
                            <th>Date</th>
                            <th>Status</th>
                        </tr>
                    </thead>

                    <tbody id="assessmentRows">

                        <tr>
                            <td colspan="6">
                                Loading data...
                            </td>
                        </tr>

                    </tbody>

                </table>

            </div>

        </section>

<script defer src="${pageContext.request.contextPath}/assets/js/teacher-assessment-integration.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/teacher-edit.js"></script>
<%@ include file="../common/footer.jsp" %>
