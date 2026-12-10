<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"><jsp:param name="title" value="My Events"/></jsp:include>
<div class="d-flex justify-content-between align-items-center mb-3">
    <h3 class="mb-0">My events</h3><a href="${ctx}/org/events/new" class="btn btn-primary">+ New event</a>
</div>
<div class="card"><div class="table-responsive"><table class="table table-hover align-middle mb-0">
    <thead><tr><th>Event</th><th>Date</th><th>Status</th><th class="text-end">Actions</th></tr></thead>
    <tbody>
    <c:forEach var="e" items="${events}">
        <tr>
            <td class="fw-semibold"><c:out value="${e.name}"/><br><small class="text-muted">/event/${e.slug}</small></td>
            <td><c:out value="${e.dateDisplay}"/></td>
            <td><span class="badge bg-${e.status == 'PUBLISHED' ? 'success' : (e.status == 'DRAFT' ? 'secondary' : (e.status == 'CLOSED' ? 'warning' : 'danger'))}">${e.status}</span>
                <c:if test="${e.takenDown}"><span class="badge bg-dark">Taken down</span></c:if></td>
            <td class="text-end"><a class="btn btn-sm btn-outline-primary" href="${ctx}/org/events/${e.id}">Manage</a></td>
        </tr>
    </c:forEach>
    <c:if test="${empty events}"><tr><td colspan="4" class="text-center text-muted py-4">You have not created any events yet.</td></tr></c:if>
    </tbody></table></div></div>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
