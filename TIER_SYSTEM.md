# Mazhai Tier System

## Tier Hierarchy

Mazhai uses a 3-tier system to control access to features and resources.

### Tier 1: GUEST (Not Logged In)

**Access Level:** Public/Anonymous  
**Default For:** Non-authenticated users  
**Tier ID:** `1`

**Features:**
- ✅ View public content
- ✅ Basic hash tools (limited file size)
- ✅ Read-only access to documentation
- ❌ No file uploads > 100MB
- ❌ No AI features
- ❌ No data persistence
- ❌ No advanced tools

**Entitlements:**
```json
{
  "tier": "GUEST",
  "tierId": 1,
  "features": {
    "hashGenerator": {
      "enabled": true,
      "maxFileSize": "100MB",
      "algorithms": ["MD5", "SHA-256"]
    },
    "aiChat": {
      "enabled": false
    },
    "dataTools": {
      "enabled": false
    }
  }
}
```

**Use Case:**
- First-time visitors
- Users evaluating the platform
- Public tool access without commitment

---

### Tier 2: FREE (Logged In)

**Access Level:** Authenticated User  
**Default For:** All logged-in users (email/password, Google OAuth, mobile)  
**Tier ID:** `2`

**Features:**
- ✅ All GUEST features
- ✅ Hash tools with larger files (up to 1GB)
- ✅ Basic AI chat (limited tokens)
- ✅ JSON formatter, Base64 encoder
- ✅ Data persistence (saved history)
- ✅ Profile customization
- ✅ More hash algorithms (SHA-512, SHA-3)
- ❌ No Bcrypt (PRO only)
- ❌ Limited AI tokens (100/day)
- ❌ No priority support

**Entitlements:**
```json
{
  "tier": "FREE",
  "tierId": 2,
  "features": {
    "hashGenerator": {
      "enabled": true,
      "maxFileSize": "1GB",
      "algorithms": ["MD5", "SHA-1", "SHA-256", "SHA-512", "SHA-3"]
    },
    "aiChat": {
      "enabled": true,
      "dailyTokenLimit": 100
    },
    "dataTools": {
      "enabled": true,
      "jsonFormatter": true,
      "base64": true
    },
    "history": {
      "enabled": true,
      "maxEntries": 50
    }
  }
}
```

**Use Case:**
- Regular users
- Developers needing basic tools
- Users who want to save their work
- Default tier for all registrations

**How to Get:**
- ✅ Register with email/password
- ✅ Sign in with Google
- ✅ Sign in with mobile OTP
- **Automatic** - No payment required

---

### Tier 3: PRO (Premium)

**Access Level:** Premium User  
**Default For:** Paid subscribers  
**Tier ID:** `3`

**Features:**
- ✅ All FREE features
- ✅ Unlimited file size (up to 10GB)
- ✅ All hash algorithms including Bcrypt
- ✅ Unlimited AI tokens
- ✅ Advanced AI features (image generation)
- ✅ Priority support
- ✅ No rate limits
- ✅ Advanced analytics
- ✅ API access
- ✅ Custom integrations

**Entitlements:**
```json
{
  "tier": "PRO",
  "tierId": 3,
  "features": {
    "hashGenerator": {
      "enabled": true,
      "maxFileSize": "10GB",
      "algorithms": ["MD5", "SHA-1", "SHA-256", "SHA-512", "SHA-3", "Bcrypt", "Argon2"],
      "bcryptCostFactor": 12
    },
    "aiChat": {
      "enabled": true,
      "dailyTokenLimit": -1,
      "models": ["gpt-4", "claude-3", "local-llm"]
    },
    "aiImage": {
      "enabled": true,
      "dailyGenerations": 100
    },
    "dataTools": {
      "enabled": true,
      "allTools": true
    },
    "history": {
      "enabled": true,
      "maxEntries": -1
    },
    "api": {
      "enabled": true,
      "rateLimit": 10000
    },
    "support": {
      "priority": true,
      "responseTime": "< 24h"
    }
  }
}
```

**Use Case:**
- Power users
- Businesses
- Developers needing API access
- Users requiring advanced features

**How to Get:**
- 💳 Upgrade from FREE tier
- 💰 Pricing: $9.99/month or $99/year

---

## Tier Comparison Table

| Feature | GUEST | FREE | PRO |
|---------|-------|------|-----|
| **Authentication** | ❌ Not required | ✅ Required | ✅ Required |
| **Max File Size** | 100MB | 1GB | 10GB |
| **Hash Algorithms** | MD5, SHA-256 | + SHA-512, SHA-3 | + Bcrypt, Argon2 |
| **AI Chat** | ❌ | ✅ (100 tokens/day) | ✅ Unlimited |
| **AI Image Gen** | ❌ | ❌ | ✅ |
| **Data Persistence** | ❌ | ✅ (50 entries) | ✅ Unlimited |
| **API Access** | ❌ | ❌ | ✅ |
| **Priority Support** | ❌ | ❌ | ✅ |
| **Cost** | Free | Free | $9.99/month |

---

## Default Tier Assignment

### Non-Logged In Users
```
Status: Anonymous
Default Tier: GUEST (Tier ID: 1)
Behavior: Read-only access, limited features
```

### Logged In Users
```
Status: Authenticated
Default Tier: FREE (Tier ID: 2)
Behavior: Full basic features, data persistence
```

