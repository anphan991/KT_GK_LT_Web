package lt_web.controller;

import jakarta.servlet.http.HttpSession;
import lt_web.entity.FinancialWallet_24162004;
import lt_web.entity.User_24162004;
import lt_web.service.WalletService_24162004;
import lt_web.util.Constant_24162004;
import lt_web.util.ValidationUtil_24162004;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/wallets")
public class WalletController_24162004 {

    private final WalletService_24162004 walletService;

    public WalletController_24162004(WalletService_24162004 walletService) {
        this.walletService = walletService;
    }

    @GetMapping({"", "/"})
    public String list(@RequestParam(required = false) Integer editId,
                       HttpSession session,
                       Model model) {
        User_24162004 user = currentUser(session);
        List<FinancialWallet_24162004> wallets = walletService.findAllForUser(user.getUserId());
        BigDecimal totalBalance = walletService.calculateTotalBalance(wallets);

        FinancialWallet_24162004 formWallet = new FinancialWallet_24162004();
        formWallet.setWalletType("BANK");
        formWallet.setBalance(BigDecimal.ZERO);
        boolean editMode = false;

        if (editId != null) {
            Optional<FinancialWallet_24162004> opt = walletService.findByIdForUser(editId, user.getUserId());
            if (opt.isPresent()) {
                formWallet = opt.get();
                editMode = true;
            }
        }

        model.addAttribute("wallets", wallets);
        model.addAttribute("formattedTotalBalance", ValidationUtil_24162004.formatVnd(totalBalance));
        model.addAttribute("walletForm", formWallet);
        model.addAttribute("editMode", editMode);
        model.addAttribute("activeNav", "wallets");
        model.addAttribute("pageTitle", "Quản lý nguồn tiền | MyLedger");
        return "wallets/list";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) Integer walletId,
                       @RequestParam(required = false) String walletName,
                       @RequestParam(required = false) String walletType,
                       @RequestParam(required = false) String balance,
                       @RequestParam(required = false) String accountRef,
                       HttpSession session,
                       RedirectAttributes redirectAttributes,
                       Model model) {
        User_24162004 user = currentUser(session);
        try {
            FinancialWallet_24162004 saved = walletService.saveWallet(
                    walletId, walletName, walletType, balance, accountRef, user);
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_SUCCESS,
                    walletId != null
                            ? "Đã cập nhật nguồn tiền \"" + saved.getWalletName() + "\"."
                            : "Đã thêm nguồn tiền mới \"" + saved.getWalletName() + "\".");
            return "redirect:/wallets";
        } catch (IllegalArgumentException ex) {
            List<FinancialWallet_24162004> wallets = walletService.findAllForUser(user.getUserId());
            FinancialWallet_24162004 formState = new FinancialWallet_24162004();
            formState.setWalletId(walletId);
            formState.setWalletName(ValidationUtil_24162004.trim(walletName));
            formState.setWalletType(ValidationUtil_24162004.trimToNull(walletType) != null ? walletType : "BANK");
            formState.setAccountRef(ValidationUtil_24162004.trim(accountRef));
            try {
                formState.setBalance(ValidationUtil_24162004.parseMoney(balance, "Số dư ví", true));
            } catch (IllegalArgumentException ignored) {
                formState.setBalance(BigDecimal.ZERO);
            }

            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("wallets", wallets);
            model.addAttribute("formattedTotalBalance",
                    ValidationUtil_24162004.formatVnd(walletService.calculateTotalBalance(wallets)));
            model.addAttribute("walletForm", formState);
            model.addAttribute("editMode", walletId != null);
            model.addAttribute("activeNav", "wallets");
            model.addAttribute("pageTitle", "Quản lý nguồn tiền | MyLedger");
            return "wallets/list";
        }
    }

    @PostMapping("/delete")
    public String delete(@RequestParam Integer id,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        User_24162004 user = currentUser(session);
        try {
            walletService.deleteWallet(id, user.getUserId());
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_SUCCESS,
                    "Đã xóa nguồn tiền #" + id + " khỏi tài khoản.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_ERROR, ex.getMessage());
        }
        return "redirect:/wallets";
    }

    private User_24162004 currentUser(HttpSession session) {
        return (User_24162004) session.getAttribute(Constant_24162004.SESSION_USER);
    }
}
