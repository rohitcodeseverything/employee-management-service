import { useEffect, useState } from "react";
import EmployeeRow from "./EmployeeRow";
import AddEmployeeForm from "./AddEmployeeForm";

function EmployeeTable() {
  const [search, setSearch] = useState("");
  const [highOnly, setHighOnly] = useState(false);
  const [employees, setEmployees] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetch("/api/v1/employees", {
      headers: { Authorization: "Basic " + btoa("john:test123") },
    })
      .then((response) => {
        if (!response.ok) throw new Error("HTTP " + response.status);
        return response.json();
      })
      .then((data) => setEmployees(data))
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, []);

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
      {error && <p>Could not load: {error}</p>}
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
      {loading && <p>Loading...</p>}
      {!loading && !error && visible.length === 0 && <p>No employees found.</p>}
    </div>
  );
}

export default EmployeeTable;
