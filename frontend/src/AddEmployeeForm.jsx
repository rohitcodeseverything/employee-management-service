import { useState } from "react";

function AddEmployeeForm({ onAdd }) {
  const [name, setName] = useState("");
  const [department, setDepartment] = useState("ENGINEERING");
  const [salary, setSalary] = useState("");
  const [type, setType] = useState("DEVELOPER");
  const [extra, setExtra] = useState("");

  function handleSubmit(event) {
    event.preventDefault();
    if (name.trim() === "" || salary === "" || extra.trim() === "") return;
    const extraField = {
      DEVELOPER: "primaryLanguage",
      MANAGER: "teamSize",
      INTERN: "mentorName",
    }[type];

    onAdd({
      type: type,
      name: name.trim(),
      department: department,
      baseSalary: Number(salary),
      hireDate: new Date().toISOString().slice(0, 10),
      status: "ACTIVE",
      [extraField]: type === "MANAGER" ? Number(extra) : extra,
    });
    setName("");
    setSalary("");
    setExtra("");
  }

  return (
    <form onSubmit={handleSubmit}>
      <select
        value={type}
        onChange={(e) => {
          setType(e.target.value);
          setExtra("");
        }}
      >
        <option value="DEVELOPER">Developer</option>
        <option value="MANAGER">Manager</option>
        <option value="INTERN">Intern</option>
      </select>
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
      <input
            type={type === "MANAGER" ? "number" : "text"}
            placeholder={type === "DEVELOPER" ? "Language" : type === "MANAGER" ? "Team size" : "Mentor name"}
            value={extra}
            onChange={(e) => setExtra(e.target.value)}
      />
      <button type="submit">Add employee</button>
    </form>
  );
}

export default AddEmployeeForm;
