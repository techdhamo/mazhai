# Secure Entitlements System Setup

This system prevents client-side tampering of user tiers and file size limits by storing entitlements in a database and validating them server-side.

## Installation

Install required dependencies:

```bash
npm install jose
```

## Environment Variables

Add to `.env.local`:

```env
JWT_SECRET=your-super-secret-jwt-key-change-this-in-production
```

## Architecture

### Server-Side (Tamper-Proof)
- **Database**: Stores user entitlements (tier, limits, features)
- **JWT Sessions**: HTTP-only cookies prevent client-side access
- **API Routes**: Validate all operations server-side

### Client-Side (Display Only)
- **User Store**: Fetches entitlements from API on login
- **UI Components**: Show limits based on server-validated data
- **File Validation**: Checks with server before processing

## File Size Limits

| Tier | Max File Size | AI Queries/Day | History Limit |
|------|---------------|----------------|---------------|
| GUEST | 800MB | 0 | 0 |
| FREE | 800MB | 5 | 10 |
| PRO | 10GB | Unlimited | 50 |

## API Endpoints

### Authentication
- `POST /api/auth/login` - Login and create session
- `POST /api/auth/logout` - Logout and clear session
- `GET /api/auth/entitlements` - Fetch user entitlements

### Validation
- `POST /api/tools/validate-file-size` - Validate file size before processing

## Usage Example

### Login
```typescript
const response = await fetch('/api/auth/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ email, password }),
});

const { user, entitlements } = await response.json();
```

### Validate File Size
```typescript
const response = await fetch('/api/tools/validate-file-size', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ 
    fileSize: file.size,
    toolId: 'hash-generator'
  }),
});

const { valid, error, maxSize, tier } = await response.json();
```

## Database Integration

Replace the simulated database in `/lib/db/entitlements.ts` with your actual database:

### Prisma Example
```prisma
model UserEntitlements {
  id              String   @id @default(cuid())
  userId          String   @unique
  tier            String   // 'GUEST' | 'FREE' | 'PRO'
  maxFileSize     BigInt
  aiQueriesPerDay Int
  historyLimit    Int
  features        Json
  expiresAt       DateTime?
  createdAt       DateTime @default(now())
  updatedAt       DateTime @updatedAt
}
```

### MongoDB Example
```typescript
const entitlementsCollection = db.collection('entitlements');

export async function getUserEntitlements(userId: string) {
  return await entitlementsCollection.findOne({ userId });
}
```

## Security Features

✅ **HTTP-Only Cookies**: Session tokens can't be accessed by JavaScript
✅ **JWT Verification**: All requests validated with cryptographic signatures
✅ **Server-Side Validation**: File size limits checked on server before processing
✅ **Expiration Handling**: PRO tier automatically downgrades when expired
✅ **Database-Backed**: All entitlements stored in database, not client storage

## Migration from Client-Side Store

The new system maintains backward compatibility but adds server-side validation:

1. User logs in → Server creates session + returns entitlements
2. Client store updates from server response (read-only)
3. File upload → Server validates size against database entitlements
4. Processing continues only if validation passes

## Testing

Test the system with different tiers:

```bash
# Test GUEST tier (800MB limit)
curl -X POST http://localhost:3001/api/tools/validate-file-size \
  -H "Content-Type: application/json" \
  -d '{"fileSize": 900000000, "toolId": "hash-generator"}'

# Should return: {"valid": false, "error": "File size exceeds limit"}
```

## Production Checklist

- [ ] Change `JWT_SECRET` to a strong random value
- [ ] Replace simulated database with actual database (Prisma/MongoDB)
- [ ] Enable HTTPS for secure cookies
- [ ] Add rate limiting to API routes
- [ ] Implement proper password hashing (bcrypt/argon2)
- [ ] Add email verification
- [ ] Set up database backups
- [ ] Monitor for suspicious tier changes
