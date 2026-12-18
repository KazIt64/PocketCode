# Pocket Code — Testing Manual

Manual QA checklist for Pocket Code. Every item must pass on all tested sizes
before a release.

## Tested sizes

| Size | Device class |
|------|-------------|
| 360×640 | Compact phone |
| 412×915 | Tall phone |
| 673×841 | Foldable |
| 800×1280 | Tablet portrait |
| 1280×800 | Tablet landscape |

---

## 1. First-run setup

- [ ] App installs and launches on all sizes
- [ ] "Set up Linux" onboarding shows rootfs size and progress
- [ ] Download completes with progress bar
- [ ] SHA-256 verification passes (shows "verified")
- [ ] Unpack completes into `filesDir/rootfs/`
- [ ] "Linux environment ready" appears
- [ ] Interrupted download can be resumed (kill and restart)
- [ ] Wrong/corrupt checksum shows a real error (not a crash)

## 2. Language packs

- [ ] Python: install via apk/apt, `python3 --version` works
- [ ] Node.js: `node --version` works
- [ ] OpenJDK: `javac -version` and `java -version` work
- [ ] GCC/G++: `gcc --version` and `g++ --version` work
- [ ] Go: `go version` works
- [ ] Rust: `rustc --version` works
- [ ] PHP: `php --version` works
- [ ] git: `git --version` works
- [ ] make/cmake: `make --version` and `cmake --version` work
- [ ] Install progress is real (not fake)
- [ ] Install errors are real (e.g. no network → clear error message)

## 3. Hello world in each language

- [ ] Python: `python3 hello.py` prints output
- [ ] Node.js: `node hello.js` prints output
- [ ] Java: `javac Hello.java && java Hello` prints output
- [ ] C: `gcc hello.c -o hello && ./hello` prints output
- [ ] C++: `g++ hello.cpp -o hello && ./hello` prints output
- [ ] Go: `go run hello.go` prints output
- [ ] Rust: `rustc hello.rs -o hello && ./hello` prints output
- [ ] PHP: `php hello.php` prints output
- [ ] Bash: `bash hello.sh` prints output

## 4. Run button

- [ ] `.py` → `python3 file.py`
- [ ] `.cpp` → `g++ file.cpp -o out && ./out`
- [ ] `.c` → `gcc file.c -o out && ./out`
- [ ] `.java` → `javac file.java && java FileName`
- [ ] `.js` → `node file.js`
- [ ] `.go` → `go run file.go`
- [ ] `.rs` → `rustc file.rs -o out && ./out`
- [ ] `.php` → `php file.php`
- [ ] `.sh` → `bash file.sh`
- [ ] "Command not found" → offers to install the needed package
- [ ] Run configuration is editable per project and persisted

## 5. Terminal

- [ ] Login shell launches (`/bin/sh` or `/bin/ash`)
- [ ] Multiple concurrent terminal sessions with tabs
- [ ] PTY resize (SIGWINCH) on rotation and split-pane resize
- [ ] Ctrl+C kills an infinite loop (e.g. `while true; do :; done`)
- [ ] Ctrl+D exits the shell
- [ ] Interactive programs work: `vim`, `nano`, `python3` REPL
- [ ] Exit codes shown after command finishes
- [ ] Kill/restart session works
- [ ] Scrollback (10,000 lines) — scroll up to see old output
- [ ] Selection, copy, paste work
- [ ] Font size and color changes apply
- [ ] Extra-keys row: Esc, Tab, Ctrl, Alt, arrows, Home, End, PgUp, PgDn, symbols
- [ ] Hardware keyboard shortcuts work
- [ ] IME (soft keyboard) behaves correctly with terminal
- [ ] Long-running process survives screen rotation (foreground service)

## 6. Editor

- [ ] Syntax highlighting for 18 languages: HTML, CSS, JS, TS/JSX, Python, PHP, Java, Kotlin, C, C++, C#, Rust, Go, SQL, Markdown, JSON, YAML, XML
- [ ] Line numbers shown
- [ ] Bracket matching highlights pairs
- [ ] Auto-close brackets `() [] {} '' ""`
- [ ] Auto-indent on new line
- [ ] Code folding (collapse/expand blocks)
- [ ] Undo / redo
- [ ] Pinch zoom changes font size
- [ ] Word wrap toggle on/off
- [ ] Symbol key bar changes with language
- [ ] Snippets: `sout`, `psvm`, `fori`, `clg`, `ifmain` expand correctly
- [ ] Darcula theme (default) applied
- [ ] IntelliJ Light theme applied
- [ ] Follow-system theme switches with system dark mode

## 7. Project tree

- [ ] Expandable folder tree
- [ ] Create / rename / move / delete files and folders
- [ ] Import (SAF folder → zip) works
- [ ] Export (zip → SAF folder) works
- [ ] Two-way sync with SAF folder, conflict handling
- [ ] Tabs show unsaved markers (dot)
- [ ] Breadcrumbs show current path
- [ ] Recent projects list persists across launches

## 8. Search

- [ ] Find in file (case-sensitive toggle works)
- [ ] Find in file (regex toggle works)
- [ ] Find and replace across project with preview
- [ ] Replace all / replace one works
- [ ] Go to file opens file picker
- [ ] Go to line jumps to line number
- [ ] Search Everywhere command palette opens and finds files/symbols

## 9. Panels

- [ ] Problems panel shows diagnostics (JSON, XML, YAML, Python lint where tools installed)
- [ ] Structure panel shows file outline
- [ ] Autosave works (file saved after edit delay)
- [ ] External-change detection: editor reloads file changed by Linux program

## 10. HTML preview (no WebView)

- [ ] Preview button opens system browser or Chrome Custom Tab
- [ ] Local HTTP server serves the HTML file
- [ ] No WebView is embedded in the app

## 11. Responsive UI

- [ ] Compact (phone): navigation drawer, bottom bar, bottom sheets
- [ ] Medium (tablet portrait/foldable): navigation rail + collapsible sidebar
- [ ] Expanded (tablet landscape/desktop): permanent sidebar + side-by-side terminal with draggable splitter
- [ ] Rotation preserves cursor, scroll, unsaved text, open panels, terminal sessions
- [ ] Multi-window / foldable state preserved
- [ ] Live resize (splitter drag) sends new PTY size
- [ ] Edge-to-edge with correct system bar and IME insets
- [ ] Keyboard open: cursor line, extra-keys row, and terminal prompt stay visible

## 12. Accessibility & performance

- [ ] Touch targets ≥ 48dp
- [ ] Font scale up to 200% works without clipping
- [ ] TalkBack labels on all interactive elements
- [ ] Reduced motion respected (animations disabled)
- [ ] Typing latency < 50 ms on mid-range phone
- [ ] Diagnostics debounced (no typing lag)
- [ ] Lazy lists for project tree and search results
- [ ] Batched terminal rendering (no frame drops)
- [ ] No work on main thread (file I/O, proot, downloads on background dispatchers)

## 13. Honest UI

- [ ] No fake output — all terminal output is real
- [ ] Real errors shown for Android restrictions
- [ ] Clear messages for anything Android prevents (e.g. noexec, background kill)
- [ ] GPL/proot license visible in Settings > License

---

## Sign-off

Tester: ____________________  Date: __________  Device: __________  Size: __________

All items passed: ☐  Issues: ____________________
