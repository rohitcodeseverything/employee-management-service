import { useEffect, useState } from "react";
import EmployeeRow from "./EmployeeRow";
import AddEmployeeForm from "./AddEmployeeForm";
import { authHeader } from "./api";

function EmployeeTable() {
  const [search, setSearch] = useState("");
  const [highOnly, setHighOnly] = useState(false);
  const [employees, setEmployees] = useState([]);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetch("/api/v1/employees", {
      headers: authHeader,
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
        setError("");
        fetch("/api/v1/employees", {
            method: "POST",
            headers: {...authHeader, "Content-Type": "application/json"},
            body: JSON.stringify(newEmployee),
        }).then(
            (response) => {
                if(!response.ok) throw new Error("HTTP " + response.status);
                return response.json();
            }
        )
        .then((saved) => setEmployees((current) => [...current, saved]))
        .catch((err) => setError(err.message));
  }

  function deleteEmployee(id) {
    if (!window.confirm("Delete this employee?")) return;
    setError("");
    fetch("/api/v1/employees/" + id, {
        method: "DELETE",
        headers: authHeader,
    }).then((response) => {
        if(!response.ok) throw new Error("HTTP " + response.status);
        setEmployees((current) => current.filter((e) => e.id !== id));
    })
    .catch((err) => setError(err.message)); 

  }

    function updateSalary(id, newSalary) {
    setError("");
    const employee = employees.find((e) => e.id === id);

    fetch("/api/v1/employees", {
      method: "PUT",
      headers: { ...authHeader, "Content-Type": "application/json" },
      body: JSON.stringify({ ...employee, baseSalary: newSalary }),
    })
      .then((response) => {
        if (!response.ok) throw new Error("HTTP " + response.status);
        return response.json();
      })
      .then((saved) => setEmployees((current) => current.map((e) => (e.id === id ? saved : e))))
      .catch((err) => setError(err.message));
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
      {error && <p>Something went wrong: {error}</p>}
      <table border="1">
        <thead>
          <tr>
            <th>Name</th>
            <th>Department</th>
            <th>Salary</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          {visible.map((employee) => (
            <EmployeeRow
              key={employee.id}
              id={employee.id}
              onDelete={deleteEmployee}
              onUpdate={updateSalary}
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
