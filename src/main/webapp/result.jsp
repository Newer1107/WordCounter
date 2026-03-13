<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Analysis Results</title>
<style>
    body {
        font-family: Arial, sans-serif;
        margin: 20px;
        background-color: #f4f4f4;
    }
    .container {
        max-width: 800px;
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
    .stats-grid {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 20px;
        margin: 30px 0;
    }
    .stat-box {
        background-color: #f9f9f9;
        border: 2px solid #ddd;
        border-radius: 5px;
        padding: 20px;
        text-align: center;
    }
    .stat-label {
        color: #666;
        font-size: 14px;
        margin-bottom: 10px;
    }
    .stat-value {
        color: #4CAF50;
        font-size: 36px;
        font-weight: bold;
    }
    .text-preview {
        background-color: #f9f9f9;
        border: 1px solid #ddd;
        border-radius: 4px;
        padding: 15px;
        margin: 20px 0;
        max-height: 200px;
        overflow-y: auto;
        color: #555;
        line-height: 1.6;
    }
    .button-group {
        text-align: center;
        margin-top: 20px;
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
    h3 {
        color: #333;
        margin-top: 20px;
    }
</style>
</head>
<body>

<div class="container">
    <h1>Text Analysis Results</h1>
    
    <h3>Your Text:</h3>
    <div class="text-preview">
        <%= request.getAttribute("textContent") %>
    </div>

    <h3>Statistics:</h3>
    <div class="stats-grid">
        <div class="stat-box">
            <div class="stat-label">Word Count</div>
            <div class="stat-value"><%= request.getAttribute("wordCount") %></div>
        </div>
        <div class="stat-box">
            <div class="stat-label">Character Count</div>
            <div class="stat-value"><%= request.getAttribute("characterCount") %></div>
        </div>
        <div class="stat-box">
            <div class="stat-label">Sentence Count</div>
            <div class="stat-value"><%= request.getAttribute("sentenceCount") %></div>
        </div>
    </div>

    <div class="button-group">
        <a href="index.jsp"><button>Analyze Another Text</button></a>
        <a href="history.jsp"><button class="secondary-btn">View History</button></a>
    </div>
</div>

</body>
</html>
