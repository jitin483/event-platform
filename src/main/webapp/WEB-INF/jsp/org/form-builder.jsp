<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/jsp/common/header.jsp"><jsp:param name="title" value="Registration form builder"/></jsp:include>
<c:set var="base" value="${ctx}/org/events/${event.id}"/>
<div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
    <h3 class="mb-0">Registration form <small class="text-muted fs-6">- <c:out value="${event.name}"/></small></h3>
    <div class="d-flex gap-2"><a href="${base}/preview" target="_blank" class="btn btn-outline-primary">Preview</a><a href="${base}" class="btn btn-outline-secondary">Back</a></div>
</div>

<c:forEach var="f" items="${event.formFields}" varStatus="st">
<form method="post" action="${base}/form/fields/${f.id}" class="card mb-3">
    <div class="card-body">
        <jsp:include page="/WEB-INF/jsp/common/csrf.jsp"/>
        <div class="row g-2 align-items-end">
            <div class="col-md-5"><label class="form-label small">Label <span class="badge bg-info text-dark">${f.fieldType.label}</span></label>
                <input name="label" class="form-control" maxlength="100" required value="<c:out value='${f.label}'/>"></div>
            <div class="col-md-2"><div class="form-check"><input class="form-check-input" type="checkbox" name="required" value="true" id="req${f.id}" ${f.required ? 'checked' : ''} ${f.protectedField ? 'disabled' : ''}>
                <label class="form-check-label" for="req${f.id}">Mandatory</label></div></div>
            <c:if test="${f.fieldType == 'TEXT' || f.fieldType == 'TEXTAREA' || f.fieldType == 'NUMBER'}">
                <div class="col-md-2"><label class="form-label small">${f.fieldType == 'NUMBER' ? 'Min value' : 'Min length'}</label><input type="number" name="minRule" class="form-control" value="${f.minRule}"></div>
                <div class="col-md-2"><label class="form-label small">${f.fieldType == 'NUMBER' ? 'Max value' : 'Max length'}</label><input type="number" name="maxRule" class="form-control" value="${f.maxRule}"></div>
            </c:if>
        </div>
        <c:if test="${f.fieldType.choice}">
            <div class="mt-2"><label class="form-label small">Options (one per line)</label><textarea name="options" rows="3" class="form-control"><c:out value="${f.options}"/></textarea></div>
        </c:if>
        <div class="d-flex flex-wrap gap-2 mt-3">
            <button class="btn btn-sm btn-primary">Save</button>
            <button class="btn btn-sm btn-outline-secondary" formaction="${base}/form/fields/${f.id}/move?dir=up" ${st.first ? 'disabled' : ''}>&uarr;</button>
            <button class="btn btn-sm btn-outline-secondary" formaction="${base}/form/fields/${f.id}/move?dir=down" ${st.last ? 'disabled' : ''}>&darr;</button>
            <c:if test="${not f.protectedField}">
                <button class="btn btn-sm btn-outline-danger ms-auto" formaction="${base}/form/fields/${f.id}/delete" onclick="return confirm('Remove this field?');">Remove</button>
            </c:if>
        </div>
    </div>
</form>
</c:forEach>

<div class="card mb-3"><div class="card-header bg-white fw-semibold">Quick add common fields</div><div class="card-body">
    <form method="post" action="${base}/form/presets" class="d-flex flex-wrap gap-2">
        <jsp:include page="/WEB-INF/jsp/common/csrf.jsp"/>
        <button name="preset" value="college" class="btn btn-sm btn-outline-primary">College / University</button>
        <button name="preset" value="course" class="btn btn-sm btn-outline-primary">Course / Branch</button>
        <button name="preset" value="year" class="btn btn-sm btn-outline-primary">Year of study</button>
        <button name="preset" value="company" class="btn btn-sm btn-outline-primary">Company</button>
        <button name="preset" value="designation" class="btn btn-sm btn-outline-primary">Designation</button>
        <button name="preset" value="age" class="btn btn-sm btn-outline-primary">Age</button>
        <button name="preset" value="gender" class="btn btn-sm btn-outline-primary">Gender</button>
        <button name="preset" value="address" class="btn btn-sm btn-outline-primary">Address</button>
    </form></div></div>

<div class="card"><div class="card-header bg-white fw-semibold">Add a custom field</div><div class="card-body">
<form method="post" action="${base}/form/fields">
    <jsp:include page="/WEB-INF/jsp/common/csrf.jsp"/>
    <div class="row g-2">
        <div class="col-md-5"><label class="form-label">Label *</label><input name="label" class="form-control" maxlength="100" required></div>
        <div class="col-md-3"><label class="form-label">Type</label>
            <select name="fieldType" class="form-select"><c:forEach var="t" items="${fieldTypes}"><option value="${t}">${t.label}</option></c:forEach></select></div>
        <div class="col-md-2"><label class="form-label">Min</label><input type="number" name="minRule" class="form-control" placeholder="optional"></div>
        <div class="col-md-2"><label class="form-label">Max</label><input type="number" name="maxRule" class="form-control" placeholder="optional"></div>
    </div>
    <div class="mt-2"><label class="form-label">Options (for dropdown / radio / checkbox - one per line)</label><textarea name="options" rows="3" class="form-control"></textarea></div>
    <div class="form-check my-2"><input class="form-check-input" type="checkbox" name="required" value="true" id="newReq"><label class="form-check-label" for="newReq">Mandatory</label></div>
    <button class="btn btn-success">Add field</button>
    <div class="form-text">Min/Max = length for text fields, value range for number fields.</div>
</form></div></div>
<jsp:include page="/WEB-INF/jsp/common/footer.jsp"/>