**Registration Flow:**
```
User registers → Email verified → Tier = FREE (2)
User logs in with Google → Tier = FREE (2)
User logs in with mobile → Tier = FREE (2)
```

**Anonymous Flow:**
```
User visits site → No login → Tier = GUEST (1)
User can use limited features without registration
```

---

## Tier Upgrade Flow

### FREE → PRO

**Method 1: Self-Service**
```
1. User clicks "Upgrade to PRO"
2. Redirected to payment page
3. Payment processed (Stripe/Razorpay)
4. Tier updated to PRO (3)
5. SEM regenerated with new entitlements
```

**Method 2: Admin Grant**
```
1. Admin selects user
2. Admin grants PRO tier
3. Optional: Set expiration date
4. User notified via email
5. SEM regenerated
```

### PRO → FREE (Downgrade)

**Automatic:**
- Subscription expires
- Payment fails
- User cancels subscription

**Manual:**
- User requests downgrade
- Admin revokes PRO access

---

## Implementation Details

### Database Schema

```sql
CREATE TABLE tier_master (
    tier_id INTEGER PRIMARY KEY,
    tier_name VARCHAR(50) NOT NULL,
    tier_display_name VARCHAR(100),
    created_at TIMESTAMP DEFAULT NOW()
);

INSERT INTO tier_master VALUES
(1, 'GUEST', 'Guest User'),
(2, 'FREE', 'Free Tier'),
(3, 'PRO', 'Pro Tier');

CREATE TABLE users (
    user_id UUID PRIMARY KEY,
    email VARCHAR(255),
    current_tier_id INTEGER DEFAULT 2, -- FREE tier for logged-in users
    FOREIGN KEY (current_tier_id) REFERENCES tier_master(tier_id)
);
```

### Backend Logic

```java
// Default tier for new registrations
User user = User.builder()
    .email(email)
    .currentTierId(2) // FREE tier
    .build();

// Default tier for anonymous users (not stored in DB)
public int getDefaultTierForAnonymous() {
    return 1; // GUEST tier
}
```

### Frontend Logic

```typescript
// Get user tier
const user = JSON.parse(localStorage.getItem('user'));
const tierId = user?.tierId || 1; // Default to GUEST if not logged in

// Check feature access
const hasAccess = tierId >= 2; // FREE or PRO
const canUseBcrypt = tierId >= 3; // PRO only
```

---

## Entitlement Enforcement

### Server-Side (MEAF)
```java
// Generate SEM based on tier
SEM sem = semService.generateSEM(userId, tierId);

// Check access
boolean allowed = sem.checkAccess("tools.hash-generator.bcrypt");
// Returns false for GUEST and FREE, true for PRO
```

### Client-Side (React)
```tsx
<EntitlementGuard
  path="tools.hash-generator.bcrypt"
  fallback={<UpgradePrompt tier="PRO" />}
>
  <BcryptHashTool />
</EntitlementGuard>
```

---

## Tier Migration

### Upgrading Users

```sql
-- Upgrade user to PRO
UPDATE users 
SET current_tier_id = 3, 
    updated_at = NOW() 
WHERE user_id = 'user-uuid';

-- Invalidate cached SEM
DELETE FROM sem_cache WHERE user_id = 'user-uuid';
```

### Bulk Operations

```sql
-- Upgrade all users who registered before a date
UPDATE users 
SET current_tier_id = 3 
WHERE created_at < '2026-01-01' 
  AND current_tier_id = 2;

-- Downgrade expired PRO users
UPDATE users 
SET current_tier_id = 2 
WHERE current_tier_id = 3 
  AND pro_expires_at < NOW();
```

---

## Analytics

### Tier Distribution

```sql
SELECT 
    t.tier_name,
    COUNT(u.user_id) as user_count,
    ROUND(COUNT(u.user_id) * 100.0 / SUM(COUNT(u.user_id)) OVER(), 2) as percentage
FROM users u
JOIN tier_master t ON u.current_tier_id = t.tier_id
GROUP BY t.tier_name;
```

### Conversion Rate

```sql
-- FREE to PRO conversion
SELECT 
    COUNT(CASE WHEN current_tier_id = 3 THEN 1 END) * 100.0 / 
    COUNT(CASE WHEN current_tier_id >= 2 THEN 1 END) as conversion_rate
FROM users;
```

---

## Best Practices

1. **Always default to FREE for logged-in users**
   - Encourages registration
   - Better user experience
   - Higher conversion to PRO

2. **GUEST tier for anonymous access**
   - Allows users to try before registering
   - SEO-friendly (public content)
   - Lower barrier to entry

3. **Clear upgrade paths**
   - Show what users get with PRO
   - Highlight limitations of FREE
   - Make upgrade process seamless

4. **Graceful degradation**
   - Don't break features when downgrading
   - Preserve user data
   - Notify users of changes

---

## Summary

**Default Tiers:**
- 🔓 **Not logged in** → GUEST (Tier 1)
- ✅ **Logged in** → FREE (Tier 2)
- 💎 **Paid** → PRO (Tier 3)

**Key Points:**
- All authenticated users start at FREE tier
- No payment required for FREE tier
- GUEST tier for anonymous browsing
- Seamless upgrade path to PRO
- Entitlements enforced via MEAF v2
