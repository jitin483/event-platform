<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"><jsp:param name="title" value="Dashboard"/></jsp:include>
<div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
    <h3 class="mb-0">Welcome, <c:out value="${orgName}"/></h3>
    <a href="${ctx}/org/events/new" class="btn btn-primary">+ Create new event</a>
</div>
<div class="row g-3 mb-4">
    <div class="col-md-4"><div class="card stat-card"><div class="card-body"><div class="text-muted">Total events</div><div class="display-6">${stats.totalEvents}</div></div></div></div>
    <div class="col-md-4"><div class="card stat-card"><div class="card-body"><div class="text-muted">Active (published) events</div><div class="display-6">${stats.activeEvents}</div></div></div></div>
    <div class="col-md-4"><div class="card stat-card"><div class="card-body"><div class="text-muted">Total registrations</div><div class="display-6">${stats.totalRegistrations}</div></div></div></div>
</div>
<div class="row g-3">
    <div class="col-lg-6">
        <div class="card"><div class="card-header bg-white fw-semibold">Upcoming events</div>
            <ul class="list-group list-group-flush">
                <c:forEach var="e" items="${stats.upcoming}">
                    <li class="list-group-item d-flex justify-content-between align-items-center">
                        <div><a href="${ctx}/org/events/${e.id}" class="fw-semibold text-decoration-none"><c:out value="${e.name}"/></a><br><small class="text-muted"><c:out value="${e.dateDisplay}"/></small></div>
                        <span class="badge bg-secondary">${e.status}</span>
                    </li>
                </c:forEach>
                <c:if test="${empty stats.upcoming}"><li class="list-group-item text-muted">No upcoming events. Create one to get started.</li></c:if>
            </ul></div>
    </div>
    <div class="col-lg-6">
        <div class="card"><div class="card-header bg-white fw-semibold">Past events</div>
            <ul class="list-group list-group-flush">
                <c:forEach var="e" items="${stats.past}">
                    <li class="list-group-item d-flex justify-content-between align-items-center">
                        <div><a href="${ctx}/org/events/${e.id}" class="fw-semibold text-decoration-none"><c:out value="${e.name}"/></a><br><small class="text-muted"><c:out value="${e.dateDisplay}"/></small></div>
                        <span class="badge bg-secondary">${e.status}</span>
                    </li>
                </c:forEach>
                <c:if test="${empty stats.past}"><li class="list-group-item text-muted">No past events yet.</li></c:if>
            </ul></div>
    </div>
    <div class="col-12">
        <div class="card"><div class="card-header bg-white fw-semibold">Recent registrations</div>
            <div class="table-responsive"><table class="table table-hover mb-0 align-middle">
                <thead><tr><th>ID</th><th>Name</th><th>Event</th><th>Ticket</th><th>When</th></tr></thead>
                <tbody>
                <c:forEach var="r" items="${stats.recent}">
                    <tr><td><code>${r.registrationCode}</code></td><td><c:out value="${r.participantName}"/></td>
                        <td><c:out value="${r.event.name}"/></td><td><c:out value="${r.ticketCategory.name}"/></td><td>${r.createdDisplay}</td></tr>
                </c:forEach>
                <c:if test="${empty stats.recent}"><tr><td colspan="5" class="text-muted text-center py-3">No registrations yet.</td></tr></c:if>
                </tbody></table></div></div>
    </div>
</div>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
