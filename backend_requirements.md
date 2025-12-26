# Client-Side Requirements for Backend
To enable full dashboard functionality, the following updates are required from the backend API:

## 1. Login Response Needs User ID
**Current Issue**: `LoginResponse` returns `userName`, `email`, `secureToken`, `refreshToken`, but **no ID**.
**Why it's needed**: 
- `getDebts(userId)` requires the user's ID.
- `createGroup(adminId, ...)` requires the user's ID.
- Currently, the client is forced to use a hardcoded ID (`507f...`) which is not sustainable.
**Request**: Update `LoginResponse` to include the user's unique ID (e.g., MongoDB `_id`).

```json
// Proposed Response
{
  "id": "60d5ec49f1...", /* NEW */
  "userName": "demo",
  "email": "demo@gmail.com",
  "secureToken": "...",
  "refreshToken": "..."
}
```

## 2. Transactions API Needs User Names
**Current Issue**: `getAllTransactions` returns `userId` and `groupId` but **no names**.
**Why it's needed**:
- The Dashboard "Recent Transactions" section needs to show the *Name* of the person (e.g., "Nikhil Chaursiya").
- Displaying raw IDs (e.g., "60d5...") is bad User Experience.
- Without this, the client would need to fetch generic user details for *every* transaction, causing performance issues.
**Request**: Enrich the Transaction object to include `userName` or `initiatorName`.

```json
// Proposed Transaction Object
{
  "id": "...",
  "userId": "...",
  "userName": "Demonstrator", /* NEW */
  "amount": 100,
  ...
}
```

## 3. Group API Navigation
**Verification**: Ensure `getUserGroups` returns the `id` of each group.
**Why**: Clicking a group on the dashboard needs to navigate to that specific group's details page.
