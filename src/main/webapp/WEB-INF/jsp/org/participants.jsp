<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"><jsp:param name="title" value="Participants"/></jsp:include>
<c:set var="base" value="${ctx}/org/events/${event.id}"/>
<div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
    <h3 class="mb-0">Participants <small class="text-muted fs-6">- <c:out value="${event.name}"/></small></h3>
    <div class="d-flex gap-2">
        <c:url var="exportUrl" value="/org/events/${event.id}/participants/export">
            <c:param name="q" value="${param.q}"/><c:param name="ticket" value="${param.ticket}"/>
            <c:param name="from" value="${param.from}"/><c:param name="to" value="${param.to}"/>
        </c:url>
        <a href="${exportUrl}" class="btn btn-success">Export CSV</a><a href="${base}" class="btn btn-outline-secondary">Back</a>
    </div>
</div>
<form method="get" class="card card-body mb-3">
    <div class="row g-2 align-items-end">
        <div class="col-md-4"><label class="form-label small">Search name, email or phone</label><input name="q" class="form-control" value="<c:out value='${param.q}'/>"></div>
        <div class="col-md-3"><label class="form-label small">Ticket category</label>
            <select name="ticket" class="form-select"><option value="">All</option>
                <c:forEach var="t" items="${event.ticketCategories}"><option value="${t.id}" ${param.ticket == t.id.toString() ? 'selected' : ''}><c:out value="${t.name}"/></option></c:forEach></select></div>
        <div class="col-md-2"><label class="form-label small">From</label><input type="date" name="from" class="form-control" value="<c:out value='${param.from}'/>"></div>
        <div class="col-md-2"><label class="form-label small">To</label><input type="date" name="to" class="form-control" value="<c:out value='${param.to}'/>"></div>
        <div class="col-md-1"><button class="btn btn-primary w-100">Go</button></div>
    </div>
</form>
<div class="card"><div class="table-responsive"><table class="table table-hover align-middle mb-0">
    <thead><tr><th>ID</th><th>Name</th><th>Email</th><th>Phone</th><th>Ticket</th><th>Registered</th><th></th></tr></thead>
    <tbody>
    <c:forEach var="r" items="${registrations}">
        <tr><td><code>${r.registrationCode}</code></td><td><c:out value="${r.participantName}"/></td><td><c:out value="${r.participantEmail}"/></td>
            <td><c:out value="${r.participantPhone}"/></td><td><c:out value="${r.ticketCategory.name}"/></td><td>${r.createdDisplay}</td>
            <td><a class="btn btn-sm btn-outline-primary" href="${base}/participants/${r.id}">Details</a></td></tr>
    </c:forEach>
    <c:if test="${empty registrations}"><tr><td colspan="7" class="text-center text-muted py-4">No participants match.</td></tr></c:if>
    </tbody></table></div>
    <div class="card-footer bg-white small text-muted">${registrations.size()} result(s)</div></div>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
