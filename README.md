# Whenuapai Key Press Manager

Desktop application for managing physical key issue and return at RNZAF Base Whenuapai. Tracks which personnel hold which keys, logs all transactions, and maintains a visitor sign-in sheet.

---

## Requirements

- Java 21+
- No other runtime dependencies — all libraries are bundled in the JAR

---

## Running

```
java -jar whenuapai-key-press-manager-2.0.0.jar
```

App data is stored in `%APPDATA%\Whenuapai Key Manager\`:
- `wkpm.db` — SQLite database
- `Logs\` — CSV transaction logs

---

## Building from source

Maven is required. With Maven on PATH:

```
mvn clean package -DskipTests
java -jar target/whenuapai-key-press-manager-2.0.0.jar
```

Copy `src/main/resources/config.properties.example` → `%APPDATA%\Whenuapai Key Manager\config.properties` and `secrets.properties.example` → `secrets.properties` before first run.

---

## Configuration

**`config.properties`**
```properties
inactivity.timeout.minutes=5
# logs.folder.override=C:\path\to\logs
```

**`secrets.properties`**
```properties
aes.decrypt.key=your16charkey!!!
```

The AES key is only needed if using the encrypted update file import.

---

## Importing data

All imports are in **Settings / Update** tab. Files must be saved as CSV (Excel or plain text, Windows encoding is handled automatically).

### PersonnelList.csv

```
service_no,rank,last_name,first_name,is_officer,auth_key1,auth_key2,...
A12345,CPL,Smith,John,0,1,2,5
B98765,SQNLDR,Jones,Sarah,1
```

| Column | Description |
|--------|-------------|
| `service_no` | Must match `[A-Za-z][0-9]{5,7}` |
| `rank` | Free text |
| `last_name` | Free text |
| `first_name` | Free text |
| `is_officer` | `0` = personnel, `1` = officer |
| `auth_key1`… | Key IDs this person is authorised to hold (personnel only) |

Importing replaces all personnel and officers.

### KeyList.csv

```
key_id,building_name
1,Main HQ Building
12A,Storage Facility
```

| Column | Description |
|--------|-------------|
| `key_id` | Must match `[0-9]{1,3}[A-Za-z]?` — e.g. `1`, `12`, `12A` |
| `building_name` | Free text |

Importing replaces all keys and clears all key authorisations.

> **Import order:** Import keys before personnel so key authorisations link correctly.

---

## Tabs

| Tab | Purpose |
|-----|---------|
| **Key Status** | Paged grid of all keys (green = available, red = issued). Search by service number or last name to open a person's key transactions. |
| **Manage Personnel** | View and edit personnel (toggle to officers with the View Officers button). |
| **Key List** | Table view of all keys with issue history. Double-click a key to view its log. |
| **Visitor Sheet** | Sign visitors in and out. Current visitors shown at top, log at bottom. |
| **Key Logs** | Full transaction log across all keys. |
| **Settings / Update** | Import CSV files, open logs folder, view configuration. |

---

## Key issue / return flow

1. Search for a person by service number or last name in **Key Status**
2. Click their name → PersonInfo dialog opens showing their authorised keys
3. Click a key button → VerifyOfficer dialog (scan or select the authorising officer)
4. Confirm the transaction
5. Key status updates immediately; entry written to master log and key log

---

## Tech stack

- Java 21 / JavaFX 21
- SQLite via [sqlite-jdbc](https://github.com/xerial/sqlite-jdbc)
- Maven with maven-shade-plugin (fat JAR)
