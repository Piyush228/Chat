# Chat Backend — Code Flow & API Guide

This document explains the **code flow**, **APIs**, **data model**, and **operational notes** for the Spring Boot backend integrating **AWS Chime SDK** for channels and a **DB-backed** direct message (1:1) system.

---

## 0) High-Level Architecture

```
Client (Web/App)
   │
   ▼
Spring Boot Controllers
   │
   ├─ ChannelController  → Create/Delete/List channels (AWS Chime `ChimeClient`)
   ├─ MessageController  → Send/List channel messages (Chime SDK Messaging)
   └─ DmController       → Send/List 1:1 messages (DB via JPA)

Service Layer
   │
   ├─ ChannelService          (Create channel, add member/moderator, list)
   ├─ ChannelMessagingService (Send/List channel messages)
   └─ DmService               (Persist + paginate DMs)

External / Infra
   │
   ├─ AWS Chime (Create/Manage Channel, Memberships)
   ├─ AWS Chime SDK Messaging (Send/List messages)
   └─ Database (H2/MySQL/Postgres) for DMs
```

**Headers:**

* Channel ops (send/list): `X-Chime-Bearer: <appInstanceUserArn>`
* DM ops (send/list): `X-User-Arn: <appInstanceUserArn>`

---

## 1) API Endpoints

### Channel (Group)

* **POST** `/channel/create` – Creates a channel (and adds optional `users`)
* **DELETE** `/channel/delete?channelArn=...&chimeBearerArn=...` – Deletes a channel
* **GET** `/channel/listAll?chimeBearerArn=...` – Lists channels for AppInstance
* **GET** `/channel/listUserChannels?appInstanceUserArn=...` – Lists channels for user
* **POST** `/channel/addMember` – *(optional helper)* Adds user to channel
* **POST** `/channel/addModerator` – *(optional helper)* Adds channel moderator
* **POST** `/channel/sendMessage` – Sends message to channel *(MessageController)*
* **GET** `/channel/messages?channelArn=&limit=&nextToken=` – Lists channel messages *(MessageController)*

### Direct Messages (1:1)

* **POST** `/dm/sendMessage` – Sends a DM
* **GET** `/dm/messages?toUserArn=&limit=&nextToken=` – Lists DMs in conversation

---

## 2) Request Lifecycles (Code Flow)

### 2.1 `/channel/create` (+ optional members)

**Controller:** `ChannelController#createChannel`

```
ChannelRequest { name, mode, privacy, chimeBearerArn, users[]? }
   → ChannelService.createChannel(name, mode, privacy, chimeBearerArn)
      → AWS Chime: CreateChannel(appInstanceArn, name, mode, privacy, chimeBearerArn)
      → returns channelArn
   → If users provided: for each user U
      → ChannelService.createChannelMembership(channelArn, U, chimeBearerArn)
   → return channelArn
```

**Notes**

* For standard (non-elastic) channels, the **creator** (the `chimeBearerArn`) becomes **member & moderator** automatically. Skip re-adding them as member.
* For `RESTRICTED`, only **moderators** can send; use `/channel/addModerator` if needed.

### 2.2 `/channel/sendMessage`

**Controller:** `MessageController#sendChannelMessage`

```
Headers: X-Chime-Bearer: <userArn>
Body: { channelArn, content, type?=STANDARD }
   → ChannelMessagingService.sendChannelMessage(bearer, req)
      → AWS Chime SDK Messaging: SendChannelMessage
         - Validates bearer is a **member** (and **moderator** if RESTRICTED)
      → returns messageId
   → { messageId, status: "SENT" }
```

**Common 403 causes**: bearer not a member, channel is RESTRICTED and bearer not a moderator, bearer not a valid AppInstance user.

### 2.3 `/channel/messages` (history)

**Controller:** `MessageController#listChannelMessages`

```
Headers: X-Chime-Bearer: <userArn>
Query: channelArn, limit=50, nextToken?
   → ChannelMessagingService.listChannelMessages
      → AWS ListChannelMessages(channelArn, chimeBearer, limit, nextToken, sortOrder=DESC)
      → returns messages[], nextToken
```

