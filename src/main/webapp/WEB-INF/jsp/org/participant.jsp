<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"><jsp:param name="title" value="Participant"/></jsp:include>
<div class="d-flex justify-content-between align-items-center mb-3">
    <h3 class="mb-0">Participant <code>${registration.registrationCode}</code></h3>
    <a href="${ctx}/org/events/${event.id}/participants" class="btn btn-outline-secondary">Back</a>
</div>
<div class="card"><div class="card-body">
    <dl class="row mb-0">
        <dt class="col-sm-3">Event</dt><dd class="col-sm-9"><c:out value="${event.name}"/></dd>
        <dt class="col-sm-3">Ticket category</dt><dd class="col-sm-9"><c:out value="${registration.ticketCategory.name}"/></dd>
        <dt class="col-sm-3">Registered at</dt><dd class="col-sm-9">${registration.createdDisplay}</dd>
        <c:forEach var="a" items="${registration.answers}">
            <dt class="col-sm-3"><c:out value="${a.fieldLabel}"/></dt><dd class="col-sm-9 pre-line"><c:out value="${a.answerValue}"/></dd>
        </c:forEach>
    </dl>
</div></div>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
