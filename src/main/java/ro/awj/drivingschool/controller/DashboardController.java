/** Clasa pentru redirectarea utilizatorului dupa autentificare in functie de rol (STUDENT/ADMIN).
 * @author Constantin Calin
 * @version 05.01.2026
 */


package ro.awj.drivingschool.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth) {
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return "redirect:/admin";
        }
        return "redirect:/student";
    }
}
