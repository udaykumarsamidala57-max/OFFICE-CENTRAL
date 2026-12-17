package com.Inventory.modules.SSO.CONTROLLER;

import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;

import com.Inventory.SESSION.SessionKeys;
import com.Inventory.modules.SSO.SERVICE.ExpensesSsoService;

/**
 * "Open Expenses" menu item. LoginSessionInterceptor has already checked that the user is
 * signed in and has been granted this page. The token is sent to Expenses by a form POST,
 * never in a URL, so it does not land in browser history, logs or Referer headers.
 */
@Controller
public class ExpensesSsoController {
    private static final Logger LOGGER = LoggerFactory.getLogger(ExpensesSsoController.class);
    private final ExpensesSsoService ssoService;

    public ExpensesSsoController(ExpensesSsoService ssoService) {
        this.ssoService = ssoService;
    }

    @GetMapping("/expenses/open")
    public String open(@RequestAttribute(name = SessionKeys.REQUEST_USER_ID, required = false) Integer userId,
                       @RequestAttribute(name = SessionKeys.REQUEST_USERNAME, required = false) String username,
                       Model model, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Referrer-Policy", "no-referrer");
        response.setHeader("X-Frame-Options", "DENY");
        if (userId == null) return "redirect:/login";
        if (!ssoService.isConfigured()) {
            model.addAttribute("error", "Expenses is not connected yet. Ask the administrator to set EXPENSES_URL and EXPENSES_SSO_SECRET.");
            return "sso/expenses-open";
        }
        model.addAttribute("ssoAction", ssoService.ssoEndpoint());
        model.addAttribute("ssoToken", ssoService.issueToken(userId));
        LOGGER.info("Issued Expenses sign-in token for user {}", username);
        return "sso/expenses-open";
    }
}
