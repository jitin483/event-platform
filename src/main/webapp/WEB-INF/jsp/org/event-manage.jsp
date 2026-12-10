<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"><jsp:param name="title" value="Manage event"/></jsp:include>
<c:set var="base" value="${ctx}/org/events/${event.id}"/>
<div class="d-flex flex-wrap justify-content-between align-items-start gap-2 mb-3">
    <div>
        <h3 class="mb-1"><c:out value="${event.name}"/>
            <span class="badge bg-${event.status == 'PUBLISHED' ? 'success' : (event.status == 'DRAFT' ? 'secondary' : (event.status == 'CLOSED' ? 'warning' : 'danger'))} fs-6">${event.status}</span>
            <c:if test="${event.takenDown}"><span class="badge bg-dark fs-6">Taken down by admin</span></c:if></h3>
        <div class="text-muted"><c:out value="${event.dateDisplay}"/> &middot; <c:out value="${event.timeDisplay}"/> &middot; <c:out value="${event.venue}"/></div>
        <c:if test="${event.status != 'DRAFT'}"><div class="mt-1">Public link: <a href="${publicUrl}" target="_blank"><c:out value="${publicUrl}"/></a></div></c:if>
    </div>
    <a href="${base}/edit" class="btn btn-outline-primary">Edit details</a>
</div>

<div class="card mb-4"><div class="card-body">
    <h6 class="text-muted">Setup steps</h6>
    <div class="d-flex flex-wrap gap-2">
        <a class="btn btn-outline-secondary" href="${base}/edit">1. Details</a>
        <a class="btn btn-outline-secondary" href="${base}/landing">2. Landing page</a>
        <a class="btn btn-outline-secondary" href="${base}/form">3. Registration form</a>
        <a class="btn btn-outline-secondary" href="${base}/tickets">4. Tickets &amp; capacity</a>
        <a class="btn btn-outline-secondary" href="${base}/preview" target="_blank">5. Preview</a>
        <a class="btn btn-outline-secondary" href="${base}/participants">Participants</a>
    </div>
</div></div>

<div class="row g-3 mb-4">
    <div class="col-md-4"><div class="card stat-card"><div class="card-body"><div class="text-muted">Total registrations</div><div class="display-6">${totalRegistrations}</div></div></div></div>
    <div class="col-md-4"><div class="card stat-card"><div class="card-body"><div class="text-muted">Seats remaining (event limit)</div>
        <div class="display-6"><c:choose><c:when test="${totalRemaining == null}">&infin;</c:when><c:otherwise>${totalRemaining}</c:otherwise></c:choose></div></div></div></div>
    <div class="col-md-4"><div class="card stat-card"><div class="card-body"><div class="text-muted">Ticket categories</div><div class="display-6">${tickets.size()}</div></div></div></div>
</div>

<div class="card mb-4"><div class="card-header bg-white fw-semibold">Registrations per ticket category</div>
<div class="table-responsive"><table class="table mb-0 align-middle">
    <thead><tr><th>Category</th><th>Registered</th><th>Capacity</th><th>Remaining</th></tr></thead>
    <tbody>
    <c:forEach var="t" items="${tickets}">
        <tr><td><c:out value="${t.name}"/></td><td>${t.sold}</td><td>${t.quantity}</td><td>${t.remaining}</td></tr>
    </c:forEach>
    </tbody></table></div></div>

<div class="card"><div class="card-header bg-white fw-semibold">Event actions</div><div class="card-body d-flex flex-wrap gap-2">
    <c:if test="${event.status == 'DRAFT' || event.status == 'CANCELLED'}">
        <form method="post" action="${base}/status"><jsp:include page="/WEB-INF/jsp/common/csrf.jsp"/><input type="hidden" name="action" value="publish"><button class="btn btn-success">Publish</button></form>
    </c:if>
    <c:if test="${event.status == 'PUBLISHED'}">
        <form method="post" action="${base}/status"><jsp:include page="/WEB-INF/jsp/common/csrf.jsp"/><input type="hidden" name="action" value="close"><button class="btn btn-warning">Close registrations</button></form>
    </c:if>
    <c:if test="${event.status == 'CLOSED'}">
        <form method="post" action="${base}/status"><jsp:include page="/WEB-INF/jsp/common/csrf.jsp"/><input type="hidden" name="action" value="reopen"><button class="btn btn-success">Reopen registrations</button></form>
    </c:if>
    <c:if test="${event.status == 'PUBLISHED' || event.status == 'CLOSED'}">
        <form method="post" action="${base}/status"><jsp:include page="/WEB-INF/jsp/common/csrf.jsp"/><input type="hidden" name="action" value="unpublish"><button class="btn btn-outline-secondary">Unpublish</button></form>
    </c:if>
    <c:if test="${event.status != 'CANCELLED'}">
        <form method="post" action="${base}/status" onsubmit="return confirm('Cancel this event? The public page will show it as cancelled.');"><jsp:include page="/WEB-INF/jsp/common/csrf.jsp"/><input type="hidden" name="action" value="cancel"><button class="btn btn-outline-danger">Cancel event</button></form>
    </c:if>
    <form method="post" action="${base}/delete" onsubmit="return confirm('Delete this event and ALL its registrations permanently?');"><jsp:include page="/WEB-INF/jsp/common/csrf.jsp"/><button class="btn btn-danger">Delete event</button></form>
</div></div>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
