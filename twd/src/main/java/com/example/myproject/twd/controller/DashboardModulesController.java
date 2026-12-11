package com.example.myproject.twd.controller;

import com.example.myproject.twd.entity.AuctionWinner;
import com.example.myproject.twd.entity.User;
import com.example.myproject.twd.repository.BidRepository;
import com.example.myproject.twd.repository.CustomerRepository;
import com.example.myproject.twd.repository.PaymentRepository;
import com.example.myproject.twd.repository.UserRepository;
import com.example.myproject.twd.service.AuctionService;
import com.example.myproject.twd.service.CustomerSyncService;
import com.example.myproject.twd.service.DashboardDataService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/modules")
public class DashboardModulesController {

    private static final Set<String> MODULES =
            Set.of("customers", "payments", "auctions", "bids", "winners", "rest-api");

    private final DashboardDataService dashboardDataService;
    private final CustomerRepository customerRepository;
    private final PaymentRepository paymentRepository;
    private final AuctionService auctionService;
    private final BidRepository bidRepository;
    private final UserRepository userRepository;
    private final CustomerSyncService customerSyncService;

    public DashboardModulesController(
            DashboardDataService dashboardDataService,
            CustomerRepository customerRepository,
            PaymentRepository paymentRepository,
            AuctionService auctionService,
            BidRepository bidRepository,
            UserRepository userRepository,
            CustomerSyncService customerSyncService) {
        this.dashboardDataService = dashboardDataService;
        this.customerRepository = customerRepository;
        this.paymentRepository = paymentRepository;
        this.auctionService = auctionService;
        this.bidRepository = bidRepository;
        this.userRepository = userRepository;
        this.customerSyncService = customerSyncService;
    }

    @GetMapping("/{module}")
    public String module(
            @PathVariable String module,
            HttpSession session,
            Model model) {
        if (!MODULES.contains(module)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Dashboard module not found");
        }
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return "redirect:/login";
        }
        if (!dashboardDataService.populate(username, model, module)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        switch (module) {
            case "customers" -> {
                customerSyncService.syncExistingCustomers();
                model.addAttribute("managedCustomers", customerRepository.findAll());
            }
            case "payments" -> {
                model.addAttribute("managedPayments", paymentRepository.findAllByOrderByCreatedAtDesc());
                model.addAttribute("paymentStatuses",
                        List.of("PENDING", "PAID", "FAILED", "REFUNDED", "CANCELLED", "EXPIRED", "UNPAID"));
            }
            case "auctions" -> model.addAttribute("managedAuctions", auctionService.getAuctions());
            case "bids" -> {
                model.addAttribute("managedBids", bidRepository.findAllByOrderByCreatedAtDesc());
                model.addAttribute("managedAuctions", auctionService.getAuctions());
            }
            case "winners" -> {
                List<AuctionWinner> winners = auctionService.getWinners();
                Set<Long> winnerUserIds = winners.stream()
                        .map(AuctionWinner::getUserId)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());
                Map<Long, String> winnerEmails = winnerUserIds.isEmpty()
                        ? Map.of()
                        : userRepository.findAllById(winnerUserIds).stream()
                                .filter(user -> user.getEmail() != null && !user.getEmail().isBlank())
                                .collect(Collectors.toMap(User::getId, User::getEmail, (a, b) -> a));
                model.addAttribute("managedWinners", winners);
                model.addAttribute("winnerEmails", winnerEmails);
            }
            case "rest-api" -> model.addAttribute("apiBaseUrl", "/api");
            default -> throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Dashboard module not found");
        }
        model.addAttribute("module", module);
        return "dashboard-modules";
    }
}
