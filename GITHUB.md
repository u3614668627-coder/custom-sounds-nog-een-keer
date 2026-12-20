# Putting Sound Swap on GitHub (step by step)

GitHub is a website where you store and share code and keep track of versions.
A bonus: this project builds itself into a `.jar` there, so you do not need a JDK to make the mod.

## 0. Preparation (once)
1. Create a free account on **github.com**.
2. Unzip the zip. The folder contains `build.gradle`, `src`, `README.md`, and so on.
   **The contents of that folder (with `build.gradle` directly inside) is what you put on GitHub.**
3. Optional: open `src/main/resources/fabric.mod.json` and put your own name under `authors`.

## 1. Upload with GitHub Desktop (easiest)
1. Download **GitHub Desktop** (desktop.github.com) and sign in with your account.
2. Choose **File > Add local repository** and select the folder.
3. It says "this directory does not appear to be a Git repository"? Click **create a repository**, then **Create repository**.
4. At the bottom left, type a summary such as `First version` and click **Commit to main**.
5. Click **Publish repository** at the top.
   - Name: `soundswap`
   - Untick **Keep this code private** if everyone may see it, leave it ticked if only you should have access.
6. Done. Your code is now at `https://github.com/YOURNAME/soundswap`.

## 1b. Alternative: with the terminal
Install **Git** (git-scm.com). On github.com click **+ > New repository** at the top right, name it `soundswap`,
choose Public or Private and leave all the checkboxes (README, .gitignore, license) **unticked**. Then run this in the project folder:

```
git config --global user.name "Your Name"
git config --global user.email "you@example.com"

git init
git add .
git commit -m "First version of Sound Swap"
git branch -M main
git remote add origin https://github.com/YOURNAME/soundswap.git
git push -u origin main
```
(You only need the first two lines once. `git push` opens a sign-in window in your browser.)

## 1c. Alternative: drag and drop on the website (nothing to install)
On the empty repository page click **uploading an existing file** and drag the *contents* of the folder into it.
Select everything inside the folder with **Ctrl+A** and drag it all in one go. Do not drag the folder itself, or everything ends up in a subfolder.
Hidden folders such as `.github` are sometimes skipped (mostly on Mac), and then the automatic build does not work.
If that happens, use GitHub Desktop or the terminal instead.

## 2. Let GitHub build the jar
As soon as your code is on GitHub, a build starts automatically:
1. On your repository go to the **Actions** tab.
2. Click the top run. A green check means it worked (a red cross means there is an error, click it to read the message).
3. At the bottom of the run, under **Artifacts**, there is a download called `soundswap-jar`. It contains the mod jar.
   (Do not use a file with `-sources` in its name.)

## 3. Make a release (a nice download page)
On the repository page: **Releases > Draft a new release** (or "Create a new release").
1. Under *Choose a tag* type `v1.0.0` and choose **Create new tag**.
2. Give it a title, for example `Sound Swap 1.0.0`, and click **Publish release**.
3. After a minute GitHub builds the mod and the jar is attached to the release for download.

You can also do it from the terminal: `git tag v1.0.0` and then `git push origin v1.0.0`.

## 4. Uploading changes later
- **GitHub Desktop**: change files, write a summary at the bottom left, click **Commit to main** and then **Push origin**.
- **Terminal**:
  ```
  git add .
  git commit -m "What you changed"
  git push
  ```
- **Website**: **Add file > Upload files**, drag the changed files in (files with the same name are overwritten) and click **Commit changes**.

For a new release, first raise `version=` in `gradle.properties` (for example `1.1.0`) and create a new tag (`v1.1.0`).

## 5. Tips and common problems
- **What is not uploaded?** `build/`, `.gradle/` and `run/` are in `.gitignore`, you do not need to upload them.
- **Your personal sounds** live in `.minecraft/config/soundswap/` and do not belong in the repository.
- **"gradlew: No such file" or "build.gradle not found"?** The files are not in the right place in the repository.
  Upload the *contents* of the unzipped folder (not the folder itself), so `build.gradle`, `src` and `.github` are directly in the root.
- **Push rejected / sign-in failed?** Sign in again via GitHub Desktop, or create a *Personal access token*
  (GitHub > Settings > Developer settings) and use that as your password.
- **Build red in Actions?** Open the run, copy the error message and fix the code (or send the message to Claude).
- **License:** the project uses CC0 (anyone may do anything with it). If you do not want that, replace the `LICENSE` file.
- **Other people's sounds:** only put sounds in the repository that you have the rights to. That includes soundtracks.
