<%-- 强制指定JSP编码为UTF-8，彻底解决乱码 --%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="num.NumberGuessBean" %>
<%
    // 手动管理session，100%替代jsp:useBean标签
    NumberGuessBean numguess = (NumberGuessBean) session.getAttribute("numguess");
    if (numguess == null) {
        numguess = new NumberGuessBean();
        session.setAttribute("numguess", numguess);
        // 控制台打印，确认bean创建成功
        System.out.println("【调试】新游戏初始化，答案：" + numguess.getRandomNumber());
    }

    // 手动获取请求参数，强制执行逻辑，100%替代jsp:setProperty标签
    String guessParam = request.getParameter("guess");
    if (guessParam != null && !guessParam.trim().isEmpty()) {
        System.out.println("【调试】用户输入的数字：" + guessParam);
        // 强制调用setGuess方法
        numguess.setGuess(guessParam);
        System.out.println("【调试】当前猜测次数：" + numguess.getNumGuesses() + "，提示：" + numguess.getHint());
    }
%>

<html>
<head><title>Number Guess</title></head>
<body bgcolor="white">
<font size=4>


<%-- 游戏核心逻辑 --%>
<% if (numguess.getSuccess()) { %>
  Congratulations!  You got it.
  And after just <%= numguess.getNumGuesses() %> tries.<p>
  <% numguess.reset(); %>
  Care to <a href="numguess.jsp">try again</a>?

<% } else if (numguess.getNumGuesses() == 0) { %>
  Welcome to the Number Guess game.<p>
  I'm thinking of a number between 1 and 100.<p>
  <form method="get">
  What's your guess? <input type=text name=guess>
  <input type=submit value="Submit">
  </form>

<% } else { %>
  Good guess, but nope.  Try <b><%= numguess.getHint() %></b>.
  You have made <%= numguess.getNumGuesses() %> guesses.<p>
  I'm thinking of a number between 1 and 100.<p>
  <form method="get">
  What's your guess? <input type=text name=guess>
  <input type=submit value="Submit">
  </form>
<% } %>

</font>
</body>
</html>