<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"><jsp:param name="title" value="${pageTitle}"/></jsp:include>
<h3 class="mb-3"><c:out value="${pageTitle}"/></h3>
<div class="card"><div class="card-body p-4">
<form:form modelAttribute="eventForm" action="${ctx}${formAction}" method="post" enctype="multipart/form-data">
    <h5>Basic details</h5>
    <div class="row">
        <div class="col-md-8 mb-3"><label class="form-label">Event name *</label><form:input path="name" cssClass="form-control"/><form:errors path="name" cssClass="text-danger small"/></div>
        <div class="col-md-4 mb-3"><label class="form-label">Category *</label>
            <form:input path="category" cssClass="form-control" list="cats"/>
            <datalist id="cats"><option value="Conference"><option value="Workshop"><option value="Hackathon"><option value="Meetup"><option value="Webinar"><option value="Cultural"><option value="Sports"></datalist>
            <form:errors path="category" cssClass="text-danger small"/></div>
    </div>
    <div class="mb-3"><label class="form-label">Description *</label><form:textarea path="description" rows="4" cssClass="form-control"/><form:errors path="description" cssClass="text-danger small"/></div>
    <div class="row">
        <div class="col-md-4 mb-3"><label class="form-label">Date *</label><form:input path="eventDate" type="date" cssClass="form-control"/><form:errors path="eventDate" cssClass="text-danger small"/></div>
        <div class="col-md-4 mb-3"><label class="form-label">Start time *</label><form:input path="startTime" type="time" cssClass="form-control"/><form:errors path="startTime" cssClass="text-danger small"/></div>
        <div class="col-md-4 mb-3"><label class="form-label">End time *</label><form:input path="endTime" type="time" cssClass="form-control"/><form:errors path="endTime" cssClass="text-danger small"/></div>
    </div>
    <div class="form-check form-switch mb-2"><form:checkbox path="online" cssClass="form-check-input" id="online"/><label class="form-check-label" for="online">This is an online event</label></div>
    <div class="mb-3"><label class="form-label">Venue / location (or meeting link for online) *</label><form:input path="venue" cssClass="form-control"/><form:errors path="venue" cssClass="text-danger small"/></div>

    <h5 class="mt-4">Organizer &amp; contact</h5>
    <div class="row">
        <div class="col-md-4 mb-3"><label class="form-label">Organizer name *</label><form:input path="organizerName" cssClass="form-control"/><form:errors path="organizerName" cssClass="text-danger small"/></div>
        <div class="col-md-4 mb-3"><label class="form-label">Contact email *</label><form:input path="contactEmail" type="email" cssClass="form-control"/><form:errors path="contactEmail" cssClass="text-danger small"/></div>
        <div class="col-md-4 mb-3"><label class="form-label">Contact phone</label><form:input path="contactPhone" type="tel" cssClass="form-control"/><form:errors path="contactPhone" cssClass="text-danger small"/></div>
    </div>

    <h5 class="mt-4">Media</h5>
    <div class="row">
        <div class="col-md-6 mb-3"><label class="form-label">Event banner</label><input type="file" name="banner" accept="image/*" class="form-control">
            <c:if test="${not empty event.bannerPath}"><img class="thumb mt-2" src="${ctx}/uploads/${event.bannerPath}" alt="banner"></c:if></div>
        <div class="col-md-6 mb-3"><label class="form-label">Event logo</label><input type="file" name="logo" accept="image/*" class="form-control">
            <c:if test="${not empty event.logoPath}"><img class="thumb mt-2" src="${ctx}/uploads/${event.logoPath}" alt="logo"></c:if></div>
    </div>
    <div class="d-flex gap-2"><button class="btn btn-primary">Save &amp; continue</button><a class="btn btn-outline-secondary" href="${ctx}/org/events">Cancel</a></div>
</form:form>
</div></div>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
