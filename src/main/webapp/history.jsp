<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="dao.TextAnalysisDAO, model.TextAnalysis, java.util.*" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Analysis History</title>
<style>
    body {
        font-family: Arial, sans-serif;
        margin: 20px;
        background-color: #f4f4f4;
    }
    .container {
        max-width: 1000px;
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
    table {
        width: 100%;
        border-collapse: collapse;
        margin-top: 20px;
    }
    th {
        background-color: #4CAF50;
        color: white;
        padding: 12px;
        text-align: left;
        font-weight: bold;
    }
    td {
        padding: 12px;
        border-bottom: 1px solid #ddd;
    }
    tr:hover {
        background-color: #f5f5f5;
    }
    button {
        background-color: #f44336;
        color: white;
        padding: 8px 12px;
        border: none;
        border-radius: 4px;
        cursor: pointer;
        font-size: 14px;
    }
    button:hover {
        background-color: #da190b;
    }
    .button-group {
        text-align: center;
        margin-top: 20px;
    }
    .home-btn {
        background-color: #2196F3;
    }
    .home-btn:hover {
        background-color: #0b7dda;
    }
    .empty-message {
        text-align: center;
        color: #666;
        padding: 30px;
        font-size: 16px;
    }
    .text-preview {
        max-width: 300px;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
    }
</style>
</head>
<body>

<div class="container">
    <h1>Analysis History</h1>

    <%
        TextAnalysisDAO dao = new TextAnalysisDAO();
        List<TextAnalysis> list = dao.getAllAnalyses();
    %>

    <% if (list != null && !list.isEmpty()) { %>
        <table border="1">
            <tr>
                <th>ID</th>
                <th>Text Preview</th>
                <th>Words</th>
                <th>Characters</th>
                <th>Sentences</th>
                <th>Created At</th>
                <th>Action</th>
            </tr>

            <%
                for (TextAnalysis analysis : list) {
            %>
            <tr>
                <td><%= analysis.getId() %></td>
                <td class="text-preview"><%= analysis.getTextPreview() %></td>
                <td><%= analysis.getWordCount() %></td>
                <td><%= analysis.getCharacterCount() %></td>
                <td><%= analysis.getSentenceCount() %></td>
                <td><%= analysis.getCreatedAt() %></td>
                <td>
                    <a href="WordCounterServlet?action=delete&id=<%= analysis.getId() %>"
                       onclick="return confirm('Are you sure you want to delete this analysis?');">
                        <button>Delete</button>
                    </a>
                </td>
            </tr>
            <% } %>
        </table>
    <% } else { %>
        <div class="empty-message">
            No analyses found. Start by <a href="index.jsp">analyzing some text</a>.
        </div>
    <% } %>

    <div class="button-group">
        <a href="index.jsp"><button class="home-btn">Back to Home</button></a>
    </div>
</div>

</body>
</html>
