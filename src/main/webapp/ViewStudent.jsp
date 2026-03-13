<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"%>
<%@ page import="dao.StudentDAO, model.Student, java.util.*" %>

<html>
<body>

<h2>Student List</h2>

<table border="1" cellpadding="5">
<tr>
    <th>ID</th>
    <th>Name</th>
    <th>Email</th>
    <th>Action</th>
</tr>

<%
StudentDAO dao = new StudentDAO();
List<Student> list = dao.getAllStudents();

for(Student s : list) {
%>
<tr>
    <td><%= s.getId() %></td>
    <td><%= s.getName() %></td>
    <td><%= s.getEmail() %></td>

    <td>

        <a href="editStudent.jsp?id=<%= s.getId() %>">
            <button>Edit</button>
        </a>

        <a href="StudentServlet?action=delete&id=<%= s.getId() %>"
           onclick="return confirm('Are you sure you want to delete?');">
            <button>Delete</button>
        </a>
    </td>
</tr>
<% } %>

</table>

<br>
<a href="Index.jsp"><button>Home</button></a>

</body>
</html>