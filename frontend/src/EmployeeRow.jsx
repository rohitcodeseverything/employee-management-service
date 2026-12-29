import { useState } from "react";

function EmployeeRow({ id, name, department, salary, onDelete, onUpdate }) {
  const [editing, setEditing] = useState(false);
  const [newSalary, setNewSalary] = useState(salary);

  function startEdit() {
    setNewSalary(salary);
    setEditing(true);
  }

  function save() {
    if (newSalary === "") return;
    onUpdate(id, Number(newSalary));
    setEditing(false);
  }

  return (
    <tr>
      <td>{name}</td>
      <td>{department}</td>
      <td>
        {editing ? (
          <input type="number" value={newSalary} onChange={(e) => setNewSalary(e.target.value)} />
        ) : (
          salary
        )}
      </td>
      <td>
        {editing ? (
          <>
            <button onClick={save}>Save</button>
            <button onClick={() => setEditing(false)}>Cancel</button>
          </>
        ) : (
          <>
            <button onClick={startEdit}>Edit</button>
            <button onClick={() => onDelete(id)}>Delete</button>
          </>
        )}
      </td>
    </tr>
  );
}

export default EmployeeRow;