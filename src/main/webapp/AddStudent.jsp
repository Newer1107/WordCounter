<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
pageEncoding="ISO-8859-1"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="ISO-8859-1">
<title>Add Student</title>
</head>
<body>

<h2>Add Student</h2>

<% String nameMsg = (String) request.getAttribute("name"); %>
<% String emailMsg = (String) request.getAttribute("email"); %>

<form action="StudentServlet" method="post">
Name: <input type="text" name="name" 
value="<%= request.getAttribute("nameValue") != null ? request.getAttribute("nameValue") : "" %>" required>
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
<input type="submit" value="Save">

</form>

<a href="index.jsp"> <button> Home </button> </a>

</body>
</html>