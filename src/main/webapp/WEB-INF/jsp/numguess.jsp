<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.example.numGuess.bean.NumberGuessBean" %>
<%
    NumberGuessBean numguess = (NumberGuessBean) session.getAttribute("numguess");
    String username = (String) request.getAttribute("username");
%>
<html>
<head><title>Number Guess</title></head>
<body bgcolor="white">

<div style="text-align: right;">
    Welcome, <%= username %>! | 
    <a href="/history">View History</a> | 
    <a href="/logout">Logout</a>
</div>

<font size="4">
<% if (numguess.getSuccess()) { %>
  Congratulations!  You got it.
  And after just <%= numguess.getNumGuesses() %> tries.<p>
  Care to <a href="/restart">try again</a>?

<% } else if (numguess.getNumGuesses() == 0) { %>
  Welcome to the Number Guess game.<p>
  I'm thinking of a number between 1 and 100.<p>
  <form method="get" action="/">
  What's your guess? <input type="text" name="guess">
  <input type="submit" value="Submit">
  </form>

<% } else { %>
  Good guess, but nope.  Try <b><%= numguess.getHint() %></b>.
  You have made <%= numguess.getNumGuesses() %> guesses.<p>
  I'm thinking of a number between 1 and 100.<p>
  <form method="get" action="/">
  What's your guess? <input type="text" name="guess">
  <input type="submit" value="Submit">
  </form>
<% } %>

</font>
</body>
</html>
