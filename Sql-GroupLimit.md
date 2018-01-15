The Employee table holds all employees. Every employee has an Id, and there is also a column for the department Id.

```
+----+-------+--------+--------------+
| Id | Name  | Salary | DepartmentId |
+----+-------+--------+--------------+
| 1  | Joe   | 70000  | 1            |
| 2  | Henry | 80000  | 2            |
| 3  | Sam   | 60000  | 2            |
| 4  | Max   | 90000  | 1            |
| 5  | Janet | 69000  | 1            |
| 6  | Randy | 85000  | 1            |
+----+-------+--------+--------------+
```

The Department table holds all departments of the company.

```
+----+----------+
| Id | Name     |
+----+----------+
| 1  | IT       |
| 2  | Sales    |
+----+----------+
```

Write a SQL query to find employees who earn the top three salaries in each of the department. For the above tables, your SQL query should return the following rows.

```
+------------+----------+--------+
| Department | Employee | Salary |
+------------+----------+--------+
| IT         | Max      | 90000  |
| IT         | Randy    | 85000  |
| IT         | Joe      | 70000  |
| Sales      | Henry    | 80000  |
| Sales      | Sam      | 60000  |
+------------+----------+--------+
```

answer:

```
Set @d_rank = 0;
select d.name as Department,e.name as Employee,e.Salary
from Employee e left join
(select departmentId,salary from(
	select departmentId,salary,(@d_rank := if(@c_id = departmentId, @d_rank + 1, if(@c_id := departmentId,1,1))) as d_rank
	from (select * from Employee group by departmentId,salary) as ge order by departmentId asc, salary desc) as og where og.d_rank = 3) as th on e.`departmentId`=th.departmentId
	left join Department d on e.`departmentId`= d.id where (e.salary >= th.salary or th.departmentId is null) and d.id is not null;
```
