package com.example.numGuess.controller;

import com.example.numGuess.bean.NumberGuessBean;
import com.example.numGuess.entity.GameRecord;
import com.example.numGuess.repository.GameRecordRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@Controller
public class GameController {

    @Autowired
    private GameRecordRepository gameRecordRepository;

    @GetMapping("/")
    public String index(@RequestParam(value = "guess", required = false) String guessParam,
                        HttpSession session, Principal principal, Model model) {
        
        NumberGuessBean numguess = (NumberGuessBean) session.getAttribute("numguess");
        if (numguess == null) {
            numguess = new NumberGuessBean();
            session.setAttribute("numguess", numguess);
            System.out.println("【调试】用户 " + principal.getName() + " 开启新游戏，答案：" + numguess.getRandomNumber());
        }

        if (guessParam != null && !guessParam.trim().isEmpty() && !numguess.getSuccess()) {
            numguess.setGuess(guessParam);
            
            if (numguess.getSuccess()) {
                GameRecord record = new GameRecord();
                record.setUsername(principal.getName());
                record.setGuessCount(numguess.getNumGuesses());
                record.setPlayTime(LocalDateTime.now());
                gameRecordRepository.save(record);
            }
        }

        model.addAttribute("username", principal.getName());
        return "numguess";
    }

    @GetMapping("/history")
    public String history(Principal principal, Model model) {
        List<GameRecord> records = gameRecordRepository.findByUsernameOrderByPlayTimeDesc(principal.getName());
        model.addAttribute("records", records);
        model.addAttribute("username", principal.getName());
        return "history";
    }

    @GetMapping("/clear-history")
    public String clearHistory(Principal principal) {
        gameRecordRepository.deleteByUsername(principal.getName());
        return "redirect:/history";
    }

    @GetMapping("/restart")
    public String restart(HttpSession session) {
        NumberGuessBean numguess = (NumberGuessBean) session.getAttribute("numguess");
        if (numguess != null) {
            numguess.reset();
        }
        return "redirect:/"; 
    }
}