<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"><jsp:param name="title" value="Registration confirmed"/></jsp:include>
<div class="row justify-content-center">
    <div class="col-lg-6">
        <div class="card text-center"><div class="card-body p-4">
            <div class="display-4 text-success">&#10004;</div>
            <h3 class="mb-1">You're registered!</h3>
            <p class="text-muted">A confirmation email is on its way to <strong><c:out value="${registration.participantEmail}"/></strong>.</p>
            <hr>
            <h5><c:out value="${event.name}"/></h5>
            <p class="mb-1"><c:out value="${event.dateDisplay}"/> &middot; <c:out value="${event.timeDisplay}"/></p>
            <p class="text-muted"><c:out value="${event.venue}"/></p>
            <div class="bg-light rounded p-3 mb-3">
                <div class="small text-muted">Registration ID</div>
                <div class="fs-3 fw-bold"><code>${registration.registrationCode}</code></div>
                <div class="small">Ticket: <c:out value="${registration.ticketCategory.name}"/> &middot; <c:out value="${registration.participantName}"/></div>
            </div>
            <img src="${ctx}/event/${event.slug}/ticket/${registration.registrationCode}/qr" alt="Ticket QR code" width="200" height="200" class="mb-3">
            <div class="d-flex gap-2 justify-content-center">
                <button class="btn btn-primary" onclick="window.print()">Print / save ticket</button>
                <a class="btn btn-outline-secondary" href="${ctx}/event/${event.slug}">Back to event</a>
            </div>
        </div></div>
    </div>
</div>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
