# Android Storage Engineering — Room, SQLite, Files, DataStore & Backup

**Validation:** D0/D1 explanatory guide. Snippets are illustrative; verify against the pinned Room/SQLite versions and database configuration.

## 1. Start with the data contract

Ask whether data is user-authored, cache, credential, preference or binary; how long it must survive; whether it is account-scoped; what “saved” means; whether writes are concurrent; and whether the data is reconstructable. Storage technology follows the contract.

## 2. Choose the right store

| Store | Good fit | Common mistake |
|---|---|---|
| Room/SQLite | Relational data, transactions, outbox, structured cache | No schema/consistency design |
| DataStore | Small typed preferences/settings | Large blobs or relational queries |
| Internal files | Private documents and app-owned payloads | Assuming write is atomic/durable automatically |
| App-specific external | Large app-owned media | Treating as permanent user document location |
| MediaStore / SAF | Shared media and user-selected documents | Requesting broad access unnecessarily |
| Keystore | Non-exportable key operations | Treating as a general secret database |

## 3. Room transactions and outbox

A local domain update and its outbox insertion often need one transaction:

~~~kotlin
@Dao
interface DraftOutboxDao {
    @Upsert
    suspend fun upsertDraft(draft: DraftEntity)

    @Insert
    suspend fun insertOperation(operation: OutboxEntity)

    @Transaction
    suspend fun saveDraftAndQueue(draft: DraftEntity, operation: OutboxEntity) {
        upsertDraft(draft)
        insertOperation(operation)
    }
}
~~~

This shows a Room DAO transaction method calling DAO methods on the same DAO/database. Verify annotation and upsert support against the pinned Room version; if entities live in separate DAO interfaces, expose a transaction method through an appropriate abstract DAO/database boundary rather than assuming unrelated DAO calls share a transaction.

Outbox invariants:
- Stable operation ID and account owner captured at creation.
- Payload reference/version and explicit state.
- Atomic claim so concurrent workers do not process one row simultaneously.
- Server-enforced idempotency for remote side effects.
- Completion only after confirmed/reconciled outcome.
- Schema and worker compatibility during app upgrades.

A local DB transaction cannot atomically commit with a remote server. Use outbox/reconciliation, not claims of distributed atomicity.

## 4. WAL, isolation and contention

WAL can let readers continue while a writer appends to the log, but SQLite still serializes writers. Long transactions, large blobs and unbounded writes create contention/checkpoint growth. Keep transactions bounded; never wait for network/user input inside a transaction. Index actual predicates and inspect query plans.

“Asynchronous Room” does not mean contention-free.

## 5. Migrations are production code

Test fresh install and every supported old schema to current; constraints, indexes, foreign keys and defaults; interrupted upgrade/relaunch; large DB duration; and recovery policy. Avoid destructive migration for user data unless loss is explicitly acceptable. Compilation does not prove migration safety.

## 6. DataStore

Use DataStore for small typed preferences. Keep one intentional instance per file/process ownership model. Handle corruption and SharedPreferences migration. Expose values as Flow and handle IO/corruption failures. Do not treat an in-memory UI update as proof that a preference has committed.

## 7. File writes and atomic publication

1. Write to a temporary file in the same directory/filesystem.
2. Flush and close; fsync if the durability contract requires it.
3. Validate size/checksum/format.
4. Rename/replace destination atomically where supported.
5. Clean stale temporary files after crashes.

Atomic rename prevents readers seeing a partially written destination, but does not by itself guarantee bytes reached durable media after sudden power loss. Exact guarantees depend on filesystem/API.

## 8. Scoped storage, URIs and documents

A content URI is a capability through a provider, not a filesystem path. Use ContentResolver streams/file descriptors; handle revoked permissions. Prefer Photo Picker for user-selected media, SAF for user-selected documents, MediaStore for shared media your app creates, and internal/app-specific storage for private app data.

Persist URI permission only when supported and needed for deferred work. Validate MIME type, size and content; extensions are not a trust boundary.

## 9. Backup, restore and account isolation

Define backup inclusion deliberately. User-created content may need backup; caches and transient chunks usually do not; credentials and key material need careful exclusion/recovery. Account-scoped rows must not become visible to another user after restore. Test reinstall/device transfer, OS variants and logout. Clear or isolate account-owned data according to retention policy.

## 10. Encryption and secrets

Use platform crypto and Keystore-backed keys where appropriate. Define key invalidation, backup and recovery behavior. Never hardcode keys or store bearer tokens in plaintext preferences. Encryption does not replace authorization, account scoping, retention policy or log redaction. Keystore does not prevent a compromised running process from invoking an authorized operation.

### Backup and restore is a cryptographic migration

A backup can restore ciphertext without restoring the original device-bound Keystore key. Do not assume a Keystore-backed encryption key is portable across devices or reinstalls. Decide whether protected data is excluded, re-encrypted through a recoverable user-authenticated mechanism, or intentionally rendered unavailable after restore. Test the actual Auto Backup / device-transfer path, not only a database export.

Never back up bearer tokens, session cookies, or transient upload credentials as ordinary app data. Re-establish authentication and re-authorize remote operations after restore. Treat restored account data as untrusted until the user/session identity is re-established.

## 11. Testing and diagnosis

| Risk | Evidence/test |
|---|---|
| Lost write | Kill process around commit; verify acknowledged writes |
| Duplicate sync | Commit remotely, kill client before local acknowledgement |
| Cross-account leak | Switch accounts and query every table/flow |
| Migration corruption | Upgrade fixture DBs from each supported schema |
| Slow query | Query plan, trace, realistic data volume |
| WAL growth | Long reader/writer and checkpoint stress |
| Partial file | Kill during write; validate cleanup/resume |
| URI revoked | Revoke permission before deferred read |
| Backup leak | Backup/restore test and inspect policy |

## Senior interview answer

“I start with durability and ownership, then choose Room, DataStore or files. For offline writes I commit domain state and an outbox row in one local transaction, use stable operation IDs and server idempotency, and reconcile ambiguous outcomes. I test migrations from old schemas, process death around writes, account isolation and interrupted file publication. A local transaction does not make a remote operation atomic.”

## Staff-level follow-ups

- How do you roll out a destructive-looking schema change across app versions that remain active in the fleet?
- Who owns the retention, deletion, backup and restore contract across local storage and backend records?
- How do you prove an outbox migration is safe while workers from the previous app version may still be running?

A strong Staff answer covers compatibility windows, staged rollout, data-loss risk, recovery/rollback, cross-team ownership and measurable migration health.

## Official references

- [Room](https://developer.android.com/training/data-storage/room)
- [DataStore](https://developer.android.com/topic/libraries/architecture/datastore)
- [App-specific storage](https://developer.android.com/training/data-storage/app-specific)
- [Storage Access Framework](https://developer.android.com/guide/topics/providers/document-provider)
- [Photo Picker](https://developer.android.com/training/data-storage/shared/photopicker)
- [Auto Backup](https://developer.android.com/identity/data/autobackup)
- [Android Keystore](https://developer.android.com/privacy-and-security/keystore)
