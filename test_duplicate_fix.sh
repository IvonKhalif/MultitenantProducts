#!/bin/bash

# Test Script untuk verify duplicate fix
# Usage: ./test_duplicate_fix.sh

DB_PATH="$HOME/.multitenantproducts/database/products.db"

echo "==================================="
echo "🧪 Testing Duplicate Fix"
echo "==================================="
echo ""

# Function to check database
check_database() {
    echo "📊 Current Products in Database:"
    sqlite3 "$DB_PATH" "SELECT id, remoteId, title, localId, isSynced FROM products WHERE isDeleted = 0 ORDER BY id DESC LIMIT 5;"
    echo ""
    
    echo "🔍 Checking for duplicates (same localId):"
    DUPLICATES=$(sqlite3 "$DB_PATH" "SELECT localId, COUNT(*) as count FROM products WHERE isDeleted = 0 GROUP BY localId HAVING count > 1;")
    
    if [ -z "$DUPLICATES" ]; then
        echo "✅ No duplicates found!"
    else
        echo "❌ DUPLICATES FOUND:"
        echo "$DUPLICATES"
        return 1
    fi
    echo ""
}

# Function to monitor queue
check_queue() {
    echo "📋 Pending Queue Operations:"
    QUEUE_COUNT=$(sqlite3 "$DB_PATH" "SELECT COUNT(*) FROM queued_operations WHERE status = 'PENDING';")
    echo "   Pending: $QUEUE_COUNT operations"
    
    if [ "$QUEUE_COUNT" -gt 0 ]; then
        sqlite3 "$DB_PATH" "SELECT id, type, title, status FROM queued_operations WHERE status = 'PENDING' LIMIT 5;"
    fi
    echo ""
}

echo "🔍 Initial State:"
check_database
check_queue

echo "==================================="
echo "📝 Instructions for Manual Test:"
echo "==================================="
echo "1. Aplikasi sudah running di window terpisah"
echo "2. Klik tombol '+' untuk create product baru"
echo "3. Isi Title: 'Test Product $(date +%s)'"
echo "4. Isi Description: 'Testing duplicate fix'"
echo "5. Klik Save/Create"
echo "6. Tunggu beberapa detik untuk sync"
echo ""
echo "Press ENTER setelah selesai create product..."
read

echo ""
echo "🔍 After Create Product:"
check_database
check_queue

# Check if specific product duplicated
echo "==================================="
echo "🔬 Detailed Analysis:"
echo "==================================="

TOTAL_PRODUCTS=$(sqlite3 "$DB_PATH" "SELECT COUNT(*) FROM products WHERE isDeleted = 0;")
UNIQUE_LOCALIDS=$(sqlite3 "$DB_PATH" "SELECT COUNT(DISTINCT localId) FROM products WHERE isDeleted = 0;")

echo "Total Products: $TOTAL_PRODUCTS"
echo "Unique LocalIds: $UNIQUE_LOCALIDS"

if [ "$TOTAL_PRODUCTS" -eq "$UNIQUE_LOCALIDS" ]; then
    echo "✅ PASS: No duplicates detected!"
    echo "✅ FIX VERIFIED: Each product has unique localId"
else
    echo "❌ FAIL: Duplicate detected!"
    echo "❌ Total products ($TOTAL_PRODUCTS) != Unique localIds ($UNIQUE_LOCALIDS)"
    exit 1
fi

echo ""
echo "==================================="
echo "✅ Test Completed Successfully!"
echo "==================================="
