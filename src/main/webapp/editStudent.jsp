<%@page import="dao.StudentDAO"%>
<%@page import="model.Student"%>

<%
int id = Integer.parseInt(request.getParameter("id"));
StudentDAO dao = new StudentDAO();
Student s = dao.getStudentById(id);
%>
<% String nameMsg = (String) request.getAttribute("namee"); %>
<% String emailMsg = (String) request.getAttribute("email"); %>

<h2>Edit Student</h2>

<form action="StudentServlet" method="post">
<input type="hidden" name="action" value="update">
<input type="hidden" name="id" value="<%= s.getId() %>">



Name :
<input type="text" name="name"
value="<%= request.getAttribute("nameValue") != null
? request.getAttribute("nameValue")
: "" %>" required>
<span style="color:red;">
<%= nameMsg != null ? nameMsg : "" %>
</span>
<br><br>

Email: <input type="email" name="email"
value="<%= request.getAttribute("emailValue") != null ? request.getAttribute("emailValue") : "" %>" required>
<span style="color:red;">
<%= emailMsg != null ? emailMsg : "" %>

</span>
<br><br>

<input type="submit" value="Update">

</form>

<a href="index.jsp"> <button> Home </button> </a>