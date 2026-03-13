<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Word Counter Application</title>
<style>
    body {
        font-family: Arial, sans-serif;
        margin: 20px;
        background-color: #f4f4f4;
    }
    .container {
        max-width: 600px;
        margin: 0 auto;
        background-color: white;
        padding: 20px;
        border-radius: 5px;
        box-shadow: 0 0 10px rgba(0,0,0,0.1);
    }
    h1 {
        color: #333;
        text-align: center;
    }
    .form-group {
        margin-bottom: 15px;
    }
    label {
        display: block;
        margin-bottom: 5px;
        font-weight: bold;
        color: #555;
    }
    textarea {
        width: 100%;
        height: 200px;
        padding: 10px;
        border: 1px solid #ddd;
        border-radius: 4px;
        font-size: 14px;
        font-family: Arial, sans-serif;
        box-sizing: border-box;
    }
    button {
        background-color: #4CAF50;
        color: white;
        padding: 10px 20px;
        border: none;
        border-radius: 4px;
        cursor: pointer;
        font-size: 16px;
        margin-right: 10px;
    }
    button:hover {
        background-color: #45a049;
    }
    .secondary-btn {
        background-color: #2196F3;
    }
    .secondary-btn:hover {
        background-color: #0b7dda;
    }
    .error {
        color: red;
        margin-bottom: 15px;
    }
    .button-group {
        text-align: center;
        margin-top: 20px;
    }
</style>
</head>
<body>

<div class="container">
    <h1>Word Counter Application</h1>
    
    <% String error = (String) request.getAttribute("error"); %>
    <% if (error != null) { %>
        <div class="error"><%= error %></div>
    <% } %>

    <form action="WordCounterServlet" method="post">
        <div class="form-group">
            <label for="text">Enter or paste your text below:</label>
            <textarea id="text" name="text" placeholder="Enter text here..." required></textarea>
        </div>

        <div class="button-group">
            <button type="submit">Analyze Text</button>
            <a href="history.jsp"><button type="button" class="secondary-btn">View History</button></a>
        </div>
    </form>
</div>

</body>
</html>