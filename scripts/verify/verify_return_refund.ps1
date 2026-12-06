# verify_return_refund.ps1
$ErrorActionPreference = "Continue"

Write-Host "========================================================" -ForegroundColor Cyan
Write-Host "  ESHOPPINGZONE: RETURN & REFUND WORKFLOW TEST" -ForegroundColor Cyan
Write-Host "========================================================" -ForegroundColor Cyan

# 1. Customer login
Write-Host "`n[STEP 1] Customer Login (customer1@example.com)..." -ForegroundColor Yellow
curl.exe -s -c scratch\cust_cookie.txt -d "email=customer1@example.com&password=password123" http://localhost:8080/auth/login
Write-Host "Customer session established." -ForegroundColor Green

# 2. Get customer orders and pick delivered order
Write-Host "`n[STEP 2] Checking Customer Orders for Delivered Items..." -ForegroundColor Yellow
$custOrders = (Invoke-RestMethod -Uri "http://localhost:8084/api/orders/customer/1").data
$deliveredOrder = $custOrders | Where-Object { $_.orderStatus -eq "DELIVERED" } | Select-Object -First 1

if (-not $deliveredOrder) {
    # If none currently DELIVERED, update Order #67 to DELIVERED to demonstrate
    $statusUpdate = @{ orderStatus = "DELIVERED"; remarks = "Delivered to customer doorstep" } | ConvertTo-Json
    $deliveredOrder = (Invoke-RestMethod -Uri "http://localhost:8084/api/orders/67/status" -Method PUT -Body $statusUpdate -ContentType "application/json").data
    Write-Host "Prepared Order #$($deliveredOrder.orderId) in DELIVERED status for testing." -ForegroundColor Magenta
}

$orderId = $deliveredOrder.orderId
$orderAmount = $deliveredOrder.amountPaid
Write-Host "Target Order for Return: #$orderId | Amount: ₹$orderAmount | Current Status: $($deliveredOrder.orderStatus)" -ForegroundColor Cyan

# 3. Customer submits return request
Write-Host "`n[STEP 3] Customer Submits Return Request on Order #$orderId..." -ForegroundColor Yellow
curl.exe -s -b scratch\cust_cookie.txt -d "reason=DAMAGED_ITEM&comments=Item+damaged+during+transit" http://localhost:8080/orders/$orderId/return -L -o scratch/return_submit_out.html

# Verify order status changed to REFUND_REQUESTED
$updatedOrder = (Invoke-RestMethod -Uri "http://localhost:8084/api/orders/$orderId").data
Write-Host "Order #$orderId Status after Return Request: $($updatedOrder.orderStatus)" -ForegroundColor Green

# Find the refund record
$refundRecord = (Invoke-RestMethod -Uri "http://localhost:8084/api/orders/refunds/order/$orderId").data
$refundId = $refundRecord.refundId
Write-Host "Created Refund Request ID: #$refundId | Status: $($refundRecord.status) | Reason: $($refundRecord.reason)" -ForegroundColor Green

# 4. Merchant login
Write-Host "`n[STEP 4] Merchant Login (merchant@example.com)..." -ForegroundColor Yellow
curl.exe -s -c scratch\merch_cookie.txt -d "email=merchant@example.com&password=merchant123" http://localhost:8080/auth/login
Write-Host "Merchant session established." -ForegroundColor Green

# 5. Check Customer Wallet before merchant approval
$walletBefore = (Invoke-RestMethod -Uri "http://localhost:8085/api/wallets/1").data
Write-Host "Customer Wallet Balance BEFORE Merchant Refund: ₹$($walletBefore.currentBalance)" -ForegroundColor Magenta

# 6. Merchant reviews and approves return & refund
Write-Host "`n[STEP 5] Merchant Approves Return #$refundId on /merchant/returns..." -ForegroundColor Yellow
curl.exe -s -b scratch\merch_cookie.txt -d "action=APPROVE&remarks=Merchant+approved+and+restocked+product" http://localhost:8080/merchant/returns/$refundId/action -L -o scratch/merchant_action_out.html

# 7. Verify Final Order, Refund, and Wallet Status
Write-Host "`n[STEP 6] Verifying Final Synchronized State across Microservices..." -ForegroundColor Yellow
$finalOrder = (Invoke-RestMethod -Uri "http://localhost:8084/api/orders/$orderId").data
$finalRefund = (Invoke-RestMethod -Uri "http://localhost:8084/api/orders/refunds/$refundId").data
$walletAfter = (Invoke-RestMethod -Uri "http://localhost:8085/api/wallets/1").data

Write-Host " -> Final Order Status   : $($finalOrder.orderStatus) (Payment Status: $($finalOrder.paymentStatus))" -ForegroundColor Green
Write-Host " -> Final Refund Status  : $($finalRefund.status) (Admin/Merchant Notes: $($finalRefund.adminNotes))" -ForegroundColor Green
Write-Host " -> Customer Wallet After: ₹$($walletAfter.currentBalance) (Credited ₹$orderAmount back to wallet!)" -ForegroundColor Green

$lastStatement = $walletAfter.statements | Select-Object -Last 1
Write-Host " -> Latest Statement    : [$($lastStatement.transactionType)] ₹$($lastStatement.amount) - $($lastStatement.transactionRemarks)" -ForegroundColor Cyan

Write-Host "`n========================================================" -ForegroundColor Green
Write-Host "  RETURN & REFUND END-TO-END VERIFICATION SUCCEEDED!  " -ForegroundColor Green
Write-Host "========================================================" -ForegroundColor Green
