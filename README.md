# Inventory / Stock Manager

A Java + JavaFX desktop application that stores data in a CSV file (no database).

## Requirements

- JDK 17 or higher (21 recommended)
- JavaFX SDK 17 or 21
- Git

## Compile and run (Windows Command Prompt)

Run these inside the project folder, after the `.java` files have been added.
Change the JavaFX path if yours is different.

```
javac --module-path "C:\javafx-sdk-21\lib" --add-modules javafx.controls *.java
java --module-path "C:\javafx-sdk-21\lib" --add-modules javafx.controls InventoryApp
```

## Team workflow

Do not commit directly to `main`. Use one branch for each task.

1. Get the latest code:
   ```
   git switch main
   git pull
   ```
2. Create your branch:
   ```
   git switch -c feature/your-task
   ```
3. Write your code, then compile and run it.
4. Save and upload your work:
   ```
   git status
   git add .
   git commit -m "Describe what you changed"
   git push -u origin feature/your-task
   ```
5. On GitHub, open a Pull Request into `main`.
6. A teammate reviews it and merges it.
7. Everyone runs step 1 again before starting the next task.

## If there is a merge conflict

On your branch, with your work committed:

```
git pull origin main
```

Open the files Git lists. Keep the correct code and delete the
`<<<<<<<`, `=======` and `>>>>>>>` lines. Compile and run, then:

```
git add .
git commit -m "Resolve merge conflict"
git push
```

## Team rules

- `main` must always compile and run.
- Make small commits with clear messages.
- Tell the team before editing a file someone else is working on.
