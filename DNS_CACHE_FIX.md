# 🔧 Fix DNS Cache Issue for Mazhai.org

## ❌ Problem
Browser shows: `DNS_PROBE_FINISHED_NXDOMAIN` when accessing mazhai.org

## ✅ Solution
Your site **IS live and working** - this is just a local DNS cache issue.

---

## 🚀 Quick Fixes (Try in Order)

### **Fix 1: Use Incognito/Private Window** (Fastest)
1. Open a new **Incognito/Private window** (Cmd+Shift+N in Chrome)
2. Visit: https://mazhai.org
3. Should load immediately!

### **Fix 2: Clear Chrome DNS Cache**
1. Open a new tab
2. Visit: `chrome://net-internals/#dns`
3. Click **"Clear host cache"** button
4. Close and reopen browser
5. Try https://mazhai.org again

### **Fix 3: Clear System DNS Cache** (macOS)
```bash
# Run in terminal
sudo dscacheutil -flushcache
sudo killall -HUP mDNSResponder

# Then restart Chrome and try again
```

### **Fix 4: Use Different DNS Server**
**Temporarily use Google DNS:**
1. Go to **System Settings** → **Network**
2. Select your connection → **Details**
3. Go to **DNS** tab
4. Add DNS servers:
   - `8.8.8.8`
   - `8.8.4.4`
5. Click **OK** and try again

### **Fix 5: Wait for Propagation**
DNS changes can take 2-5 minutes to propagate globally. If none of the above work, wait a few minutes and try again.

---

## 🧪 Verify Site is Live

**Test with manual DNS resolution:**
```bash
# This bypasses DNS cache and proves site is working
curl -I --resolve mazhai.org:443:104.21.85.63 https://mazhai.org

# Should return: HTTP/2 200 OK
```

**Check DNS globally:**
```bash
# Check via Google DNS (bypasses local cache)
dig @8.8.8.8 mazhai.org +short

# Should return: 104.21.85.63 and 172.67.203.13
```

**Check tunnel status:**
```bash
docker logs mazhai-cloudflared 2>&1 | grep "Registered tunnel connection" | tail -4

# Should show 4 active connections
```

---

## 📊 Why This Happens

1. **DNS was just configured** - Your local system cached the old "no record" response
2. **Browser caches DNS** - Chrome/Safari cache DNS for performance
3. **System caches DNS** - macOS caches DNS lookups
4. **ISP caches DNS** - Your internet provider may cache DNS

**The site IS live** - it's just your local cache that needs refreshing!

---

## ✅ Confirmation

Once DNS cache is cleared, you should see:
- ✅ https://mazhai.org loads with your Next.js frontend
- ✅ HTTPS with valid SSL certificate
- ✅ No security warnings
- ✅ Fast loading via Cloudflare CDN

---

## 🎯 Recommended Solution

**Best approach:**
1. Open **Incognito window** (Cmd+Shift+N)
2. Visit https://mazhai.org
3. Confirm it works
4. Then clear your regular browser's DNS cache using Fix #2 above

---

## 📞 Still Not Working?

If incognito mode works but regular browser doesn't:
1. Clear browser cache completely
2. Restart browser
3. Clear system DNS cache (Fix #3)
4. Try again

If incognito mode also doesn't work:
1. Check tunnel is running: `docker ps --filter "name=mazhai-cloudflared"`
2. Check tunnel logs: `docker logs mazhai-cloudflared --tail 20`
3. Verify DNS records in Cloudflare Dashboard

---

**Your site is live at https://mazhai.org - just needs DNS cache refresh! 🚀**
