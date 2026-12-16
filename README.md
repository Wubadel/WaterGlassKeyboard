# Social Video Downloader

A small Android app that downloads **direct HTTP/HTTPS video file URLs** to the device's public Downloads folder using Android's DownloadManager.

## Scope and limitations
- Intended for direct video-file URLs that you own or are authorized to download.
- Does not extract media from social-media webpage URLs.
- Does not bypass login, paywalls, access controls, DRM, or platform download restrictions.
- Some servers reject DownloadManager requests, require authentication, or provide streaming playlists rather than a direct file. Those links may not work.

## Build with GitHub Actions
1. Create a new GitHub repository, or use an existing empty repository.
2. Upload the contents of this ZIP to the repository root (the `.github` folder must be included).
3. Commit the files to the `main` branch.
4. Open the repository's **Actions** tab.
5. Select **Build Android APK** and open the latest run.
6. When the run succeeds, scroll to **Artifacts** and download `SocialVideoDownloader-debug-apk`.
7. Extract the ZIP artifact. It contains `app-debug.apk`.

## Install
Transfer `app-debug.apk` to your Android phone, open it, and follow Android's installation prompts. Only install APKs you built or otherwise trust.
