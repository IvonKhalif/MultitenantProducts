# 📖 User Guide - MultitenantProducts Desktop App

## Table of Contents
1. [Getting Started](#getting-started)
2. [Managing Products](#managing-products)
3. [Understanding Sync Status](#understanding-sync-status)
4. [Working Offline](#working-offline)
5. [Troubleshooting](#troubleshooting)

---

## 🚀 Getting Started

### First Time Setup

1. **Launch the Application**
   - Double-click the app icon, or
   - Run from terminal: `./gradlew composeApp:run`

2. **Initial Sync**
   - App will automatically connect to the server
   - Products will download (if online)
   - Green status bar appears when ready

3. **Check Connection**
   - Look at the top status bar
   - ✅ Green = Connected and synced
   - ⚠️ Red = Offline mode

---

## 📦 Managing Products

### Creating a New Product

**Steps:**
1. Click the **➕ (plus)** button at the bottom-right
2. Fill in the form:
   - **Title**: Product name (required, max 255 characters)
   - **Description**: Optional details (max 1000 characters)
3. Click **Save** or **Create**

**What Happens:**
- **If Online**: Product is created and immediately synced to server
- **If Offline**: Product is saved locally and queued for sync
- You'll see a success notification

**Example:**
```
Title: Gaming Laptop
Description: High-performance gaming laptop with RTX 4080
```

### Editing a Product

**Steps:**
1. Find the product in the list
2. Click the **✏️ (pencil)** icon on the right
3. Modify the fields
4. Click **Update** or **Save**

**What Happens:**
- Changes are saved locally immediately
- If online, syncs to server automatically
- If offline, changes are queued

### Deleting a Product

**Steps:**
1. Find the product in the list
2. Click the **🗑️ (trash)** icon on the right
3. Confirm deletion in the dialog

**What Happens:**
- Product is removed from the list immediately
- If online, deletion syncs to server
- If offline, deletion is queued

**⚠️ Warning:** Deletion is permanent and cannot be undone!

### Searching for Products

**Steps:**
1. Click on the search bar at the top
2. Type keywords (searches in title and description)
3. Results filter automatically as you type
4. Clear search to see all products

**Tips:**
- Search is case-insensitive
- Searches both title and description fields
- Works on local data (no internet needed)

### Navigating Pages

**Steps:**
1. Scroll to the bottom of the product list
2. Use **◀ Previous** and **Next ▶** buttons
3. Page number shows: "Page X of Y"

**Settings:**
- Default: 10 products per page
- Automatically adjusts total pages

---

## 🔄 Understanding Sync Status

### Status Indicators

The status bar at the top shows current state:

#### ✅ **All Synced** (Green)
- Everything is up-to-date
- No pending operations
- Connected to server

#### 🔄 **Synchronizing...** (Blue)
- Sync in progress
- Wait a few seconds
- Don't close the app

#### ⏳ **Online - X Pending** (Orange)
- Connected to internet
- X operations waiting to sync
- Will process automatically

#### ⚠️ **Offline - Changes Will Sync Later** (Red)
- No internet connection
- All operations are queued
- App still fully functional

#### ❌ **Sync Error** (Red)
- Sync failed
- Will retry automatically
- Check internet connection

### Manual Sync

**When to Use:**
- Want to check for server updates
- Suspect data is out of sync
- Just came back online

**How to Sync:**
1. Click the **🔄** button (top-right corner)
2. Wait for sync to complete
3. Status will update when done

**Note:** App syncs automatically, manual sync is optional

---

## 🔌 Working Offline

### What Works Offline

✅ **Fully Functional:**
- View all products
- Search products
- Create new products
- Edit existing products
- Delete products
- Navigate pages

### What Happens to Changes

**All offline changes are:**
1. ✅ Saved immediately to local database
2. ✅ Queued for synchronization
3. ✅ Preserved through app restarts
4. ✅ Automatically synced when online

### Sync Priority

When you go back online, operations sync in this order:
1. **Creates** - New products
2. **Updates** - Modified products
3. **Deletes** - Removed products

### Checking Queue Status

**Status bar shows:**
- "Online - 3 pending" = 3 operations waiting
- "All synced" = Queue is empty

**Queue persists:**
- Survives app close
- Survives computer restart
- Syncs when connection restored

---

## 🛠️ Troubleshooting

### Problem: Products Not Showing

**Solutions:**
1. Check if you're on the right page (use pagination)
2. Clear search filter
3. Click 🔄 to sync from server
4. Restart the application

### Problem: Sync Keeps Failing

**Solutions:**
1. Check internet connection
2. Verify API server is running: `https://multitenant-apis-production.up.railway.app`
3. Wait for automatic retry (exponential backoff)
4. Check error message in status bar
5. If persistent, restart app

### Problem: Duplicate Products Appearing

**Solutions:**
1. This should NOT happen (bug was fixed)
2. If it does: Click 🔄 to force sync
3. Delete duplicates manually
4. Report to developer

### Problem: App Running Slow

**Solutions:**
1. Check if sync is in progress (wait for completion)
2. Reduce products per page (modify in settings)
3. Clear old data from database
4. Restart application

### Problem: Can't Create Product

**Check:**
- Title is not empty (required field)
- Title is less than 255 characters
- Description is less than 1000 characters
- App is not in the middle of another operation

### Problem: Database Issues

**Solutions:**
1. Close the application
2. Delete database file:
   - macOS/Linux: `~/.multitenantproducts/database/products.db`
   - Windows: `C:\Users\[username]\.multitenantproducts\database\products.db`
3. Restart app (database will be recreated)
4. Sync from server

---

## 💡 Tips & Best Practices

### For Best Performance

1. **Let Auto-Sync Work**: Don't manually sync too often
2. **Work Offline**: No need to wait for sync
3. **Batch Operations**: Make multiple changes, let them sync together
4. **Search Locally**: Search works without internet

### For Data Safety

1. **Wait for Sync**: Before closing, ensure "All synced" status
2. **Check Queue**: If you see "X pending", wait for sync
3. **Verify Important Changes**: After critical operations, ensure sync completes

### For Optimal Experience

1. **Use Search**: Faster than scrolling through pages
2. **Monitor Status**: Keep eye on status bar
3. **Trust the Queue**: Offline changes are safe
4. **Restart if Stuck**: Simple restart often fixes issues

---

## 📞 Getting Help

### Error Messages

The app shows error messages as notifications at the bottom:
- Read the message carefully
- Follow suggested actions
- Wait for automatic retry if sync-related

### Support Resources

- **README.md**: Setup and technical documentation
- **DEPENDENCIES.md**: Technical details about libraries
- **PRODUCTS_API.md**: API documentation

### Reporting Issues

If you encounter bugs:
1. Note the exact steps to reproduce
2. Check the status bar for error messages
3. Try restarting the app
4. Contact: michael.holtrack@gmail.com (for review)

---

## 🎓 Quick Reference Card

| Action | Button/Icon | Location |
|--------|-------------|----------|
| Add Product | ➕ | Bottom-right |
| Edit Product | ✏️ | Right side of product |
| Delete Product | 🗑️ | Right side of product |
| Search | Search bar | Top of list |
| Manual Sync | 🔄 | Top-right |
| Previous Page | ◀ Previous | Bottom |
| Next Page | Next ▶ | Bottom |

| Status | Icon | Color | Meaning |
|--------|------|-------|---------|
| All Synced | ✅ | Green | Everything OK |
| Syncing | 🔄 | Blue | In progress |
| Pending | ⏳ | Orange | Waiting to sync |
| Offline | ⚠️ | Red | No connection |
| Error | ❌ | Red | Sync failed |

---

**Happy Managing! 🚀**

*For technical details, see README.md*  
*For API documentation, see PRODUCTS_API.md*
