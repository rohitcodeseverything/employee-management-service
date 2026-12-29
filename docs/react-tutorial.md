# React Tutorial — Employee Management UI

A beginner-friendly, step-by-step guide to building a React app for this Spring Boot service.

**Progress:** Lesson 0 ✅ · Lesson 1 ✅ · Lesson 2 ✅ · Lesson 3 ✅ · Lesson 4 ✅ · Lesson 5 ✅ · Lesson 6 ✅ · Lesson 7 ✅ · Lesson 8 ✅ · Lesson 9 ⏭ next

---

## The big picture

Think of a **restaurant**:

| Restaurant | Our project |
|---|---|
| The **kitchen**, where food is made | Spring Boot (already done) |
| The **pantry** | MySQL |
| The **dining room** customers see | The React app (we build this) |
| The **waiter** carrying orders back and forth | The REST API |

```
 🧑 you ──▶ 🖥️ React app ──"give me employees"──▶ ☕ Spring Boot ──▶ 🗄️ MySQL
                        ◀────── JSON ───────────
```

## 8-day plan

Each lesson gets its own branch, cut from the previous lesson's branch, so the app grows.

| Day | Date | Lesson | Branch | What you will see |
|---|---|---|---|---|
| 1 | 21 Dec | 0. Setup | `react/00-setup` | Tools ready |
| 1 | 21 Dec | 1. HTML, CSS, JavaScript basics | `react/01-web-basics` | A plain web page |
| 2 | 22 Dec | 2. First React app, components, JSX | `react/02-components` | Your app runs in the browser |
| 2 | 22 Dec | 3. Props | `react/03-props` | Reusable employee cards |
| 3 | 23 Dec | 4. Lists and keys | `react/04-lists` | An employee table (sample data) |
| 3 | 23 Dec | 5. State and events | `react/05-state` | Buttons and search that react |
| 4 | 24 Dec | 6. Conditional rendering and forms | `react/06-forms` | An "add employee" form |
| 5 | 25 Dec | 7. `useEffect` and calling the API | `react/07-fetch` | Real data from Spring Boot |
| 6 | 26 Dec | 8. Create, update, delete | `react/08-crud` | The app changes the database |
| 6 | 26 Dec | 9. Routing (several pages) | `react/09-router` | An employee detail page |
| 7 | 27 Dec | 10. Login, roles and context | `react/10-auth` | john, mary, susan see different buttons |
| 8 | 28 Dec | 11. Custom hooks, styling, build | `react/11-polish` | A finished app |

### How every lesson works

1. I explain the idea with an everyday example.
2. We write a small amount of code, and you type the important parts.
3. You run it and tell me what you see.
4. You do a tiny exercise and explain the idea back in your own words.
5. We commit, then start the next branch.

---

## Lesson 0 — Setup

### The words you will hear

| Word | Like you're 5 | What it really is |
|---|---|---|
| **HTML** | The **skeleton** of a page | Says what is there: a heading, a button, a table |
| **CSS** | The **clothes** | Says how it looks: colour, size, spacing |
| **JavaScript** | The **muscles** | Makes things happen when you click |
| **React** | **LEGO bricks** for web pages | A JavaScript library: build small pieces, snap them together |
| **Node.js** | An **engine** that runs JavaScript outside the browser | Needed to run the React tools |
| **npm** | An **app store** for code | Downloads React and other packages; comes with Node |
| **Vite** | The **workbench** | Creates the project and shows your changes instantly |
| **VS Code** | Your **notebook** | Where you write code |
| **DevTools** | **X-ray glasses** | Lets you look inside a web page |

### What you need

| Tool | On this Mac | Action |
|---|---|---|
| Node.js | v25.3.0 | Nothing for now |
| npm | 11.7.0 | Nothing |
| Git | 2.55.0 | Nothing |
| VS Code | 1.131.0 | Add one extension |
| Brave (a Chrome-based browser) | installed | Add React Developer Tools |
| Docker | 28.3.0 | Needed from Lesson 7, to run the backend |

