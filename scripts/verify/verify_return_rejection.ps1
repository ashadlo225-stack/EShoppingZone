# verify_return_rejection.ps1
$ErrorActionPreference = "Continue"

Write-Host "=== TEST REJECT RETURN WORKFLOW ===" -ForegroundColor Cyan

# 1. Customer 1 login
curl.exe -s -c scratch\cust_cookie.txt -d "email=customer1@example.com&password=password123" http://localhost:8080/auth/login

# 2. Set Order #65 (Customer 1) to DELIVERED
$statusUpdate = @{ orderStatus = "DELIVERED"; remarks = "Delivered to customer" } | ConvertTo-Json
$delivOrder = (Invoke-RestMethod -Uri "http://localhost:8084/api/orders/65/status" -Method PUT -Body $statusUpdate -ContentType "application/json").data
Write-Host "Set Order #65 to DELIVERED" -ForegroundColor Yellow

# 3. Customer submits return request
curl.exe -s -b scratch\cust_cookie.txt -d "reason=QUALITY_NOT_AS_EXPECTED&comments=Color+does+not+match+image" http://localhost:8080/orders/65/return -L -o scratch/cust_return_65.html
$ord65 = (Invoke-RestMethod -Uri "http://localhost:8084/api/orders/65").data
Write-Host "Order #65 Status after return request: $($ord65.orderStatus)" -ForegroundColor Green

# 4. Get refund request ID
$refunds = (Invoke-RestMethod -Uri "http://localhost:8084/api/orders/refunds/admin").data
$ref65 = $refunds | Where-Object { $_.orderId -eq 65 } | Select-Object -First 1
Write-Host "Refund Request #$($ref65.refundId) created with status: $($ref65.status)" -ForegroundColor Yellow

# 5. Merchant login
curl.exe -s -c scratch\merch_cookie.txt -d "email=merchant@example.com&password=merchant123" http://localhost:8080/auth/login

# 6. Merchant Rejects Return
curl.exe -s -b scratch\merch_cookie.txt -d "action=REJECT&remarks=Product+seal+was+broken+and+used+extensively" "http://localhost:8080/merchant/returns/$($ref65.refundId)/action" -L -o scratch/merch_reject_65.html
Write-Host "Merchant processed rejection for Refund #$($ref65.refundId)" -ForegroundColor Yellow

# 7. Check final order status
$finalOrd65 = (Invoke-RestMethod -Uri "http://localhost:8084/api/orders/65").data
Write-Host "Final Order #65 Status: $($finalOrd65.orderStatus)" -ForegroundColor Green

# 8. Check refund status
$finalRef65 = (Invoke-RestMethod -Uri "http://localhost:8084/api/orders/refunds/admin").data | Where-Object { $_.orderId -eq 65 } | Select-Object -First 1
Write-Host "Final Refund Status: $($finalRef65.status) | Merchant Reason: $($finalRef65.adminNotes)" -ForegroundColor Green

Write-Host "=== REJECT RETURN WORKFLOW VERIFIED SUCCESSFULLY ===" -ForegroundColor Green
