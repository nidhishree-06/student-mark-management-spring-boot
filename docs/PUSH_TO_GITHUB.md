# Push to GitHub

Follow these steps to push this repository to your GitHub account.

> **Note:** Make sure `.env` is never committed (it is already listed in `.gitignore`).

---

## 1. Create an Empty GitHub Repository

1. Sign in to GitHub and create a **new repository** named `student-mark-management`.
2. **Do NOT** initialize it with a `README`, `.gitignore`, or license (this repo already has its own commit history).

---

## 2. Push from Your Terminal

Run these commands in the project root directory (`student-mark-management`):

```bash
git status
git branch -M main
git remote add origin https://github.com/<your-username>/student-mark-management.git
git push -u origin main
```

Replace `<your-username>` with your GitHub username.

---

## 3. Authentication Options

### Option A: GitHub CLI (Recommended)

If you have the GitHub CLI (`gh`) installed:

```bash
gh auth login
git push -u origin main
```

### Option B: Personal Access Token (PAT)

GitHub no longer accepts account passwords for HTTPS `git push`:

1. Go to GitHub **Settings → Developer settings → Personal access tokens → Tokens (classic)** (or Fine-grained tokens).
2. Generate a token with the `repo` scope.
3. When `git push` prompts for your password, paste the **Personal Access Token** instead.

### Option C: SSH

If you have an SSH key configured on GitHub:

```bash
git remote set-url origin git@github.com:<your-username>/student-mark-management.git
git push -u origin main
```
