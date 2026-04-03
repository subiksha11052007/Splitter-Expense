# 🌐 Expense Splitter - Web Frontend

A modern web-based interface for the Expense Splitter application.

## 📁 Files Included

- **index.html** - Main HTML page with the UI structure
- **style.css** - Styling and responsive design
- **script.js** - JavaScript logic for all functionality
- **README.md** - This file

## 🚀 How to Use

### Option 1: Open Directly in Browser
1. Right-click on `index.html`
2. Select "Open With" → Your browser (Chrome, Firefox, Edge, etc.)
3. Or drag and drop `index.html` into your browser

### Option 2: Using a Local Server (Recommended)
```bash
# If you have Python installed:
cd web
python -m http.server 8000

# Then open browser to: http://localhost:8000
```

```bash
# If you have Node.js installed:
cd web
npx http-server
```

## 📋 Features

✅ **Create Sessions** - Give your expense session a name  
✅ **Add Participants** - Enter names of all people involved  
✅ **Record Expenses** - Track who paid what and when  
✅ **Auto-Calculate** - See total and per-person share  
✅ **Smart Settlement** - Automatic calculation of who owes whom  
✅ **Balance Sheet** - View detailed breakdown of payments  
✅ **Print Support** - Print settlement results  

## 🎯 Workflow

1. **Setup Session**
   - Enter session name (e.g., "Outing Day")
   - Specify number of participants

2. **Add Participants**
   - Enter names for each person
   - Click "Start Tracking"

3. **Track Expenses**
   - Select who paid
   - Enter amount (₹)
   - Add description (Restaurant, Ticket, Transport, etc.)
   - View running total and per-person share

4. **Settle**
   - Click "Settle All"
   - See who pays whom
   - View participant balances
   - Print or start new session

## 💡 Example

**Friends:** A, B, C

**Expenses:**
- A pays ₹50 (Restaurant)
- B pays ₹100 (Tickets)
- C pays ₹300 (Transport)

**Total:** ₹450  
**Per Person:** ₹150

**Result:**
- A pays ₹100 to C
- B pays ₹50 to C

## 🎨 Design Features

- Modern gradient UI
- Responsive design (works on desktop, tablet, mobile)
- Smooth animations
- Intuitive navigation
- Color-coded settlements
- Real-time calculations

## 📱 Browser Compatibility

- ✅ Chrome 60+
- ✅ Firefox 55+
- ✅ Safari 12+
- ✅ Edge 79+
- ✅ Mobile browsers

## 🔧 No Installation Required

This is a pure static HTML/CSS/JavaScript application. No server or dependencies needed!

---

**Need Help?** Check that all three files (index.html, style.css, script.js) are in the same folder.
