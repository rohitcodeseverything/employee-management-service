import { useState } from "react";
import EmployeeRow from "./EmployeeRow";
import AddEmployeeForm from "./AddEmployeeForm";

const initialEmployees = [
  { id: 1, name: "Asha", department: "ENGINEERING", baseSalary: 10000 },
  { id: 2, name: "Rohit", department: "FINANCE", baseSalary: 4000 },
  { id: 3, name: "Virat", department: "SALES", baseSalary: 7000 },
];

function EmployeeTable() {
  const [search, setSearch] = useState("");
  const [highOnly, setHighOnly] = useState(false);
  const [employees, setEmployees] = useState(initialEmployees);
  function addEmployee(newEmployee) {
    setEmployees([
      ...employees,
      {
        ...newEmployee,
        id: Date.now(),
      },
    ]);
  }


  const visible = employees
    .filter((e) => e.name.toLowerCase().includes(search.toLowerCase()))
    .filter((e) => !highOnly || e.baseSalary > 5000);

  return (
    <div>
      <AddEmployeeForm onAdd={addEmployee} />  
      <input
        placeholder="Search by name"
        value={search}
        onChange={(event) => setSearch(event.target.value)}
      />
      <button onClick={() => setHighOnly(!highOnly)}>
        {highOnly ? "Show everyone" : "High Earners"}
      </button>
      <table border="1">
        <thead>
          <tr>
            <th>Name</th>
            <th>Department</th>
            <th>Salary</th>
          </tr>
        </thead>
        <tbody>
          {visible.map((employee) => (
            <EmployeeRow
              key={employee.id}
              name={employee.name}
              department={employee.department}
              salary={employee.baseSalary}
            />
          ))}
        </tbody>
      </table>
      {visible.length === 0 && <p>No employees found.</p>}
    </div>
  );
}

export default EmployeeTable;
