# PowerShell helper: remove tracked files under target/ and commit
# Usage: .\scripts\remove-target-from-git.ps1
# This script assumes git is installed and you're in the repo root.

if (-not (Test-Path .git)) {
    Write-Error "Current directory is not a git repository. Run from project root."
    exit 1
}

Write-Output "Removing tracked files under target/ from git index and filesystem..."

# Try to remove target/ from git index (keeps local copies staged for deletion)
git rm -r --cached target 2>$null
if ($LASTEXITCODE -eq 0) {
    Write-Output "Removed tracked target/ from index."
} else {
    Write-Warning "git rm --cached did not remove tracked files (maybe target/ wasn't tracked)."
}

# Ensure .gitignore contains an entry for target/
$gitignore = ".gitignore"
if (-not (Test-Path $gitignore)) {
    "# Ignore build artifacts" | Out-File -FilePath $gitignore -Encoding utf8
    Add-Content $gitignore "/target/"
    Write-Output "Created .gitignore and added /target/."
} else {
    $content = Get-Content $gitignore -Raw
    if ($content -notmatch "(^|\n)\s*/?target/\s*(\n|$)") {
        Add-Content $gitignore "`n/target/"
        Write-Output "Appended /target/ to .gitignore"
    } else {
        Write-Output ".gitignore already ignores target/."
    }
}

# Stage changes (including deletions) and commit
git add -A
git commit -m "chore: remove compiled artifacts from repo and ignore target/" 2>$null
if ($LASTEXITCODE -eq 0) {
    Write-Output "Committed changes (removed tracked target/ and updated .gitignore)."
} else {
    Write-Warning "No changes to commit or commit failed. Run 'git status' to inspect the state."
}

# Finally, remove the local target directory if present
if (Test-Path target) {
    try {
        Remove-Item -Recurse -Force target -ErrorAction Stop
        Write-Output "Deleted local ./target/ directory"
    } catch {
        Write-Warning "Failed to delete local target/: $_"
    }
} else {
    Write-Output "No local target/ directory present."
}
