import EmployeeRow from "./EmployeeRow";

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
        <EmployeeRow name="Asha" department="Engineering" salary={10000} />
        <EmployeeRow name="Rohit" department="Arts" salary={10000}/>
        <EmployeeRow name="Virat" department="Sports" salary={10000} />
      </tbody>
    </table>
  );
}

export default EmployeeTable;