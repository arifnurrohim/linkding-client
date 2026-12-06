# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.8] - 2026-12-06

### Changed

- Favicons are now off by default, so bookmark hostnames are not sent to
  Google unless the feature is explicitly enabled.
- Added Fastlane metadata for app store listings.

## [1.0.7] - 2026-12-05

### Added

- Swipe animation and selection hint when swiping a bookmark left or right.
- Bulk **Share** and **Unshare** actions for selected bookmarks.
- Swipe a bookmark left or right to select it for bulk actions.
- **Do nothing** option for single tap and long press gestures.
- Renamed the app to **LinkDing-Client**.

### Changed

- Release builds are now signed with a new key. Uninstall any previous LinkDing
  build before installing 1.0.7.

## [1.0.6] - 2026-12-04

### Added

- **Open with** support: choose a browser/app each time a link is opened, via a
  setting or a configurable gesture.
- Configurable **single tap** and **long press** actions for bookmarks: open
  link, open with, select bookmarks, or show the actions menu.
- **Multi-select** bookmarks with a contextual bar for bulk add tags, bulk edit
  (read/unread, archive/unarchive), and bulk delete.

### Fixed

- Long-pressing a bookmark with **Select bookmarks** now stays selected instead
  of toggling back immediately.
- **Open with** now lists every installed app that can open the link, instead of
  only the default browser.

## [1.0.5] - 2026-11-19

### Added

- **Backup and restore accounts** in **Settings → Accounts**.
- Backup writes an XML file named like
  `LinkdingBackup_2026-11-19_at_23-18-19.xml` containing saved account names,
  server URLs, API tokens, and certificate settings.
- Restore merges accounts from a Linkding backup file into the saved accounts
  without removing existing ones.
- Link to the project repository from **Settings → About**.
- **Restore accounts from backup** directly on the first-launch screen.

### Notes

- Backup files contain API tokens in plain text. Store them securely.

## [1.0.4] - 2026-11-14

### Added

- **QuickSave** share target: save a shared link directly from the Android
  share sheet without opening the bookmark editor.
- QuickSave defaults in **Settings → QuickSave** for saving links as unread,
  shared, and/or archived.
- Optional account name for each server URL and API token, shown in
  **Settings → Accounts**.

## [1.0.3] - 2026-11-08

### Fixed

- Accounts are now identified by server URL **and** API token. Connecting the
  same server URL with a different token adds a separate saved account instead
  of overwriting the existing one.
- Switching and removing accounts respects the exact server/token pair, so
  accounts sharing a URL stay independent.

## [1.0.2] - 2026-11-08

### Added

- Saved accounts: multiple Linkding servers and API tokens can be stored on the
  device and switched from **Settings → Accounts**.
- **Add account** flow in Settings to connect another server without losing the
  current one.
- Existing configured servers are migrated into the saved account list
  automatically.

### Changed

- **Disconnect** now forgets only the active account and switches to another
  saved account when one is available.
- Activity and About screen report version `1.0.2`.

## [1.0.0] - 2026-11-08

### Added

- Initial release.
- Browse, search, filter, sort, and paginate Linkding bookmarks.
- Add and edit bookmarks with tags, notes, and unread/shared/archived state.
- Open, share, copy, archive, delete, and mark bookmarks read or unread.
- Receive links from the Android share sheet.
- Browse and search tags.
- Four Catppuccin flavors and fourteen accent colors with live preview.
- Optional favicons and self-signed certificate support.

[1.0.8]: https://github.com/arifnurrohim/linkding-client/compare/v1.0.7...v1.0.8
[1.0.7]: https://github.com/arifnurrohim/linkding-client/compare/v1.0.6...v1.0.7
[1.0.6]: https://github.com/arifnurrohim/linkding-client/compare/v1.0.5...v1.0.6
[1.0.5]: https://github.com/arifnurrohim/linkding-client/compare/v1.0.4...v1.0.5
[1.0.4]: https://github.com/arifnurrohim/linkding-client/compare/v1.0.3...v1.0.4
[1.0.3]: https://github.com/arifnurrohim/linkding-client/compare/v1.0.2...v1.0.3
[1.0.2]: https://github.com/arifnurrohim/linkding-client/compare/v1.0.0...v1.0.2
[1.0.0]: https://github.com/arifnurrohim/linkding-client/releases/tag/v1.0.0