**Pagination**: Chime’s `nextToken` continues older pages. We request **DESC** to get **latest first**.

### 2.4 `/dm/sendMessage`

**Controller:** `DmController#send`

```
Headers: X-User-Arn: <senderArn>
Body: { toUserArn, content, type?=STANDARD }
   → DmService.send(senderArn, req)
      → Persist DmMessage(from, to, content, type)
      → return { id, status: "SENT" }
```

### 2.5 `/dm/messages` (history)

**Controller:** `DmController#list`

```
Headers: X-User-Arn: <currentUserArn>
Query: toUserArn, limit=50, nextToken?
   → DmService.list(currentUserArn, otherUserArn, limit, nextToken)
      → decode offset from nextToken (Base64: "o:<offset>")
      → query Repo.findConversation(currentUserArn, otherUserArn)
         ORDER BY createdAt DESC, id DESC LIMIT size OFFSET offset
      → map to DTOs
      → if results == size → new nextToken = encode(offset + size) else null
      → return { messages, nextToken }
```

---

## 3) Data Model (DB)

### `DmMessage` (JPA)

| Field       | Type      | Notes                           |
| ----------- | --------- | ------------------------------- |
| id          | BIGINT    | PK (auto)                       |
| fromUserArn | VARCHAR   | sender ARN                      |
| toUserArn   | VARCHAR   | recipient ARN                   |
| content     | TEXT      | up to 5000 chars (configurable) |
| type        | VARCHAR   | `STANDARD` (or other)           |
| createdAt   | TIMESTAMP | auto `@CreationTimestamp`       |

**Indexes**

* `(fromUserArn, toUserArn, createdAt)` as composite: accelerates conversation queries.

---

## 4) Pagination & Sorting

### Channel (Chime SDK Messaging)

* Use `maxResults=limit` and **`sortOrder=DESCENDING`** to fetch newest first.
* Use the provided `nextToken` to fetch older pages.

### Direct Messages (DB)

* Order by `createdAt DESC, id DESC`.
* `nextToken` is an **opaque** Base64-encoded offset: `o:<offset>`.
* For infinite scroll, **keyset pagination** (cursor on `(createdAt, id)`) is a future improvement.

---

## 5) Security & Access

* **`X-Chime-Bearer`** must be the **AppInstanceUserArn** performing the action.
* To **send** in a channel:

  * Must be a **member** of the channel.
  * If channel mode is `RESTRICTED`, must be a **moderator**.
* The backend’s AWS credentials must allow: `chime:SendChannelMessage`, `chime:ListChannelMessages`, `chime:CreateChannelMembership`, `chime:CreateChannelModerator`, etc., on the AppInstance + channels.
* Creator is **auto-member & moderator** for **non-elastic** channels.

**Common 403 fixes**:

1. Add the user as a **member** via `/channel/addMember`.
2. For `RESTRICTED`, add as **moderator** via `/channel/addModerator`.
3. Ensure bearer is a real AppInstance user in the same AppInstance.
4. Verify IAM policy for the backend role.

---

## 6) Configuration

**`application.properties`**

```properties
frontend.url=http://localhost:5173
aws.chime.appInstanceArn=arn:aws:chime:us-east-1:<acct>:app-instance/<id>
aws.region=us-east-1

# DB (H2 demo)
spring.datasource.url=jdbc:h2:mem:chatdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
spring.h2.console.enabled=true
```

**`pom.xml` key deps**

* `software.amazon.awssdk:chime`
* `software.amazon.awssdk:chimesdkmessaging`
* Spring Boot starters (web, validation, data-jpa)
* H2 / Postgres driver

---

## 7) cURL Examples

### Create Channel (with members)

```bash
curl -X POST "http://localhost:8080/channel/create" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Unified",
    "mode": "UNRESTRICTED",
    "privacy": "PUBLIC",
    "chimeBearerArn": "arn:aws:chime:us-east-1:393881230144:app-instance/.../user/<CREATOR_USER_ID>",
    "users": [
      "arn:aws:chime:us-east-1:393881230144:app-instance/.../user/USER_1",
      "arn:aws:chime:us-east-1:393881230144:app-instance/.../user/USER_2"
    ]
  }'
```

