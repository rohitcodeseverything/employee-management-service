// An object: one employee, shaped like the JSON your Spring Boot API sends
const newEmployee = { name: "Virat", department: "SPORTS", baseSalary: 2000 };

// Find things on the page and give them names
const table = document.querySelector("table");
const button = document.querySelector(".primary");

// A function: a recipe we can run again and again
function addRow(employee) {
  const row = table.insertRow();
  row.insertCell().textContent = employee.name;
  row.insertCell().textContent = employee.department;
  row.insertCell().textContent = employee.baseSalary;
}

// An event: "when the button is clicked, run this"
button.addEventListener("click", () => {
  addRow(newEmployee);
});
