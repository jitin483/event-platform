<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"><jsp:param name="title" value="Admin"/></jsp:include>
<h3 class="mb-3">Platform admin</h3>
<div class="row g-3 mb-4">
    <div class="col-md-4"><div class="card stat-card"><div class="card-body"><div class="text-muted">Organizations</div><div class="display-6">${organizations.size()}</div></div></div></div>
    <div class="col-md-4"><div class="card stat-card"><div class="card-body"><div class="text-muted">Events</div><div class="display-6">${events.size()}</div></div></div></div>
    <div class="col-md-4"><div class="card stat-card"><div class="card-body"><div class="text-muted">Total registrations</div><div class="display-6">${totalRegistrations}</div></div></div></div>
</div>

<div class="card mb-4"><div class="card-header bg-white fw-semibold">Organizations</div>
<div class="table-responsive"><table class="table align-middle mb-0">
    <thead><tr><th>Name</th><th>Email</th><th>Phone</th><th>Status</th><th class="text-end">Action</th></tr></thead><tbody>
    <c:forEach var="o" items="${organizations}">
        <tr><td><c:out value="${o.organizationName}"/></td><td><c:out value="${o.email}"/></td><td><c:out value="${o.phone}"/></td>
            <td><span class="badge bg-${o.active ? 'success' : 'danger'}">${o.active ? 'Active' : 'Deactivated'}</span></td>
            <td class="text-end"><form method="post" action="${ctx}/admin/organizations/${o.id}/toggle"><jsp:include page="/WEB-INF/jsp/common/csrf.jsp"/>
                <button class="btn btn-sm btn-outline-${o.active ? 'danger' : 'success'}">${o.active ? 'Deactivate' : 'Activate'}</button></form></td></tr>
    </c:forEach>
    <c:if test="${empty organizations}"><tr><td colspan="5" class="text-center text-muted py-3">No organizations yet.</td></tr></c:if>
    </tbody></table></div></div>

<div class="card"><div class="card-header bg-white fw-semibold">All events</div>
<div class="table-responsive"><table class="table align-middle mb-0">
    <thead><tr><th>Event</th><th>Organization</th><th>Date</th><th>Status</th><th class="text-end">Action</th></tr></thead><tbody>
    <c:forEach var="e" items="${events}">
        <tr><td><a href="${ctx}/event/${e.slug}" target="_blank"><c:out value="${e.name}"/></a></td><td><c:out value="${e.organization.organizationName}"/></td>
            <td><c:out value="${e.dateDisplay}"/></td>
            <td><span class="badge bg-secondary">${e.status}</span> <c:if test="${e.takenDown}"><span class="badge bg-dark">Taken down</span></c:if></td>
            <td class="text-end"><form method="post" action="${ctx}/admin/events/${e.id}/takedown"><jsp:include page="/WEB-INF/jsp/common/csrf.jsp"/>
                <button class="btn btn-sm btn-outline-${e.takenDown ? 'success' : 'danger'}">${e.takenDown ? 'Restore' : 'Take down'}</button></form></td></tr>
    </c:forEach>
    <c:if test="${empty events}"><tr><td colspan="5" class="text-center text-muted py-3">No events yet.</td></tr></c:if>
    </tbody></table></div></div>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
