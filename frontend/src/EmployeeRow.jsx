function EmployeeRow({ name, department, salary }) {
  return (
    <tr>
      <td>{name}</td>
      <td>{department}</td>
      <td>{salary}</td>
    </tr>
  );
}

export default EmployeeRow;