Node 25 is not a long-term support (LTS) release. If a tool complains about the Node version
later, we switch to an LTS one.

### Install commands (Mac and Windows)

Install only what you are missing. On Mac, use **Terminal** with [Homebrew](https://brew.sh).
On Windows 10 or 11, use **PowerShell** with `winget`, which is built in.

| Tool | Mac | Windows |
|---|---|---|
| Node.js and npm | `brew install node` | `winget install OpenJS.NodeJS.LTS` |
| Git | `brew install git` | `winget install Git.Git` |
| VS Code | `brew install --cask visual-studio-code` | `winget install Microsoft.VisualStudioCode` |
| Brave | `brew install --cask brave-browser` | `winget install Brave.Brave` |
| Docker Desktop | `brew install --cask docker-desktop` | `winget install Docker.DockerDesktop` |

After installing on Windows, close PowerShell and open it again so it finds the new tools.

Check what you have (same on both):

```bash
node -v
npm -v
git --version
code --version
docker --version
```

Install the Prettier extension (same on both):

```bash
code --install-extension esbenp.prettier-vscode
```

On Mac, if `code` is not found: in VS Code press `Cmd+Shift+P` and run
**Shell Command: Install 'code' command in PATH**.

| Shortcut | Mac | Windows |
|---|---|---|
| VS Code Extensions | `Cmd+Shift+X` | `Ctrl+Shift+X` |
| Browser DevTools | `Cmd+Option+I` | `F12` or `Ctrl+Shift+I` |

### Your turn

1. In a terminal, check the tools:

   ```bash
   node -v
   ```

   ```bash
   npm -v
   ```

2. In VS Code, open Extensions (see the shortcut table) and install **Prettier - Code formatter**.
3. In Brave, install **React Developer Tools** (by Meta) from the Chrome Web Store.
4. Play with X-ray glasses: open any website, open DevTools, click the **Elements** tab
   and hover over the lines. Each line lights up a part of the page. That is HTML.
5. Type a sum in the **Console** tab, such as `2 + 3`, and press Enter. That is JavaScript.

### Check yourself

1. Which one is the skeleton, the clothes, and the muscles?
2. In the restaurant, what is React and what is Spring Boot?
3. What does npm do?

---

## Lesson 1 — HTML, CSS and JavaScript basics

The practice files live in `web-basics/`. No React yet.

### Part A: HTML (the skeleton)

HTML is made of **boxes with name tags**. A box opens with a tag and closes with a tag:

```
<h1>     Employee Management     </h1>
 open          content           close (note the /)
```

| Tag | Meaning |
|---|---|
| `<html>` | The whole page |
| `<head>` | Information about the page, such as the tab title |
| `<body>` | Everything you can see |
| `<h1>`, `<h2>` | Big heading, smaller heading |
| `<p>` | Paragraph |
| `<table>`, `<tr>`, `<th>`, `<td>` | Table, row, header cell, normal cell |
| `<button>` | Button (does nothing until we add JavaScript) |

Boxes go **inside** other boxes, like nesting dolls. `border="1"` is an **attribute**: an extra
setting written on the opening tag.

Open the page from the repo folder. Mac:

```bash
open -a "Brave Browser" web-basics/index.html
```

Windows (PowerShell):

```bash
start web-basics\index.html
```

**Exercise:** add a second employee row, add a `Salary` column, and change the tab title.
Save, then refresh the browser.

### Part B: CSS (the clothes)

A CSS rule says **who** to dress and **what** they wear:

```css
h1 {              /* who: every h1 */
  color: navy;    /* what: property: value; */
}
```

`index.html` loads the clothes with `<link rel="stylesheet" href="style.css" />` in `<head>`.

| Property | Changes |
|---|---|
| `color` | Text colour |
| `background-color` | Colour behind the text |
| `font-family` | The lettering style |
| `padding` | Space **inside** a box, around its content |
| `margin` | Space **outside** a box, between it and others |

A **class** is a name sticker for dressing only some boxes: write `class="primary"` in HTML and
`.primary { ... }` (with a dot) in CSS.

**Exercise:** change the page font, give table cells padding, and colour only the button using a class.

### Part C: JavaScript (the muscles)

| Idea | Like you're 5 | Example |
|---|---|---|
| Variable | A labelled box | `const name = "Meera";` |
| Object | A box with labelled compartments | `{ name: "Meera", baseSalary: 5000 }` |
| Array | A row of boxes | `[1, 2, 3]` |
| Function | A recipe you can reuse | `function addRow(employee) { ... }` |
| Arrow function | A short way to write a recipe | `(x) => x * 2` |
| Event | "When this happens, do that" | `button.addEventListener("click", ...)` |

`<script src="script.js"></script>` sits at the end of `<body>`, so the page exists before the
script looks for the button.

`map` turns every item into something new; `filter` keeps only some items. React uses both a lot:

```js
const people = [{ name: "Asha", salary: 10000 }, { name: "Rohit", salary: 2000 }];
people.map((p) => p.name);              // ["Asha", "Rohit"]
people.filter((p) => p.salary > 5000);  // [Asha's object]
```

---

## Lesson 2 — First React app, components and JSX

### Part A: create and run the app

Run from the repo folder. Mac:

```bash
npm create vite@latest frontend -- --template react --no-interactive
```

Windows (PowerShell):

```bash
cmd /c "npm create vite@latest frontend -- --template react --no-interactive"
```

Then, on both:

```bash
cd frontend
```

```bash
npm install
```

```bash
npm run dev
```

Open the address it prints (usually http://localhost:5173). `Ctrl+C` stops it.

| File | Like you're 5 |
|---|---|
| `index.html` | An empty plate: just `<div id="root">` |
| `src/main.jsx` | The waiter who puts your app on the plate |
| `src/App.jsx` | Your first LEGO brick (a component) |
| `package.json` | The shopping list of packages |
| `node_modules/` | The shopping itself (never committed) |

A **component** is a JavaScript function that returns what to show. It looks like HTML but is
called **JSX**. Its name starts with a capital letter, and it returns **one** outer box.

**Exercise:** replace everything in `src/App.jsx` with your own small `App` component.

### Part B: several components

```
App
├── Header
├── EmployeeTable
└── Footer
```

Each component lives in its own file. `export default` shares it, `import` brings it in, and
`<Header />` puts it on the page.

**Capital letters matter.** `<footer>` is an ordinary HTML tag; `<Footer />` is your component.
Using `<Footer>` inside `Footer` makes it call itself forever, and the page goes blank.

---

## Lesson 3 — Props

**Props** are the details you hand to a component. One brick, many different results, like one
cookie cutter with different icing.

```jsx
<EmployeeRow name="Asha" department="Engineering" />   // giving

function EmployeeRow({ name, department }) {           // receiving
  return (
    <tr>
      <td>{name}</td>
      <td>{department}</td>
    </tr>
  );
}
```

- `{ }` in JSX means "put the JavaScript value here".
- Text is passed in quotes (`name="Asha"`); numbers go in braces (`salary={10000}`).
- Props flow **down**, parent to child, and the child does not change them.

**Exercise:** add a `salary` prop and a Salary column.

---

## Lesson 4 — Lists and keys

Keep the data in an **array**, and let `map` make one row per item.

```jsx
{employees.map((employee) => (
  <EmployeeRow
    key={employee.id}
    name={employee.name}
    department={employee.department}
    salary={employee.baseSalary}
  />
))}
```

- `map` turns each employee object into a row.
- `key` is a **name tag** so React can tell rows apart. Use a unique, stable value such as the id.
- `filter` keeps only some items: `employees.filter((e) => e.baseSalary > 5000)`.

The sample data uses the same field names as the Spring Boot API.

**Exercise:** add a fourth employee, then show only those earning more than 5000.

---

## Lesson 5 — State and events

**State** is a component's memory. When it changes, React draws the component again.

```jsx
import { useState } from "react";

const [search, setSearch] = useState("");   // value, changer, starting value
```

An **event** is something the user does, such as typing or clicking:

```jsx
<input value={search} onChange={(event) => setSearch(event.target.value)} />
```

- Change state only with its changer (`setSearch`), never with `search = ...`.
- Values worked out from state, such as the filtered list, need no state of their own.

**Exercise:** add a button that switches between all employees and high earners.

**Keys must be unique.** Two rows with the same `key` can leave a "ghost" row behind when the list
is filtered. The browser Console warns about it.

---

## Lesson 6 — Conditional rendering and forms

### Part A: conditional rendering

Show different things depending on state.

| Pattern | Meaning |
|---|---|
| `{condition ? "A" : "B"}` | If yes show A, otherwise B |
| `{condition && <p>Hi</p>}` | Show only if yes |

```jsx
{highOnly ? "Show everyone" : "High earners"}
{visible.length === 0 && <p>No employees found.</p>}
```

### Part B: forms and passing a function down

Each input keeps its value in state (a **controlled input**).

A child cannot change its parent's state, so the parent passes it a function, like a walkie-talkie:

```jsx
<AddEmployeeForm onAdd={addEmployee} />   // parent gives
function AddEmployeeForm({ onAdd }) { ... onAdd(newEmployee) ... }   // child calls
```

- `event.preventDefault()` stops the browser reloading the page on submit.
- Never change a list in state directly. Make a new one: `setEmployees([...employees, newOne])`.
- Added employees vanish on refresh until we connect the API.

**Exercise:** refuse an empty name and show a message.

---

## Lesson 7 — `useEffect` and calling the API

Start the backend from the repo folder (Docker Desktop open):

```bash
docker compose up -d --build
```

**Proxy** (`frontend/vite.config.js`): the browser talks only to Vite, and Vite passes `/api`
requests to Spring Boot, so no CORS setup is needed.

```js
server: { proxy: { "/api": { target: "http://localhost:8080" } } },
```

**`useEffect`** runs code after the component appears. `[]` means "only on first appearance"
(in development, React's StrictMode runs it twice on purpose).

```jsx
useEffect(() => {
  fetch("/api/v1/employees", { headers }).then(...);
}, []);
```

`fetch` answers later (a **promise**): `.then` handles the answer, `.catch` the failure.
The sample login is written in the code for now; Lesson 10 replaces it with a login form.

**Exercise:** show "Loading..." while waiting.

---

## Lesson 8 — Create, update, delete

| Action | HTTP method | Address |
|---|---|---|
| Read | `GET` | `/api/v1/employees` |
| Create | `POST` | `/api/v1/employees` |
| Update | `PUT` | `/api/v1/employees` |
| Delete | `DELETE` | `/api/v1/employees/{id}` |

### Part A: create with POST

- `body: JSON.stringify(object)` turns a JavaScript object into text to send.
- `Content-Type: application/json` tells the server what the text is.
- Add the employee the **server returns**: it has the real `id`.
- The API needs `type`, and one field for that type: `primaryLanguage` (Developer),
  `teamSize` (Manager) or `mentorName` (Intern).
- `frontend/src/api.js` keeps the test login in one place until Lesson 10.

### Part B: delete

- The row gets an `onDelete` function from the table and calls it with its own `id`.
- `DELETE` answers `204 No Content`, so there is no JSON to read.
- After it succeeds, keep everyone except that id: `current.filter((e) => e.id !== id)`.
- `onClick={() => onDelete(id)}` waits for the click; `onClick={onDelete(id)}` would run immediately.

### Part C: update with PUT

- The row has its own state: is it being edited, and what has been typed.
- `PUT` sends the **whole** employee, with the changed field: `{ ...employee, baseSalary: newSalary }`.
- `map` swaps the old employee for the one the server returns.
