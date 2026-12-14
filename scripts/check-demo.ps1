# Read-only check for the Docker Desktop demo. No database writes.
[CmdletBinding()]
param(
    [ValidateRange(1, 600)]
    [int] $TimeoutSeconds = 120
)

$ErrorActionPreference = 'Stop'
$gateway = 'http://127.0.0.1:8080/api'
$deadline = [DateTime]::UtcNow.AddSeconds($TimeoutSeconds)

function Get-BloodLinkJson([string] $Uri) {
    Invoke-RestMethod -Uri $Uri -Headers @{ Accept = 'application/json' } -TimeoutSec 8
}

Write-Host 'Checking configuration, registration and gateway routes...'
do {
    try {
        $registry = Get-BloodLinkJson 'http://127.0.0.1:8761/eureka/apps'
        $active = $registry.applications.application | Where-Object { $_.instance.status -contains 'UP' }
        foreach ($service in 'api-gateway', 'inventory-service', 'request-service') {
            if ($active.name -notcontains $service) {
                throw "Waiting for $service to register with Eureka."
            }
            $config = Get-BloodLinkJson "http://127.0.0.1:8888/$service/default"
            if (-not ($config.propertySources.name -like "*/$service.yml")) {
                throw "Missing configuration for $service."
            }
        }

        $units = Get-BloodLinkJson "$gateway/inventory/units"
        $requests = Get-BloodLinkJson "$gateway/requests"
        $stock = Get-BloodLinkJson "$gateway/inventory/availability?bloodGroup=O_NEG&component=RED_CELLS"
        if ($null -eq $stock.availableUnits) { throw 'Inventory did not return a stock count.' }

        if ($requests.Count -gt 0) {
            $first = $requests[0]
            $live = Get-BloodLinkJson "$gateway/requests/$($first.id)/availability"
            if ($live.requestId -ne $first.id -or $live.inventory.bloodGroup -ne $first.bloodGroup -or
                $live.inventory.component -ne $first.component -or $null -eq $live.availableUnits) {
                throw 'The live stock response does not match the request.'
            }
            Write-Host 'PASS  Request Service retrieved stock from Inventory Service.'
        } else {
            Write-Host 'SKIP  Live request check requires an existing request.'
        }
        Write-Host 'PASS  Config Server, Eureka and both gateway routes responded.'
        Write-Host "Found $($units.Count) units and $($requests.Count) requests."
        return
    } catch {
        $lastError = $_.Exception.Message
        if ([DateTime]::UtcNow -ge $deadline) { break }
        Start-Sleep -Seconds 3
    }
} while ([DateTime]::UtcNow -lt $deadline)

throw "BloodLink did not become ready. Last error: $lastError"
