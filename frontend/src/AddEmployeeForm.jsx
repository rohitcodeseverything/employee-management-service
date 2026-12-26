import { useState } from "react";

function AddEmployeeForm({ onAdd }) {
  const [name, setName] = useState("");
  const [department, setDepartment] = useState("ENGINEERING");
  const [salary, setSalary] = useState("");

  function handleSubmit(event) {
    event.preventDefault();
    if (name === "") return;
    onAdd({
      name: name,
      department: department,
      baseSalary: Number(salary),
    });
    setName("");
    setSalary("");
  } 

  return (
    <form onSubmit={handleSubmit}>
      <input
        placeholder="name"
        value={name}
        onChange={(e) => setName(e.target.value)}
      />
      <select
        value={department}
        onChange={(e) => setDepartment(e.target.value)}
      >
        <option value="ENGINEERING">Engineering</option>
        <option value="SALES">Sales</option>
        <option value="FINANCE">Finance</option>
      </select>
      <input
        type="number"
        placeholder="Salary"
        value={salary}
        onChange={(e) => setSalary(e.target.value)}
      />
      <button type="submit">Add employee</button>
    </form>
  );
}

export default AddEmployeeForm;
