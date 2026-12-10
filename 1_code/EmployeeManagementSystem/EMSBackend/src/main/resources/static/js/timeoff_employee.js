
// Employee Time-Off Requests (UC-3)
// Employee identity is determined by the authenticated server session.

document.addEventListener("DOMContentLoaded", async function () {

    if (!(await requireAuth())) return;

    displayCurrentUser();
    configureRoleNavigation();

    document.getElementById("submitRequestBtn")
        .addEventListener("click", submitRequest);

    document.getElementById("refreshBtn")
        .addEventListener("click", loadRequests);

    await loadRequests();
});

function configureRoleNavigation() {

    document.getElementById("employeeDirectoryLink").hidden =
        !hasRole("MANAGER", "HR_ADMIN", "SYS_ADMIN");

    document.getElementById("managerApprovalsLink").hidden =
        !hasRole("MANAGER", "HR_ADMIN");

    document.getElementById("timeOffReportLink").hidden =
        !hasRole("HR_ADMIN");

    document.getElementById("onboardingLink").hidden =
        !hasRole("HR_ADMIN", "SYS_ADMIN");

    document.getElementById("userAccessLink").hidden =
        !hasRole("HR_ADMIN", "SYS_ADMIN");
}

async function submitRequest() {

    const leaveType = document.getElementById("leaveType").value;
    const startDate = document.getElementById("startDate").value;
    const endDate = document.getElementById("endDate").value;
    const reason = document.getElementById("reason").value.trim();

    if (!leaveType || !startDate || !endDate) {
        showMessage(
            "Please complete all required fields.",
            "error"
        );
        return;
    }

    if (endDate < startDate) {
        showMessage(
            "End date cannot be before start date.",
            "error"
        );
        return;
    }

    const request = {
        leaveType: leaveType,
        startDate: startDate,
        endDate: endDate,
        reason: reason
    };

    try {
        await apiRequest("/timeoff", "POST", request);

        showMessage(
            "Time-off request submitted successfully.",
            "success"
        );

        document.getElementById("leaveType").value = "";
        document.getElementById("startDate").value = "";
        document.getElementById("endDate").value = "";
        document.getElementById("reason").value = "";

        await loadRequests();

    } catch (error) {
        showMessage(
            "Could not submit time-off request: " + error.message,
            "error"
        );
    }
}

async function loadRequests() {

    const body = document.getElementById("requestsBody");

    try {
        const requests = await apiRequest("/timeoff/mine");

        body.replaceChildren();

        if (!requests || requests.length === 0) {
            document.getElementById("requestsTable").style.display = "none";
            document.getElementById("emptyMessage").style.display = "block";
            return;
        }

        document.getElementById("requestsTable").style.display = "";
        document.getElementById("emptyMessage").style.display = "none";

        requests.forEach(function (request) {

            const row = document.createElement("tr");

            addCell(row, request.id);
            addCell(row, request.leaveType);
            addCell(row, request.startDate);
            addCell(row, request.endDate);
            addCell(row, request.daysRequested);
            addCell(row, request.status);

            body.appendChild(row);
        });

    } catch (error) {
        body.replaceChildren();

        showMessage(
            "Could not load time-off requests: " + error.message,
            "error"
        );
    }
}

function addCell(row, value) {
    const cell = document.createElement("td");
    cell.textContent = value ?? "";
    row.appendChild(cell);
}

function showMessage(message, type) {
    const statusMessage = document.getElementById("statusMessage");

    statusMessage.textContent = message;
    statusMessage.className = type;
    statusMessage.style.display = "block";
}
