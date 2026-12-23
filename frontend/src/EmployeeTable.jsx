import EmployeeRow from "./EmployeeRow";

const employees = [
  { id: 1, name: "Asha", department: "ENGINEERING", baseSalary: 10000 },
  { id: 2, name: "Rohit", department: "FINANCE", baseSalary: 4000 },
  { id: 3, name: "Virat", department: "SALES", baseSalary: 7000 },
];

function EmployeeTable() {
  return (
    <table border="1">
      <thead>
        <tr>
          <th>Name</th>
          <th>Department</th>
          <th>Salary</th>
        </tr>
      </thead>
      <tbody>
        {employees
        .filter((e) => e.baseSalary > 5000)
        .filter((e) => e.department === "SALES")
        .map((employee) => (
          <EmployeeRow
            key={employee.id}
            name={employee.name}
            department={employee.department}
            salary={employee.baseSalary}
          />
        ))}
      </tbody>
    </table>
  );
}

export default EmployeeTable;
