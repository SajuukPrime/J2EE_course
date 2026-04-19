<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="com.example.numGuess.entity.GameRecord" %>
<%
    List<GameRecord> records = (List<GameRecord>) request.getAttribute("records");
    String username = (String) request.getAttribute("username");
%>
<html>
<head>
    <title>Number Guess - History</title>
</head>
<body bgcolor="white">

<div style="text-align: right;">
    User: <%= username %> | 
    <a href="/">Back to Game</a> | 
    <a href="/logout">Logout</a>
</div>

<h2>Your Game History</h2>

<% if (records != null && !records.isEmpty()) { %>
    <table border="1" cellpadding="5" cellspacing="0">
        <tr>
            <th>Record ID</th>
            <th>Tries</th>
            <th>Date & Time</th>
        </tr>
        <% for (GameRecord record : records) { %>
        <tr>
            <td><%= record.getId() %></td>
            <td><%= record.getGuessCount() %></td>
            <td><%= record.getPlayTime().toString().replace("T", " ").substring(0, 19) %></td>
        </tr>
        <% } %>
    </table>
    <br>
    <form method="get" action="/clear-history" onsubmit="return confirm('Are you sure you want to clear your game history?');">
        <input type="submit" value="Clear All History">
    </form>
<% } else { %>
    <p>No games played yet. Win a game to see it here!</p>
<% } %>

</body>
</html>