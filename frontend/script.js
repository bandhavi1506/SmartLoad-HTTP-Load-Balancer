async function updateDashboard() {

    try {

        const statsResponse = await fetch("/api/stats");
        const stats = await statsResponse.json();

        const healthResponse = await fetch("/api/health");
        const health = await healthResponse.json();

        document.getElementById("totalRequests").textContent =
            stats.totalRequests;

        document.getElementById("countA").textContent = stats.serverA;
        document.getElementById("countB").textContent = stats.serverB;
        document.getElementById("countC").textContent = stats.serverC;

        let active = 0;

        const servers = [
            { name: "A", status: health.serverA },
            { name: "B", status: health.serverB },
            { name: "C", status: health.serverC }
        ];

        servers.forEach(server => {

            const element = document.getElementById(
                "status" + server.name
            );

            element.textContent = server.status;
            element.className =
                server.status === "ONLINE" ? "online" : "offline";

            if (server.status === "ONLINE") {
                active++;
            }
        });

        document.getElementById("activeServers").textContent =
            active + " / 3";

        document.getElementById("systemStatus").textContent =
            active > 0 ? "Load Balancer Active" : "All Servers Offline";

    } catch (error) {

        document.getElementById("systemStatus").textContent =
            "Connection Error";

        addLog("Unable to connect to Load Balancer.");
    }
}

function addLog(message) {

    const log = document.getElementById("activityLog");

    const entry = document.createElement("p");

    entry.textContent =
        new Date().toLocaleTimeString() + " - " + message;

    log.prepend(entry);
}

async function sendTestRequest() {

    const button = document.getElementById("testButton");

    button.disabled = true;

    document.getElementById("responseMessage").textContent =
        "Sending request...";

    try {

        const response = await fetch("/api/request");

        const result = await response.text();

        document.getElementById("responseMessage").textContent =
            "Response: " + result;

        addLog("Request handled by " + result);

        await updateDashboard();

    } catch (error) {

        document.getElementById("responseMessage").textContent =
            "Request failed.";

        addLog("Test request failed.");

    } finally {

        button.disabled = false;
    }
}

document.getElementById("testButton")
    .addEventListener("click", sendTestRequest);

updateDashboard();

setInterval(updateDashboard, 3000);