### Send Channel Message

```bash
curl -X POST "http://localhost:8080/channel/sendMessage" \
  -H "Content-Type: application/json" \
  -H "X-Chime-Bearer: arn:aws:chime:us-east-1:...:app-instance/.../user/ALICE" \
  -d '{
    "channelArn": "arn:aws:chime:us-east-1:...:app-instance/.../channel/CHANNEL_ID",
    "content": "Hi everyone!",
    "type": "STANDARD"
  }'
```

### List Channel Messages (latest 50)

```bash
curl "http://localhost:8080/channel/messages?channelArn=arn:aws:chime:us-east-1:...:app-instance/.../channel/CHANNEL_ID&limit=50" \
  -H "X-Chime-Bearer: arn:aws:chime:us-east-1:...:app-instance/.../user/ALICE"
```

### Send DM

```bash
curl -X POST "http://localhost:8080/dm/sendMessage" \
  -H "Content-Type: application/json" \
  -H "X-User-Arn: arn:aws:chime:us-east-1:...:app-instance/.../user/ALICE" \
  -d '{
    "toUserArn": "arn:aws:chime:us-east-1:...:app-instance/.../user/BOB",
    "content": "Hello!",
    "type": "STANDARD"
  }'
```

### List DMs (latest 50)

```bash
curl "http://localhost:8080/dm/messages?toUserArn=arn:aws:chime:us-east-1:...:app-instance/.../user/BOB&limit=50" \
  -H "X-User-Arn: arn:aws:chime:us-east-1:...:app-instance/.../user/ALICE"
```

---

## 8) Error Handling & Logging

* Controllers return `400` on missing headers; AWS errors bubble as `500` with message.
* For member-add loops during create: log and continue on per-user failures.
* Recommend adding a `@ControllerAdvice` to normalize error payloads later.

---

## 9) Test Plan (Smoke)

1. **Create** channel with `users[]` (UNRESTRICTED, PUBLIC).
2. **Send** message as creator (works).
3. **Send** message as added user (works). If 403 → ensure membership.
4. **List** channel messages (returns newest first, `nextToken` when > limit).
5. **Send DM** from A→B and B→A.
6. **List DM** as A with `toUserArn=B` (newest first, token works).

---

## 10) Future Enhancements

* **Postgres + Flyway** migrations for DMs.
* **Keyset pagination** for DMs (cursor on `(createdAt,id)`).
* **WebSocket/SSE** notifications for new DMs / channel messages.
* **Attachments** via S3 pre-signed URLs.
* **Auth** (Cognito/JWT) to validate and populate `X-Chime-Bearer` / `X-User-Arn`.
* **Moderators array** in `/channel/create`.

---

## 11) Pseudocode Reference

### `/channel/create` with members

```java
String createChannel(name, mode, privacy, chimeBearerArn, List<String> users) {
  String channelArn = createChannel(name, mode, privacy, chimeBearerArn); // AWS Chime

  Set<String> unique = new HashSet<>(users);
  unique.removeIf(u -> u == null || u.isBlank());
  unique.remove(chimeBearerArn); // creator is already member (non-elastic)

  for (String memberArn : unique) {
    try { createChannelMembership(channelArn, memberArn, chimeBearerArn); }
    catch (ChimeException e) { log.warn("Add member failed {}: {}", memberArn, e.getMessage()); }
  }
  return channelArn;
}
```

### `/dm/messages` pagination

```java
int size = clamp(limit, 1, 200, default=50);
int offset = PageTokenUtil.decodeOffset(nextToken);
PageRequest page = PageRequest.of(offset/size, size);
List<DmMessage> rows = repo.findConversation(a, b, page);
String newToken = rows.size() < size ? null : encode(offset + rows.size());
return { messages: map(rows), nextToken: newToken };
```

---
