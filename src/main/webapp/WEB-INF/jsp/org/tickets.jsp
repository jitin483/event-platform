<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"><jsp:param name="title" value="Tickets"/></jsp:include>
<c:set var="base" value="${ctx}/org/events/${event.id}"/>
<div class="d-flex justify-content-between align-items-center mb-3">
    <h3 class="mb-0">Tickets &amp; capacity <small class="text-muted fs-6">- <c:out value="${event.name}"/></small></h3>
    <a href="${base}" class="btn btn-outline-secondary">Back</a>
</div>

<div class="card mb-4"><div class="card-header bg-white fw-semibold">Registration window &amp; limit</div><div class="card-body">
<form method="post" action="${base}/tickets/settings">
    <jsp:include page="/WEB-INF/jsp/common/csrf.jsp"/>
    <div class="row g-3">
        <div class="col-md-4"><label class="form-label">Maximum registrations (empty = unlimited)</label><input type="number" min="1" name="maxRegistrations" class="form-control" value="${event.maxRegistrations}"></div>
        <div class="col-md-4"><label class="form-label">Registration starts</label><input type="date" name="registrationStart" class="form-control" value="${event.registrationStart}"></div>
        <div class="col-md-4"><label class="form-label">Registration ends (inclusive)</label><input type="date" name="registrationEnd" class="form-control" value="${event.registrationEnd}"></div>
    </div>
    <button class="btn btn-primary mt-3">Save settings</button>
    <span class="text-muted ms-2 small">${totalRegistrations} registrations so far</span>
</form></div></div>

<div class="card mb-4"><div class="card-header bg-white fw-semibold">Ticket categories</div>
<div class="table-responsive"><table class="table align-middle mb-0">
    <thead><tr><th>Name</th><th style="width:150px">Quantity</th><th>Booked</th><th>Remaining</th><th class="text-end">Actions</th></tr></thead>
    <tbody>
    <c:forEach var="t" items="${tickets}">
        <tr>
            <form method="post" action="${base}/tickets/${t.id}" id="tf${t.id}"></form>
            <td><input form="tf${t.id}" name="name" class="form-control form-control-sm" maxlength="100" required value="<c:out value='${t.name}'/>"></td>
            <td><input form="tf${t.id}" type="number" min="1" name="quantity" class="form-control form-control-sm" required value="${t.quantity}"></td>
            <td>${t.sold}</td><td>${t.remaining}</td>
            <td class="text-end">
                <input form="tf${t.id}" type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <button form="tf${t.id}" class="btn btn-sm btn-primary">Save</button>
                <button form="tf${t.id}" formaction="${base}/tickets/${t.id}/delete" class="btn btn-sm btn-outline-danger" onclick="return confirm('Delete this category?');">Delete</button>
            </td>
        </tr>
    </c:forEach>
    <c:if test="${empty tickets}"><tr><td colspan="5" class="text-center text-muted py-3">No ticket categories. Add at least one before publishing.</td></tr></c:if>
    </tbody></table></div></div>

<div class="card"><div class="card-header bg-white fw-semibold">Add category</div><div class="card-body">
<form method="post" action="${base}/tickets" class="row g-2">
    <jsp:include page="/WEB-INF/jsp/common/csrf.jsp"/>
    <div class="col-md-6"><input name="name" class="form-control" placeholder="e.g. Student Pass" maxlength="100" required></div>
    <div class="col-md-3"><input type="number" min="1" name="quantity" class="form-control" placeholder="Quantity" required></div>
    <div class="col-md-3"><button class="btn btn-success w-100">Add</button></div>
</form></div></div>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
