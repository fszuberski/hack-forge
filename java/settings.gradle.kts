rootProject.name = "hack-forge-java"
include("bookstore")
include("wc")
include("grind")
include("urlshortener")
include("multithreading")
include("interview-rate-limiter")
include("interview-money-transfer")
include("interview-multithreading-ticket-office")
include("interview-multithreading-room-booking")
include("interview-multithreading-load-balancer")
include("interview-multithreading-url-pool")
include("interview-multithreading-account-ledger")
include("interview-multithreading-ttl-cache")
include("interview-multithreading-event-inbox")
include("interview-multithreading-fx-quotes")
include("interview-multithreading-auction")
include("interview-multithreading-rate-limiter")
include("interview-multithreading-card-holds")
include("interview-multithreading-payout-batches")
include("interview-multithreading-merchant-rankings")
include("interview-multithreading-price-alerts")
include("interview-multithreading-statement-feed")
include("interview-ai-verification-webhooks")
include("interview-ai-check-planner")
include("interview-ai-document-prefill")
include("interview-ai-review-decisions")
include("interview-ai-provider-reconciliation")
include("interview-ai-partner-permissions")
include("interview-ai-screening-retries")
include("interview-ai-agreement-signing")
include("interview-ai-crm-sync")
include("interview-ai-screening-evaluation")
include("interview-ai-ownership-trace")
include("interview-ai-review-clock")
include("interview-ai-case-dispatch")
include("interview-ai-evidence-matching")
include("interview-ai-provider-invoice")
include("interview-ai-boot-intake")
include("interview-ai-boot-callbacks")
include("interview-ai-boot-checklist")
include("interview-ai-boot-claims")
include("interview-ai-boot-screening")
include("interview-ai-boot-search")
include("interview-ai-boot-owners")
include("interview-ai-boot-invites")
include("interview-ai-boot-outbox")
include("interview-ai-boot-imports")
include("interview-ai-boot-cinema")
include("interview-ai-boot-lockers")
include("interview-ai-boot-courts")
include("interview-ai-boot-workshops")
include("interview-ai-boot-cabins")
include("interview-ai-boot-partner-hub")
include("interview-ai-boot-venue-ops")

dependencyResolutionManagement {
    versionCatalogs {
        create("libs") {
            val commonsCodecVersion = "1.16.1"
            val commonsLangVersion = "3.14.0"
            val mockitoVersion = "5.24.0"
            val junitVersion = "5.10.2"
            val junitPlatformVersion = "1.10.2"
            val lombokVersion = "1.18.48"

            library("commons-codec", "commons-codec:commons-codec:$commonsCodecVersion")
            library("commons-lang3", "org.apache.commons:commons-lang3:$commonsLangVersion")

            library("lombok", "org.projectlombok:lombok:$lombokVersion")

            library("mockito", "org.mockito:mockito-core:$mockitoVersion")

            library("junit5-api", "org.junit.jupiter:junit-jupiter-api:$junitVersion")
            library("junit5-engine", "org.junit.jupiter:junit-jupiter-engine:$junitVersion")
            library("junit5-params", "org.junit.jupiter:junit-jupiter-params:$junitVersion")
            library("junit-platform-launcher", "org.junit.platform:junit-platform-launcher:$junitPlatformVersion")
            bundle("junit5", listOf("junit5-api", "junit5-engine", "junit5-params"))
        }
    }
}
