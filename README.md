# CSV Parser
 
An Android app that downloads a CSV file of people and their issue counts, parses and shows the rows in a paged list.

---

# App Walkthrough 

| Valid CSV | Invalid / Empty CSV |
|---|---|
| https://github.com/user-attachments/assets/7bcb12c9-8656-4388-a317-86d95cfeb5b1 | https://github.com/user-attachments/assets/a3d4adab-fa65-45aa-b96e-ff432ecf1afe |

---

# App Architecture & Flow 🎨

Clean architecture with MVI pattern is used to get the unidirectional data from UI → ViewModel → Repository → WorkManager → Retrofit and CsvParser → Room

<img width="3920" height="3760" alt="image" src="https://github.com/user-attachments/assets/b0bfd5ae-3938-4ede-a83b-784791f9efa8" />

---

## Implemented With

- Kotlin
- Jetpack Compose
- Coil
- Kotlin Flow
- Kotlin Coroutines
- Hilt
- Retrofit
- WorkManager
- Paging3
- Room
- Junit
- MockK
- Turbine
 
---

## The idea
 
Three constraints shaped the design:
 
1. Memory must not grow with the file so the file is never loaded completely, neither in memory nor on disk.
2. Rows appear while the download is still running to ensure the user doesn't wait for the whole file to be downloaded.
3. The work survives the app going to the background and runs again if the process is killed.
 
How the app meets them:
 
- The download is streamed (`@Streaming`) and parsed while it arrives, line by line.
- Valid rows are saved to Room in batches of 50.
- The UI reads the rows back from Room page by page so it only holds what's on screen.
- The whole job runs in a `WorkManager` worker, promoted to a foreground job with a progress notification.

---

 
## Key decisions
 
- Room instead of keeping the raw CSV file.
  - The file is downloaded and parsed while it streams in, so it's stored once, already validated and typed.
  - Room gives Paging 3 a `PagingSource` that reloads automatically when rows are inserted. That's how rows appear during the download, without custom code.
- A streamed download instead of saving the file first: no temporary file, constant memory, and parsing starts with the first bytes.
- WorkManager with a foreground job:
  - The job survives backgrounding and process death.
  - A normal worker is stopped by Android after about 10 minutes; a foreground job isn't.
- A sync that fails before any valid row arrives (no network, server error, invalid file) leaves the previous list on screen.
- Two separate streams for the UI. `items` (paged rows) and `uiState` (sync status) are observed separately. `PagingData` must be collected by `collectAsLazyPagingItems()`; putting it inside a `StateFlow` would break page loading.

---

## The CSV parser
  
**1. The header, read once:**
- It removes the BOM (byte order mark), an invisible character some editors put at the start of a file.
- It detects the separator by counting `;` and `,` in the header. `;` is common in European Excel exports.
- It finds each expected column (`CsvColumn`) **by name**, ignoring case. The column order doesn't matter, and extra columns are ignored.
- A file that's empty, has a broken header, or misses a required column throws `InvalidCsvException`.
 
**2. The rows:**
- **`splitLine()`** splits a row while respecting quotes:
  - a separator inside quotes is text (`"de Vries, Jr"`);
  - `""` inside quotes is one quote character;
  - broken quotes make the row invalid.
- **A quoted value may contain line breaks.** If a line has an odd number of quotes, a value is still open, so the next line is joined to it, up to `MAX_EXTRA_LINES` (3).
- **A missing closing quote looks the same as a line break.** When the joined row turns out invalid, the extra lines are given back and read as rows of their own, so a broken quote costs only one row.
- **`toCsvRow()`** converts the values to typed ones and validates them:
  - names must not be blank;
  - the issue count must be a whole number of 0 or more;
  - the date must be valid (`1978-01-02T00:00:00` or `1978-01-02`);
  - the avatar is kept only if it starts with `https://`.
- **Invalid rows are skipped and counted**, never fatal. Each row's id is the line number where it starts.
 
**3. The batches:** every 50 valid rows are handed to `onBatchReady`. The result is `ParserResult(imported, skipped)`.
  
**Cancellation:** it's checked on every row, so a stopped worker stops parsing immediately.

---

## Limitations and considerations

- The avatar URLs (`api.multiavatar.com`) answer **HTTP 403**, so Coil can't load them and every avatar shows its neutral placeholder circle. The code path works for URLs that do respond; a fallback image source or an initials avatar would make this visible.
- The header must be on a single line.
- A quoted value may span at most 3 extra lines.
- The separator (`,` or `;`) is detected from the header only.
- Avatar URLs must use `https://`; `http://` links are dropped (the row is still imported).
- Notification flows is not handled as it is out of scope ( permission flow denial , pendingIntent implementation i.e clicking on a notification)
- A connection drop leaves partial data until try again replaces it. The error bar makes this visible.
- Downloads aren't resumed so a retry, or a rerun after process death, downloads and imports from the start.
- Single module implementation migrating to multi-modules was not considered.
