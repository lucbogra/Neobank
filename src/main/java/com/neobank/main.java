package com.neobank;

import com.neobank.application.commands.CreateUserCommand;
import com.neobank.application.commands.CreateUserHandler;
import com.neobank.domain.cashback.CashbackPolicy;
import com.neobank.domain.cashback.CashbackService;
import com.neobank.domain.cashback.FixedRateCashbackPolicy;
import com.neobank.domain.cashback.ProgressiveRateCashbackPolicy;
import com.neobank.infrastructure.persistence.InMemoryUserRepository;

import java.math.BigDecimal;


public class main {

    public static void main(String[] args) {

        // Dependency Inversion : on injecte l'implémentation concrète
        // depuis l'extérieur — CreateUserHandler ne sait pas ce qu'il reçoit
        var repository = new InMemoryUserRepository();
        var handler    = new CreateUserHandler(repository);

        var cmd1 = new CreateUserCommand("Bogra Luc", "luc@neobank.com", "+212700000001");
        var cmd2 = new CreateUserCommand("Sara Alami", "sara@neobank.com", "+212700000002");

        var user1 = handler.handle(cmd1);
        var user2 = handler.handle(cmd2);

        System.out.println("Créés : " + repository.findAll().size() + " utilisateurs");

        // Strategy Pattern : taux fixe 2%
        var fixedPolicy      = new FixedRateCashbackPolicy(new BigDecimal("2"));
        var serviceFixed     = new CashbackService(fixedPolicy);

        // Strategy Pattern : taux progressif
        var progressivePolicy    = new ProgressiveRateCashbackPolicy();
        var serviceProgressive   = new CashbackService(progressivePolicy);

        BigDecimal amount = new BigDecimal("1800.00");

        System.out.println("\n=== Cashback sur " + amount + " MAD ===");
        System.out.println(serviceFixed.getPolicyDescription()
                + " → " + serviceFixed.computeCashback(amount) + " MAD");
        System.out.println(serviceProgressive.getPolicyDescription()
                + " → " + serviceProgressive.computeCashback(amount) + " MAD");

        CashbackPolicy policy = amount.compareTo(new BigDecimal("1000")) > 0
                ? new ProgressiveRateCashbackPolicy()
                : new FixedRateCashbackPolicy(new BigDecimal("1"));

        var dynamicService = new CashbackService(policy);
        System.out.println("\nPolicy choisie dynamiquement : "
                + dynamicService.getPolicyDescription());
        System.out.println("Cashback : " + dynamicService.computeCashback(amount) + " MAD");
    }
}
