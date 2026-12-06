rootProject.name = "outingco-backend"

include("common")
listOf("identity", "client", "venue", "outing", "transport", "notification").forEach {
    include("services:$it-service")
}
