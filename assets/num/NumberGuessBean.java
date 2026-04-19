package num;

import java.util.Random;

public class NumberGuessBean {
    // 成员变量（属性）
    private int randomNumber;
    private String hint;
    private int numGuesses;
    private boolean success;
    private int guess;

    // 构造方法：初始化游戏
    public NumberGuessBean() {
        reset();
    }

    // 重置游戏逻辑
    public void reset() {
        // 生成1-100的随机数
        this.randomNumber = new Random().nextInt(100) + 1;
        this.numGuesses = 0;
        this.success = false;
        this.hint = "";
    }

    // 【核心】JSP的<jsp:setProperty>会自动调用这个方法
    // 必须是setGuess + String参数，和表单的name=guess严格对应
    public void setGuess(String guessStr) {
        try {
            // 把用户输入的字符串转成数字
            this.guess = Integer.parseInt(guessStr.trim());
            // 猜测次数+1
            this.numGuesses++;

            // 判断大小
            if (this.guess == this.randomNumber) {
                this.success = true;
                this.hint = "";
            } else if (this.guess > this.randomNumber) {
                this.hint = "lower";
            } else {
                this.hint = "higher";
            }
        } catch (NumberFormatException e) {
            // 输入非数字的处理
            this.hint = "a valid number between 1 and 100";
        }
    }

    // 【必须的getter方法】JSP会通过这些方法获取属性值
    public int getGuess() {
        return guess;
    }

    public String getHint() {
        return hint;
    }

    public int getNumGuesses() {
        return numGuesses;
    }

    public boolean getSuccess() {
        return success;
    }

    // 【必须的空setter】兼容<jsp:setProperty property="*">的自动映射
    public void setRandomNumber(int randomNumber) {
        this.randomNumber = randomNumber;
    }

    public void setHint(String hint) {
        this.hint = hint;
    }

    public void setNumGuesses(int numGuesses) {
        this.numGuesses = numGuesses;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
    // 在NumberGuessBean里新增这个getter方法
    public int getRandomNumber() {
        return randomNumber;
    }
}