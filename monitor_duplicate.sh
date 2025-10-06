#!/bin/bash

DB_PATH="$HOME/.multitenantproducts/database/products.db"
INITIAL_COUNT=$(sqlite3 "$DB_PATH" "SELECT COUNT(*) FROM products WHERE isDeleted = 0;")

echo "==================================="
echo "🔍 Real-Time Duplicate Monitor"
echo "==================================="
echo ""
echo "Initial product count: $INITIAL_COUNT"
echo ""
echo "📝 Instructions:"
echo "1. Go to the running application window"
echo "2. Click the '+' button to create a new product"
echo "3. Enter Title: 'TestProduct_$(date +%s)'"
echo "4. Click Save/Create"
echo ""
echo "Monitoring for changes (checking every 2 seconds)..."
echo "Press Ctrl+C to stop"
echo ""
echo "==================================="
echo ""

while true; do
    CURRENT_COUNT=$(sqlite3 "$DB_PATH" "SELECT COUNT(*) FROM products WHERE isDeleted = 0;")
    
    if [ "$CURRENT_COUNT" -gt "$INITIAL_COUNT" ]; then
        echo "🆕 New product detected! (Total: $CURRENT_COUNT)"
        
        # Get the latest product
        echo ""
        echo "Latest products:"
        sqlite3 "$DB_PATH" "SELECT id, remoteId, title, localId, isSynced FROM products WHERE isDeleted = 0 ORDER BY id DESC LIMIT 3;"
        
        echo ""
        echo "🔍 Checking for duplicates..."
        
        # Check for duplicates by localId
        DUPLICATES=$(sqlite3 "$DB_PATH" "
            SELECT localId, COUNT(*) as count, GROUP_CONCAT(id) as ids, GROUP_CONCAT(title) as titles
            FROM products 
            WHERE isDeleted = 0 
            GROUP BY localId 
            HAVING count > 1;
        ")
        
        if [ -z "$DUPLICATES" ]; then
            echo "✅ NO DUPLICATES FOUND!"
            echo "✅ FIX VERIFIED: Product created without duplication"
            
            # Show all unique localIds
            TOTAL=$(sqlite3 "$DB_PATH" "SELECT COUNT(*) FROM products WHERE isDeleted = 0;")
            UNIQUE=$(sqlite3 "$DB_PATH" "SELECT COUNT(DISTINCT localId) FROM products WHERE isDeleted = 0;")
            echo ""
            echo "📊 Statistics:"
            echo "   Total Products: $TOTAL"
            echo "   Unique LocalIds: $UNIQUE"
            echo "   Result: ✅ PASS (No duplicates)"
        else
            echo "❌ DUPLICATES DETECTED!"
            echo "❌ Products with same localId:"
            echo "$DUPLICATES"
            echo ""
            echo "Details:"
            sqlite3 -header -column "$DB_PATH" "
                SELECT id, remoteId, title, localId, isSynced, createdAt
                FROM products 
                WHERE isDeleted = 0 
                ORDER BY localId, id;
            "
        fi
        
        echo ""
        echo "==================================="
        break
    fi
    
    sleep 2
done
